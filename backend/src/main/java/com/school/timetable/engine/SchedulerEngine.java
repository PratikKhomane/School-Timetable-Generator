package com.school.timetable.engine;

import com.school.timetable.engine.constraint.ConstraintManager;
import com.school.timetable.engine.constraint.SoftConstraintManager;
import com.school.timetable.engine.model.*;
import com.school.timetable.engine.placement.SubjectDayPlanner;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Assignment-first school timetabler.
 * <p>
 * Pipeline: multi-start greedy (scarcity / MRV) → eject-and-repair greedy →
 * min-conflicts local search. Designed for whole-school packs where teachers are
 * shared across many sections at near-full weekly load.
 */
@Component
public class SchedulerEngine {

    private static final int GREEDY_RESTARTS = 20;
    private static final int REPAIR_RESTARTS = 12;
    private static final int MIN_CONFLICT_RESTARTS = 8;
    private static final int MIN_CONFLICT_ITERS = 80_000;
    private static final int MAX_EJECT_DEPTH = 4;

    private final ConstraintManager constraintManager;
    private final SoftConstraintManager softConstraintManager;
    private final SubjectDayPlanner subjectDayPlanner;
    private final Map<Long, Integer> subjectPriorities;
    private final ThreadLocal<Long> deadlineEpochMs = ThreadLocal.withInitial(() -> 0L);

    public SchedulerEngine(ConstraintManager constraintManager,
                           SoftConstraintManager softConstraintManager,
                           SubjectDayPlanner subjectDayPlanner,
                           Map<Long, Integer> subjectPriorities) {
        this.constraintManager = constraintManager;
        this.softConstraintManager = softConstraintManager;
        this.subjectDayPlanner = subjectDayPlanner;
        this.subjectPriorities = subjectPriorities != null ? subjectPriorities : Map.of();
    }

    public List<TimetableEntry> generate(TimetableInput input) {
        return generateWithTimeLimit(input, List.of(), false, resolveTimeLimit(input, List.of()));
    }

    public List<TimetableEntry> generate(TimetableInput input, List<TimetableEntry> lockedEntries) {
        return generateWithTimeLimit(input, lockedEntries, true, resolveTimeLimit(input, lockedEntries));
    }

    private long resolveTimeLimit(TimetableInput input, List<TimetableEntry> lockedEntries) {
        int activityCount = input.getActivities() != null ? input.getActivities().size() : 0;
        if (activityCount >= 200) {
            return 900_000L;
        }
        int lockedCount = lockedEntries != null ? lockedEntries.size() : 0;
        long limit = 90_000L + (activityCount * 500L) + (Math.min(lockedCount, 400) * 80L);
        return Math.min(Math.max(limit, 120_000L), 480_000L);
    }

    private List<TimetableEntry> generateWithTimeLimit(
            TimetableInput input,
            List<TimetableEntry> lockedEntries,
            boolean onlyNewEntries,
            long timeLimitMs) {

        deadlineEpochMs.set(System.currentTimeMillis() + timeLimitMs);
        try {
            return generateInternal(input, lockedEntries, onlyNewEntries);
        } finally {
            deadlineEpochMs.remove();
        }
    }

