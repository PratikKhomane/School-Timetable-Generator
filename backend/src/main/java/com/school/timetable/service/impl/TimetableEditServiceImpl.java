package com.school.timetable.service.impl;

import com.school.timetable.engine.constraint.ConstraintManager;
import com.school.timetable.engine.model.Activity;
import com.school.timetable.engine.model.Slot;
import com.school.timetable.engine.model.TimetableEntry;
import com.school.timetable.repository.TimetableEntryRepository;
import com.school.timetable.service.TimetableEditService;
import com.school.timetable.service.dto.TimetableMoveResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TimetableEditServiceImpl implements TimetableEditService {

    private final TimetableEntryRepository timetableEntryRepository;
    private final ConstraintManager constraintManager;

    @Override
    public TimetableMoveResult moveEntry(Long entryId, int newDay, int newPeriod) {

        com.school.timetable.entity.TimetableEntry entry =
                timetableEntryRepository.findById(entryId)
                        .orElseThrow(() -> new IllegalArgumentException("Timetable entry not found: " + entryId));

        if (Boolean.TRUE.equals(entry.getLocked())) {
            return new TimetableMoveResult(false, null, "Entry is locked and cannot be moved");
        }

        Activity activity = new Activity(
                entry.getClassId(),
                entry.getSectionId(),
                entry.getSubjectId(),
                entry.getTeacherId(),
                entry.getRoomId(),
                1
        );

        Slot candidateSlot = new Slot(
                newDay,
                newPeriod,
                entry.getRoomId(),
                null
        );

        List<com.school.timetable.entity.TimetableEntry> allEntriesForTimetable =
                timetableEntryRepository.findByTimetableId(entry.getTimetableId());

        // Map current DB entries to engine TimetableEntry representation
        List<TimetableEntry> engineEntries = allEntriesForTimetable.stream()
                .filter(e -> !e.getId().equals(entryId)) // exclude the entry being moved
                .map(e -> new TimetableEntry(
                        new Activity(
                                e.getClassId(),
                                e.getSectionId(),
                                e.getSubjectId(),
                                e.getTeacherId(),
                                e.getRoomId(),
                                1
                        ),
                        new Slot(
                                e.getDayOfWeek(),
                                e.getPeriodIndex(),
                                e.getRoomId(),
                                null
                        )
                ))
                .collect(Collectors.toList());

        boolean valid = constraintManager.isValid(activity, candidateSlot, engineEntries);

        if (!valid) {
            return new TimetableMoveResult(false, null, "Move violates scheduling constraints");
        }

        entry.setDayOfWeek(newDay);
        entry.setPeriodIndex(newPeriod);

        timetableEntryRepository.save(entry);

        return new TimetableMoveResult(true, "Entry moved successfully", null);
    }
}

