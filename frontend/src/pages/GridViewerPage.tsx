import { useEffect, useMemo, useState } from 'react';
import { useMutation, useQuery } from '@tanstack/react-query';
import {
  Box,
  Button,
  Card,
  CardContent,
  Divider,
  Grid,
  MenuItem,
  Stack,
  TextField,
  Typography,
} from '@mui/material';
import DownloadIcon from '@mui/icons-material/Download';
import { enqueueSnackbar } from 'notistack';

import PageHeader from '../components/PageHeader';
import SchoolPicker from '../components/SchoolPicker';
import RequireSchool from '../components/RequireSchool';
import GridTable from '../components/GridTable';
import SchoolDayGridTable from '../components/SchoolDayGridTable';
import {
  exportExcel,
  getClassGrid,
  getRoomGrid,
  getSchoolGrid,
  getTeacherGrid,
  listClasses,
  listDays,
  listPeriods,
  listRooms,
  listSections,
  listTeachers,
} from '../api/endpoints';
import { useActiveSchoolId } from '../app/schoolStore';
import { ErrorState, LoadingState } from '../components/States';

type Mode = 'SCHOOL' | 'CLASS' | 'TEACHER' | 'ROOM';

function downloadBlob(blob: Blob, filename: string) {
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  a.remove();
  URL.revokeObjectURL(url);
}