    private List<TimetableEntry> generateInternal(
            TimetableInput input,
            List<TimetableEntry> lockedEntries,
            boolean onlyNewEntries) {

        List<Activity> activities = new ArrayList<>(input.getActivities());
        List<Slot> teachingSlots = input.getSlots().stream()
                .filter(slot -> !slot.isBreak())
                .toList();

        if (activities.isEmpty()) {
            return onlyNewEntries ? List.of() : new ArrayList<>(lockedEntries);
        }

        int workingDays = input.getDays() > 0
                ? input.getDays()
                : (int) teachingSlots.stream().map(Slot::getDay).distinct().count();

        // Day plan is helpful but expensive on huge packs — skip when very large.
        Map<Activity, Integer> dayPlan = Map.of();
        if (activities.size() < 350) {
            dayPlan = subjectDayPlanner.planDays(
                    activities, teachingSlots, lockedEntries, workingDays, subjectPriorities);
        }

        RuntimeException lastFailure = null;
        Set<Activity> lockedActivities = lockedActivitySet(lockedEntries);

        for (int attempt = 0; attempt < GREEDY_RESTARTS; attempt++) {
            checkTimeLimit();
            Map<Activity, Integer> plan = (attempt % 3 == 2) ? Map.of() : dayPlan;
            try {
                return finalizeResult(
                        attemptGreedy(activities, teachingSlots, lockedEntries, plan, attempt, false),
                        lockedEntries,
                        onlyNewEntries);
            } catch (RuntimeException ex) {
                lastFailure = ex;
            }
        }

        for (int attempt = 0; attempt < REPAIR_RESTARTS; attempt++) {
            checkTimeLimit();
            Map<Activity, Integer> plan = (attempt % 2 == 0) ? dayPlan : Map.of();
            try {
                return finalizeResult(
                        attemptGreedy(activities, teachingSlots, lockedEntries, plan, attempt + 50, true),
                        lockedEntries,
                        onlyNewEntries);
            } catch (RuntimeException ex) {
                lastFailure = ex;
            }
        }

        for (int attempt = 0; attempt < MIN_CONFLICT_RESTARTS; attempt++) {
            checkTimeLimit();
            try {
                return finalizeResult(
                        attemptMinConflicts(
                                activities, teachingSlots, lockedEntries, lockedActivities, attempt),
                        lockedEntries,
                        onlyNewEntries);
            } catch (RuntimeException ex) {
                lastFailure = ex;
            }
        }

        if (lastFailure != null
                && lastFailure.getMessage() != null
                && lastFailure.getMessage().contains("exceeded")) {
            throw lastFailure;
        }

        throw new RuntimeException(
                "Could not generate timetable. "
                        + diagnose(activities, teachingSlots, lockedEntries),
                lastFailure);
    }

    private Set<Activity> lockedActivitySet(List<TimetableEntry> lockedEntries) {
        Set<Activity> locked = Collections.newSetFromMap(new IdentityHashMap<>());
        if (lockedEntries != null) {
            for (TimetableEntry entry : lockedEntries) {
                locked.add(entry.getActivity());
            }
        }
        return locked;
    }

    private List<TimetableEntry> finalizeResult(
            List<TimetableEntry> result,
            List<TimetableEntry> lockedEntries,
            boolean onlyNewEntries) {

        if (onlyNewEntries) {
            return new ArrayList<>(result.subList(lockedEntries.size(), result.size()));
        }
        return result;
    }

    private List<TimetableEntry> attemptGreedy(
            List<Activity> activities,
            List<Slot> teachingSlots,
            List<TimetableEntry> lockedEntries,
            Map<Activity, Integer> dayPlan,
            int attempt,
            boolean allowRepair) {

        ScheduleState state = ScheduleState.fromEntries(lockedEntries);
        state.indexTeacherSubjects(activities);
        List<TimetableEntry> result = new ArrayList<>(state.entries());
        List<Activity> pending = orderForAttempt(activities, lockedEntries, teachingSlots, attempt);
        int lockedSize = lockedEntries != null ? lockedEntries.size() : 0;

        while (!pending.isEmpty()) {
            checkTimeLimit();
            Activity activity = pickFewestOptions(pending, teachingSlots, state);
            pending.remove(activity);

            Slot slot = bestSlot(activity, teachingSlots, state, dayPlan);
            if (slot != null) {
                TimetableEntry entry = new TimetableEntry(activity, slot);
                state.add(entry);
                result.add(entry);
                continue;
            }

            if (!allowRepair
                    || !repairPlace(activity, teachingSlots, state, result, dayPlan, lockedSize, 0)) {
                throw new RuntimeException(
                        "Could not place section " + sectionKey(activity)
                                + " subject " + activity.getSubjectId()
                                + " (teacher " + activity.getTeacherId() + ")");
            }
        }
        return result;
    }

    /**
     * Free a slot by ejecting movable occupants, place the stuck activity, then
     * re-place ejected activities (ASC-style constructive repair).
     */
    private boolean repairPlace(
            Activity activity,
            List<Slot> teachingSlots,
            ScheduleState state,
            List<TimetableEntry> result,
            Map<Activity, Integer> dayPlan,
            int lockedSize,
            int depth) {

        if (depth > MAX_EJECT_DEPTH || isTimeExceeded()) {
            return false;
        }

        for (Slot slot : allSlotsOrdered(activity, teachingSlots, state, dayPlan)) {
            List<TimetableEntry> blockers = state.findBlockers(activity, slot);
            boolean hasLocked = false;
            for (TimetableEntry blocker : blockers) {
                if (result.indexOf(blocker) < lockedSize) {
                    hasLocked = true;
                    break;
                }
            }
            if (hasLocked) {
                continue;
            }

            // Snapshot movable result tail for undo.
            List<TimetableEntry> snapshot = new ArrayList<>(result.subList(lockedSize, result.size()));

            for (TimetableEntry blocker : blockers) {
                state.remove(blocker);
                result.remove(blocker);
            }

            if (!(state.canPlace(activity, slot)
                    && constraintManager.isValid(activity, slot, state.entries()))) {
                restoreSnapshot(state, result, lockedSize, snapshot);
                continue;
            }

            TimetableEntry placed = new TimetableEntry(activity, slot);
            state.add(placed);
            result.add(placed);

            boolean ok = true;
            for (TimetableEntry blocker : blockers) {
                Activity victim = blocker.getActivity();
                Slot victimSlot = bestSlot(victim, teachingSlots, state, dayPlan);
                if (victimSlot != null) {
                    TimetableEntry re = new TimetableEntry(victim, victimSlot);
                    state.add(re);
                    result.add(re);
                } else if (!repairPlace(
                        victim, teachingSlots, state, result, dayPlan, lockedSize, depth + 1)) {
                    ok = false;
                    break;
                }
            }

            if (ok) {
                return true;
            }
            restoreSnapshot(state, result, lockedSize, snapshot);
        }
        return false;
    }

    private void restoreSnapshot(
            ScheduleState state,
            List<TimetableEntry> result,
            int lockedSize,
            List<TimetableEntry> snapshot) {

        while (result.size() > lockedSize) {
            TimetableEntry entry = result.remove(result.size() - 1);
            state.remove(entry);
        }
        for (TimetableEntry entry : snapshot) {
            state.add(entry);
            result.add(entry);
        }
    }