export default function GridViewerPage() {
  const { schoolId } = useActiveSchoolId();
  const [mode, setMode] = useState<Mode>('SCHOOL');

  const [classId, setClassId] = useState<number | ''>('');
  const [sectionId, setSectionId] = useState<number | ''>('');
  const [teacherId, setTeacherId] = useState<number | ''>('');
  const [roomId, setRoomId] = useState<number | ''>('');

  const daysQuery = useQuery({
    queryKey: ['days', schoolId],
    queryFn: () => listDays(schoolId!),
    enabled: !!schoolId,
  });
  const periodsQuery = useQuery({
    queryKey: ['periods', schoolId],
    queryFn: () => listPeriods(schoolId!),
    enabled: !!schoolId,
  });

  const classesQuery = useQuery({
    queryKey: ['classes', schoolId],
    queryFn: () => listClasses(schoolId!),
    enabled: !!schoolId,
  });
  const teachersQuery = useQuery({
    queryKey: ['teachers', schoolId],
    queryFn: () => listTeachers(schoolId!),
    enabled: !!schoolId,
  });
  const roomsQuery = useQuery({
    queryKey: ['rooms', schoolId],
    queryFn: () => listRooms(schoolId!),
    enabled: !!schoolId,
  });

  useEffect(() => {
    if (classId === '' && classesQuery.data?.length) setClassId(classesQuery.data[0]!.id!);
  }, [classId, classesQuery.data]);

  const sectionsQuery = useQuery({
    queryKey: ['sections', classId],
    queryFn: () => listSections(Number(classId)),
    enabled: classId !== '',
  });

  useEffect(() => {
    if (sectionId === '' && sectionsQuery.data?.length) setSectionId(sectionsQuery.data[0]!.id!);
  }, [sectionId, sectionsQuery.data]);

  useEffect(() => {
    if (teacherId === '' && teachersQuery.data?.length) setTeacherId(teachersQuery.data[0]!.id!);
  }, [teacherId, teachersQuery.data]);

  useEffect(() => {
    if (roomId === '' && roomsQuery.data?.length) setRoomId(roomsQuery.data[0]!.id!);
  }, [roomId, roomsQuery.data]);

  const gridQuery = useQuery({
    queryKey: ['grid', mode, schoolId, classId, sectionId, teacherId, roomId],
    queryFn: async () => {
      if (!schoolId) throw new Error('No school');
      if (mode === 'SCHOOL') return getSchoolGrid(schoolId);
      if (mode === 'CLASS') return getClassGrid(Number(classId), Number(sectionId));
      if (mode === 'TEACHER') return getTeacherGrid(Number(teacherId));
      return getRoomGrid(Number(roomId));
    },
    enabled:
      !!schoolId &&
      (mode === 'SCHOOL' ||
        (mode === 'CLASS' && classId !== '' && sectionId !== '') ||
        (mode === 'TEACHER' && teacherId !== '') ||
        (mode === 'ROOM' && roomId !== '')),
  });

  const exportMutation = useMutation({
    mutationFn: () => exportExcel(schoolId!),
    onSuccess: (blob) => {
      downloadBlob(blob, 'school-timetable.xlsx');
      enqueueSnackbar('School timetable downloaded', { variant: 'success' });
    },
    onError: () => enqueueSnackbar('Failed to export Excel', { variant: 'error' }),
  });

  const workingDays = useMemo(
    () =>
      (daysQuery.data ?? [])
        .filter((d) => d.workingDay !== false)
        .sort((a, b) => (a.orderIndex ?? 0) - (b.orderIndex ?? 0)),
    [daysQuery.data],
  );

  const sortedPeriods = useMemo(
    () =>
      [...(periodsQuery.data ?? [])].sort(
        (a, b) => (a.orderIndex ?? 0) - (b.orderIndex ?? 0),
      ),
    [periodsQuery.data],
  );

  const dayLabel = useMemo(() => {
    const names = workingDays.map((d) => d.name);
    return (idx: number) => names[idx] ?? `Day ${idx + 1}`;
  }, [workingDays]);

  const periodLabel = useMemo(() => {
    return (idx: number) => {
      const period = sortedPeriods[idx];
      if (!period) {
        return `P${idx + 1}`;
      }
      const time =
        period.startTime && period.endTime
          ? ` (${period.startTime}-${period.endTime})`
          : '';
      return `${period.name}${time}`;
    };
  }, [sortedPeriods]);

  const isBreakPeriod = useMemo(() => {
    return (idx: number) => Boolean(sortedPeriods[idx]?.breakPeriod);
  }, [sortedPeriods]);

  const allDayKeys = useMemo(
    () => workingDays.map((_, index) => index),
    [workingDays],
  );

  const allPeriodKeys = useMemo(() => {
    const grid = gridQuery.data ?? {};
    const keys = new Set<number>();

    sortedPeriods.forEach((_, index) => keys.add(index));

    if (mode === 'SCHOOL') {
      Object.values(grid).forEach((dayMap) => {
        Object.keys(dayMap ?? {}).forEach((key) => keys.add(Number(key)));
      });
    } else {
      Object.values(grid as Record<string, Record<string, unknown>>).forEach((dayMap) => {
        Object.keys(dayMap ?? {}).forEach((key) => keys.add(Number(key)));
      });
    }

    const templateTeaching = sortedPeriods.filter((p) => !p.breakPeriod).length;
    const templateBreaks = sortedPeriods.length - templateTeaching;
    const maxTeaching = workingDays.reduce(
      (max, day) => Math.max(max, day.periodsPerDay ?? 0),
      0,
    );
    const extraTeaching = Math.max(0, maxTeaching - templateTeaching);
    const totalColumns = sortedPeriods.length + extraTeaching;

    for (let i = 0; i < totalColumns; i += 1) {
      keys.add(i);
    }

    if (!keys.size && maxTeaching > 0) {
      for (let i = 0; i < maxTeaching + templateBreaks; i += 1) {
        keys.add(i);
      }
    }

    return Array.from(keys)
      .filter((n) => Number.isFinite(n))
      .sort((a, b) => a - b);
  }, [gridQuery.data, sortedPeriods, workingDays, mode]);

  return (
    <Box>
      <PageHeader
        title="Grid Viewer"
        subtitle="Visualize the schedule by school, class, teacher, or room."
        right={
          <Stack direction="row" spacing={1} alignItems="center">
            <SchoolPicker />
            {mode === 'SCHOOL' ? (
              <Button
                variant="outlined"
                startIcon={<DownloadIcon />}
                disabled={!schoolId || exportMutation.isPending || gridQuery.isError}
                onClick={() => exportMutation.mutate()}
                sx={{ borderRadius: 3 }}
              >
                {exportMutation.isPending ? 'Downloading…' : 'Download Excel'}
              </Button>
            ) : null}
          </Stack>
        }
      />

      <RequireSchool>
        <Card sx={{ mb: 2 }}>
          <CardContent>
            <Typography variant="h6" fontWeight={800}>
              View options
            </Typography>
            <Divider sx={{ my: 2 }} />
            <Grid container spacing={1.5}>
              <Grid item xs={12} md={3}>
                <TextField
                  select
                  label="Mode"
                  value={mode}
                  onChange={(e) => setMode(e.target.value as Mode)}
                  fullWidth
                >
                  <MenuItem value="SCHOOL">School</MenuItem>
                  <MenuItem value="CLASS">Class + Section</MenuItem>
                  <MenuItem value="TEACHER">Teacher</MenuItem>
                  <MenuItem value="ROOM">Room</MenuItem>
                </TextField>
              </Grid>
              {mode === 'CLASS' ? (
                <>
                  <Grid item xs={12} md={4}>
                    <TextField
                      select
                      label="Class"
                      value={classId}
                      onChange={(e) =>
                        setClassId(e.target.value ? Number(e.target.value) : '')
                      }
                      fullWidth
                    >
                      {(classesQuery.data ?? []).map((c) => (
                        <MenuItem key={c.id} value={c.id}>
                          {c.name}
                        </MenuItem>
                      ))}
                    </TextField>
                  </Grid>
                  <Grid item xs={12} md={5}>
                    <TextField
                      select
                      label="Section"
                      value={sectionId}
                      onChange={(e) =>
                        setSectionId(e.target.value ? Number(e.target.value) : '')
                      }
                      fullWidth
                    >
                      {(sectionsQuery.data ?? []).map((s) => (
                        <MenuItem key={s.id} value={s.id}>
                          {s.name}
                        </MenuItem>
                      ))}
                    </TextField>
                  </Grid>
                </>
              ) : null}
              {mode === 'TEACHER' ? (
                <Grid item xs={12} md={9}>
                  <TextField
                    select
                    label="Teacher"
                    value={teacherId}
                    onChange={(e) =>
                      setTeacherId(e.target.value ? Number(e.target.value) : '')
                    }
                    fullWidth
                  >
                    {(teachersQuery.data ?? []).map((t) => (
                      <MenuItem key={t.id} value={t.id}>
                        {t.firstName} {t.lastName}
                      </MenuItem>
                    ))}
                  </TextField>
                </Grid>
              ) : null}
              {mode === 'ROOM' ? (
                <Grid item xs={12} md={9}>
                  <TextField
                    select
                    label="Room"
                    value={roomId}
                    onChange={(e) => setRoomId(e.target.value ? Number(e.target.value) : '')}
                    fullWidth
                  >
                    {(roomsQuery.data ?? []).map((r) => (
                      <MenuItem key={r.id} value={r.id}>
                        {r.name}
                      </MenuItem>
                    ))}
                  </TextField>
                </Grid>
              ) : null}
            </Grid>
          </CardContent>
        </Card>

        <Card>
          <CardContent>
            <Stack
              direction={{ xs: 'column', sm: 'row' }}
              justifyContent="space-between"
              alignItems={{ xs: 'stretch', sm: 'center' }}
              spacing={1}
              sx={{ mb: 1.5 }}
            >
              <Typography variant="h6" fontWeight={800}>
                Timetable grid
                {mode === 'SCHOOL' ? (
                  <Typography component="span" variant="body2" color="text.secondary" sx={{ ml: 1 }}>
                    — teacher-wise (Mon–Sat × periods)
                  </Typography>
                ) : null}
              </Typography>
              {mode === 'SCHOOL' ? (
                <Button
                  variant="contained"
                  startIcon={<DownloadIcon />}
                  disabled={!schoolId || exportMutation.isPending || gridQuery.isError}
                  onClick={() => exportMutation.mutate()}
                  sx={{ borderRadius: 3 }}
                >
                  {exportMutation.isPending ? 'Downloading…' : 'Download Excel'}
                </Button>
              ) : null}
            </Stack>
            {gridQuery.isLoading ? (
              <LoadingState />
            ) : gridQuery.isError ? (
              <ErrorState description="No grid found yet. Create timetables, generate, then return here." />
            ) : mode === 'SCHOOL' ? (
              <SchoolDayGridTable
                grid={(gridQuery.data ?? {}) as import('../api/endpoints').SchoolDayGridMap}
                dayKeys={allDayKeys}
                periodKeys={allPeriodKeys}
                dayLabel={dayLabel}
                periodLabel={periodLabel}
                isBreakPeriod={isBreakPeriod}
              />
            ) : (
              <GridTable
                grid={(gridQuery.data ?? {}) as import('../api/endpoints').GridMap}
                dayKeys={allDayKeys}
                periodKeys={allPeriodKeys}
                dayLabel={dayLabel}
                periodLabel={periodLabel}
                isBreakPeriod={isBreakPeriod}
              />
            )}
          </CardContent>
        </Card>
      </RequireSchool>
    </Box>
  );
}