    /**
     * Min-conflicts: fill with least-conflict slots (may displace), then iterate moves.
     */
    private List<TimetableEntry> attemptMinConflicts(
            List<Activity> activities,
            List<Slot> teachingSlots,
            List<TimetableEntry> lockedEntries,
            Set<Activity> lockedActivities,
            int attempt) {

        ScheduleState state = ScheduleState.fromEntries(lockedEntries);
        state.indexTeacherSubjects(activities);
        Map<Activity, TimetableEntry> assignment = new IdentityHashMap<>();
        for (TimetableEntry entry : lockedEntries) {
            assignment.put(entry.getActivity(), entry);
        }

        List<Activity> ordered = orderForAttempt(activities, lockedEntries, teachingSlots, attempt + 200);
        Random random = new Random(attempt * 9176L + 42L);

        // Initial constructive fill with repair.
        for (Activity activity : ordered) {
            checkTimeLimit();
            Slot slot = bestSlot(activity, teachingSlots, state, Map.of());
            if (slot == null) {
                slot = leastConflictSlot(activity, teachingSlots, state, random);
                if (slot == null) {
                    throw new RuntimeException("Min-conflicts could not seed activity.");
                }
                ejectOccupants(activity, slot, state, assignment, lockedActivities);
            }
            TimetableEntry entry = new TimetableEntry(activity, slot);
            state.add(entry);
            assignment.put(activity, entry);
        }

        List<Activity> movable = new ArrayList<>();
        for (Activity activity : activities) {
            if (!lockedActivities.contains(activity)) {
                movable.add(activity);
            }
        }

        for (int iter = 0; iter < MIN_CONFLICT_ITERS; iter++) {
            if (isTimeExceeded()) {
                break;
            }
            List<Activity> conflicting = new ArrayList<>();
            for (Activity activity : movable) {
                TimetableEntry entry = assignment.get(activity);
                if (entry == null) {
                    continue;
                }
                // Temporarily remove to evaluate constraints as if placing now.
                state.remove(entry);
                boolean ok = state.canPlace(activity, entry.getSlot())
                        && constraintManager.isValid(activity, entry.getSlot(), state.entries());
                state.add(entry);
                if (!ok) {
                    conflicting.add(activity);
                }
            }

            // Also detect double-booking via occupancy maps (should be rare if we maintain state).
            if (conflicting.isEmpty()) {
                return new ArrayList<>(state.entries());
            }

            Activity chosen = conflicting.get(random.nextInt(conflicting.size()));
            TimetableEntry current = assignment.get(chosen);
            state.remove(current);
            assignment.remove(chosen);

            Slot best = null;
            int bestConflicts = Integer.MAX_VALUE;
            List<Slot> candidates = new ArrayList<>(teachingSlots);
            Collections.shuffle(candidates, random);
            for (Slot slot : candidates) {
                int conflicts = countConflicts(chosen, slot, state);
                if (conflicts < bestConflicts) {
                    bestConflicts = conflicts;
                    best = slot;
                    if (conflicts == 0) {
                        break;
                    }
                }
            }

            if (best == null) {
                // Put back and continue.
                state.add(current);
                assignment.put(chosen, current);
                continue;
            }

            if (bestConflicts > 0) {
                ejectOccupants(chosen, best, state, assignment, lockedActivities);
            }

            if (state.canPlace(chosen, best)
                    && constraintManager.isValid(chosen, best, state.entries())) {
                TimetableEntry moved = new TimetableEntry(chosen, best);
                state.add(moved);
                assignment.put(chosen, moved);
            } else if (bestConflicts == 0
                    || (state.canPlace(chosen, best))) {
                // Occupancy free but soft/hard constraint failed — try next iteration.
                TimetableEntry moved = new TimetableEntry(chosen, best);
                if (state.canPlace(chosen, best)) {
                    state.add(moved);
                    assignment.put(chosen, moved);
                } else {
                    state.add(current);
                    assignment.put(chosen, current);
                }
            } else {
                state.add(current);
                assignment.put(chosen, current);
            }
        }

        // Final validation: every movable activity must satisfy hard constraints.
        for (Activity activity : movable) {
            TimetableEntry entry = assignment.get(activity);
            if (entry == null) {
                throw new RuntimeException("Min-conflicts left activity unassigned.");
            }
            state.remove(entry);
            boolean ok = state.canPlace(activity, entry.getSlot())
                    && constraintManager.isValid(activity, entry.getSlot(), state.entries());
            state.add(entry);
            if (!ok) {
                throw new RuntimeException(
                        "Min-conflicts finished with remaining conflicts on section "
                                + sectionKey(activity));
            }
        }

        return new ArrayList<>(state.entries());
    }

    private void ejectOccupants(
            Activity activity,
            Slot slot,
            ScheduleState state,
            Map<Activity, TimetableEntry> assignment,
            Set<Activity> lockedActivities) {

        for (TimetableEntry blocker : new ArrayList<>(state.findBlockers(activity, slot))) {
            if (lockedActivities.contains(blocker.getActivity())) {
                continue;
            }
            state.remove(blocker);
            assignment.remove(blocker.getActivity());
        }
    }

    private int countConflicts(Activity activity, Slot slot, ScheduleState state) {
        int conflicts = 0;
        if (!state.canPlaceTeacher(activity, slot)) {
            conflicts += 3;
        }
        if (!state.canPlaceSection(activity, slot)) {
            conflicts += 3;
        }
        if (state.subjectCountOnDay(activity, slot.getDay()) >= subjectMaxPerDay(activity)) {
            conflicts += 2;
        }
        if (state.teacherSectionCountOnDay(activity, slot.getDay())
                >= teacherSectionMaxPerDay(activity, state)) {
            conflicts += 2;
        }
        // Light hard-constraint probe without full scan when occupancy already conflicts heavily.
        if (conflicts == 0 && !constraintManager.isValid(activity, slot, state.entries())) {
            conflicts += 1;
        }
        return conflicts;
    }

    private Slot leastConflictSlot(
            Activity activity,
            List<Slot> teachingSlots,
            ScheduleState state,
            Random random) {

        Slot best = null;
        int bestScore = Integer.MAX_VALUE;
        List<Slot> shuffled = new ArrayList<>(teachingSlots);
        Collections.shuffle(shuffled, random);
        for (Slot slot : shuffled) {
            int score = countConflicts(activity, slot, state);
            if (score < bestScore) {
                bestScore = score;
                best = slot;
            }
        }
        return best;
    }

    private Activity pickFewestOptions(
            List<Activity> pending,
            List<Slot> teachingSlots,
            ScheduleState state) {

        Activity best = pending.get(0);
        int bestOptions = Integer.MAX_VALUE;
        int bestDemand = -1;
        int bestPriority = priorityOf(best);

        Map<Long, Integer> demand = new HashMap<>();
        for (Activity activity : pending) {
            if (activity.getTeacherId() != null) {
                demand.merge(activity.getTeacherId(), 1, Integer::sum);
            }
        }

        for (Activity activity : pending) {
            int options = countFastOptions(activity, teachingSlots, state);
            int priority = priorityOf(activity);
            int teacherDemand = demand.getOrDefault(activity.getTeacherId(), 0);
            boolean better = options < bestOptions
                    || (options == bestOptions && teacherDemand > bestDemand)
                    || (options == bestOptions && teacherDemand == bestDemand && priority < bestPriority);
            if (better) {
                best = activity;
                bestOptions = options;
                bestDemand = teacherDemand;
                bestPriority = priority;
            }
        }
        return best;
    }

    private int countFastOptions(Activity activity, List<Slot> teachingSlots, ScheduleState state) {
        int count = 0;
        int subjectMax = subjectMaxPerDay(activity);
        int teacherMax = teacherSectionMaxPerDay(activity, state);
        for (Slot slot : teachingSlots) {
            if (state.canPlace(activity, slot)
                    && state.subjectCountOnDay(activity, slot.getDay()) < subjectMax
                    && state.teacherSectionCountOnDay(activity, slot.getDay()) < teacherMax) {
                count++;
            }
        }
        return count;
    }

    private int subjectMaxPerDay(Activity activity) {
        return 2;
    }

    private int teacherSectionMaxPerDay(Activity activity, ScheduleState state) {
        return state.isMultiSubjectTeacherInSection(activity) ? 3 : 2;
    }

    private List<Activity> orderForAttempt(
            List<Activity> activities,
            List<TimetableEntry> lockedEntries,
            List<Slot> teachingSlots,
            int attempt) {

        ScheduleState lockedState = ScheduleState.fromEntries(lockedEntries);
        // Register subject diversity for teacher-section limits.
        lockedState.indexTeacherSubjects(activities);

        Map<Long, Integer> teacherDemand = new HashMap<>();
        Map<Long, Integer> teacherFree = new HashMap<>();
        for (Activity activity : activities) {
            if (activity.getTeacherId() != null) {
                teacherDemand.merge(activity.getTeacherId(), 1, Integer::sum);
            }
        }
        for (Activity activity : activities) {
            Long teacherId = activity.getTeacherId();
            if (teacherId == null || teacherFree.containsKey(teacherId)) {
                continue;
            }
            int free = 0;
            for (Slot slot : teachingSlots) {
                if (lockedState.canPlaceTeacher(activity, slot)) {
                    free++;
                }
            }
            teacherFree.put(teacherId, free);
        }

        List<Activity> ordered = new ArrayList<>(activities);
        ordered.sort(Comparator
                .comparingInt((Activity a) -> {
                    int demand = teacherDemand.getOrDefault(a.getTeacherId(), 1);
                    int free = Math.max(1, teacherFree.getOrDefault(a.getTeacherId(), teachingSlots.size()));
                    // Higher pressure first: demand / free.
                    return -(demand * 1000 / free);
                })
                .thenComparingInt(this::priorityOf)
                .thenComparing(this::sectionKey)
                .thenComparing(Activity::getTeacherId, Comparator.nullsLast(Long::compareTo)));

        if (attempt > 0) {
            Random random = new Random(attempt * 1_000_003L + 17L);
            // Shuffle within pressure bands of size ~20.
            for (int i = 0; i < ordered.size(); i += 20) {
                int end = Math.min(ordered.size(), i + 20);
                List<Activity> band = new ArrayList<>(ordered.subList(i, end));
                Collections.shuffle(band, random);
                for (int j = 0; j < band.size(); j++) {
                    ordered.set(i + j, band.get(j));
                }
            }
        }
        return ordered;
    }

    private int priorityOf(Activity activity) {
        if (activity.getSubjectId() == null) {
            return 50;
        }
        return subjectPriorities.getOrDefault(activity.getSubjectId(), 50);
    }

    private Slot bestSlot(
            Activity activity,
            List<Slot> teachingSlots,
            ScheduleState state,
            Map<Activity, Integer> dayPlan) {

        for (Slot slot : orderedCandidateSlots(activity, teachingSlots, state, dayPlan)) {
            if (state.canPlace(activity, slot)
                    && constraintManager.isValid(activity, slot, state.entries())) {
                return slot;
            }
        }
        return null;
    }

    private List<Slot> orderedCandidateSlots(
            Activity activity,
            List<Slot> teachingSlots,
            ScheduleState state,
            Map<Activity, Integer> dayPlan) {

        Integer preferredDay = dayPlan.get(activity);
        List<Slot> preferred = new ArrayList<>();
        List<Slot> other = new ArrayList<>();
        for (Slot slot : teachingSlots) {
            if (!state.canPlace(activity, slot)) {
                continue;
            }
            if (preferredDay != null && slot.getDay() == preferredDay) {
                preferred.add(slot);
            } else {
                other.add(slot);
            }
        }

        Comparator<Slot> byLoad = Comparator
                .comparingInt((Slot slot) -> state.subjectCountOnDay(activity, slot.getDay()))
                .thenComparingInt(slot -> state.teacherSectionCountOnDay(activity, slot.getDay()))
                .thenComparingInt(slot -> state.teacherDayLoad(activity.getTeacherId(), slot.getDay()))
                .thenComparingInt(Slot::getPeriod);

        preferred.sort(byLoad);
        other.sort(byLoad);

        List<Slot> ordered = new ArrayList<>(preferred.size() + other.size());
        ordered.addAll(preferred);
        ordered.addAll(other);
        return ordered;
    }

    private List<Slot> allSlotsOrdered(
            Activity activity,
            List<Slot> teachingSlots,
            ScheduleState state,
            Map<Activity, Integer> dayPlan) {

        Integer preferredDay = dayPlan.get(activity);
        List<Slot> ordered = new ArrayList<>(teachingSlots);
        ordered.sort(Comparator
                .comparingInt((Slot slot) ->
                        preferredDay != null && slot.getDay() != preferredDay ? 1 : 0)
                .thenComparingInt(slot -> state.subjectCountOnDay(activity, slot.getDay()))
                .thenComparingInt(slot -> state.teacherDayLoad(activity.getTeacherId(), slot.getDay()))
                .thenComparingInt(Slot::getPeriod));
        return ordered;
    }

    private String diagnose(
            List<Activity> activities,
            List<Slot> teachingSlots,
            List<TimetableEntry> lockedEntries) {

        ScheduleState state = ScheduleState.fromEntries(lockedEntries);
        state.indexTeacherSubjects(activities);
        List<Activity> ordered = orderForAttempt(activities, lockedEntries, teachingSlots, 0);
        for (Activity activity : ordered) {
            Slot slot = bestSlot(activity, teachingSlots, state, Map.of());
            if (slot != null) {
                state.add(new TimetableEntry(activity, slot));
                continue;
            }
            int valid = 0;
            int occupied = 0;
            Map<String, Integer> failures = new LinkedHashMap<>();
            for (Slot candidate : teachingSlots) {
                if (!state.canPlace(activity, candidate)) {
                    occupied++;
                    continue;
                }
                String failure = constraintManager.firstFailureName(
                        activity, candidate, state.entries());
                if (failure == null) {
                    valid++;
                } else {
                    failures.merge(failure, 1, Integer::sum);
                }
            }
            return "Cannot place section " + sectionKey(activity)
                    + ", teacher ID " + activity.getTeacherId()
                    + ", subject ID " + activity.getSubjectId()
                    + " (priority " + priorityOf(activity) + ") — only " + valid
                    + " valid slot(s); " + occupied + " occupied; constraint blocks: " + failures
                    + ". Shared teacher packing failed — try Generate All Classes again.";
        }
        return "Unknown scheduling failure.";
    }

    private void checkTimeLimit() {
        if (isTimeExceeded()) {
            throw new RuntimeException(
                    "Timetable generation exceeded the time limit. "
                            + "Try Generate All Classes again, or generate one class at a time.");
        }
    }

    private boolean isTimeExceeded() {
        long deadline = deadlineEpochMs.get();
        return deadline > 0 && System.currentTimeMillis() > deadline;
    }

    private String sectionKey(Activity activity) {
        return activity.getClassId() + ":" + activity.getSectionId();
    }

    private static final class ScheduleState {
        private final List<TimetableEntry> entries = new ArrayList<>();
        private final Set<String> teacherSlots = new HashSet<>();
        private final Set<String> sectionSlots = new HashSet<>();
        private final Map<String, Integer> subjectOnDay = new HashMap<>();
        private final Map<String, Integer> teacherSectionOnDay = new HashMap<>();
        private final Map<String, Integer> teacherDayLoad = new HashMap<>();
        private final Map<String, Set<Long>> teacherSubjectsInSection = new HashMap<>();

        static ScheduleState fromEntries(List<TimetableEntry> initial) {
            ScheduleState state = new ScheduleState();
            for (TimetableEntry entry : initial) {
                state.add(entry);
            }
            return state;
        }

        void indexTeacherSubjects(List<Activity> activities) {
            if (activities == null) {
                return;
            }
            for (Activity activity : activities) {
                if (activity.getTeacherId() == null
                        || activity.getClassId() == null
                        || activity.getSectionId() == null
                        || activity.getSubjectId() == null) {
                    continue;
                }
                String key = activity.getTeacherId() + ":" + activity.getClassId()
                        + ":" + activity.getSectionId();
                teacherSubjectsInSection
                        .computeIfAbsent(key, ignored -> new HashSet<>())
                        .add(activity.getSubjectId());
            }
        }

        boolean isMultiSubjectTeacherInSection(Activity activity) {
            if (activity.getTeacherId() == null) {
                return false;
            }
            String key = activity.getTeacherId() + ":" + activity.getClassId()
                    + ":" + activity.getSectionId();
            Set<Long> subjects = teacherSubjectsInSection.get(key);
            return subjects != null && subjects.size() >= 2;
        }

        List<TimetableEntry> entries() {
            return entries;
        }

        void add(TimetableEntry entry) {
            entries.add(entry);
            teacherSlots.add(teacherKey(entry));
            sectionSlots.add(sectionKey(entry));
            subjectOnDay.merge(subjectDayKey(entry), 1, Integer::sum);
            teacherSectionOnDay.merge(teacherSectionDayKey(entry), 1, Integer::sum);
            teacherDayLoad.merge(teacherDayKey(entry), 1, Integer::sum);
        }

        void remove(TimetableEntry entry) {
            entries.remove(entry);
            teacherSlots.remove(teacherKey(entry));
            sectionSlots.remove(sectionKey(entry));
            dec(subjectOnDay, subjectDayKey(entry));
            dec(teacherSectionOnDay, teacherSectionDayKey(entry));
            dec(teacherDayLoad, teacherDayKey(entry));
        }

        private static void dec(Map<String, Integer> map, String key) {
            int next = map.getOrDefault(key, 0) - 1;
            if (next <= 0) {
                map.remove(key);
            } else {
                map.put(key, next);
            }
        }

        boolean canPlace(Activity activity, Slot slot) {
            return canPlaceTeacher(activity, slot) && canPlaceSection(activity, slot);
        }

        boolean canPlaceTeacher(Activity activity, Slot slot) {
            return !teacherSlots.contains(teacherKey(activity, slot));
        }

        boolean canPlaceSection(Activity activity, Slot slot) {
            return !sectionSlots.contains(sectionKey(activity, slot));
        }

        int subjectCountOnDay(Activity activity, int day) {
            return subjectOnDay.getOrDefault(subjectDayKey(activity, day), 0);
        }

        int teacherSectionCountOnDay(Activity activity, int day) {
            if (activity.getTeacherId() == null) {
                return 0;
            }
            return teacherSectionOnDay.getOrDefault(
                    activity.getTeacherId() + ":" + activity.getClassId()
                            + ":" + activity.getSectionId() + ":" + day,
                    0);
        }

        int teacherDayLoad(Long teacherId, int day) {
            if (teacherId == null) {
                return 0;
            }
            return teacherDayLoad.getOrDefault(teacherId + ":" + day, 0);
        }

        List<TimetableEntry> findBlockers(Activity activity, Slot slot) {
            List<TimetableEntry> blockers = new ArrayList<>();
            String tKey = teacherKey(activity, slot);
            String sKey = sectionKey(activity, slot);
            for (TimetableEntry entry : entries) {
                if (teacherKey(entry).equals(tKey) || sectionKey(entry).equals(sKey)) {
                    blockers.add(entry);
                }
            }
            return blockers;
        }

        private static String teacherKey(TimetableEntry entry) {
            return entry.getDay() + ":" + entry.getPeriod() + ":t:" + entry.getTeacherId();
        }

        private static String teacherKey(Activity activity, Slot slot) {
            return slot.getDay() + ":" + slot.getPeriod() + ":t:" + activity.getTeacherId();
        }

        private static String sectionKey(TimetableEntry entry) {
            return entry.getDay() + ":" + entry.getPeriod() + ":s:"
                    + entry.getClassId() + ":" + entry.getActivity().getSectionId();
        }

        private static String sectionKey(Activity activity, Slot slot) {
            return slot.getDay() + ":" + slot.getPeriod() + ":s:"
                    + activity.getClassId() + ":" + activity.getSectionId();
        }

        private static String subjectDayKey(TimetableEntry entry) {
            return entry.getClassId() + ":" + entry.getActivity().getSectionId()
                    + ":" + entry.getSubjectId() + ":" + entry.getDay();
        }

        private static String subjectDayKey(Activity activity, int day) {
            return activity.getClassId() + ":" + activity.getSectionId()
                    + ":" + activity.getSubjectId() + ":" + day;
        }

        private static String teacherSectionDayKey(TimetableEntry entry) {
            return entry.getTeacherId() + ":" + entry.getClassId() + ":"
                    + entry.getActivity().getSectionId() + ":" + entry.getDay();
        }

        private static String teacherDayKey(TimetableEntry entry) {
            return entry.getTeacherId() + ":" + entry.getDay();
        }
    }
}
