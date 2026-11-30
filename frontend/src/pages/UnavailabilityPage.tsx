import { useEffect, useMemo, useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  Box,
  Button,
  Card,
  CardContent,
  Divider,
  Grid,
  IconButton,
  MenuItem,
  Stack,
  TextField,
  Typography,
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import DeleteIcon from '@mui/icons-material/Delete';
import EditIcon from '@mui/icons-material/Edit';
import SaveIcon from '@mui/icons-material/Save';
import CloseIcon from '@mui/icons-material/Close';
import { enqueueSnackbar } from 'notistack';

import PageHeader from '../components/PageHeader';
import SchoolPicker from '../components/SchoolPicker';
import RequireSchool from '../components/RequireSchool';
import {
  createUnavailability,
  deleteUnavailability,
  listDays,
  listPeriods,
  listTeachers,
  listUnavailability,
  updateUnavailability,
} from '../api/endpoints';
import type { TeacherUnavailabilityDTO } from '../api/types';
import { useActiveSchoolId } from '../app/schoolStore';
import { ErrorState, LoadingState } from '../components/States';

export default function UnavailabilityPage() {
  const qc = useQueryClient();
  const { schoolId } = useActiveSchoolId();

  const teachersQuery = useQuery({
    queryKey: ['teachers', schoolId],
    queryFn: () => listTeachers(schoolId!),
    enabled: !!schoolId,
  });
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

  const [teacherId, setTeacherId] = useState<number | ''>('');
  const [dayId, setDayId] = useState<number | ''>('');
  const [periodId, setPeriodId] = useState<number | ''>('');
  const [editingId, setEditingId] = useState<number | null>(null);
  const [editDayId, setEditDayId] = useState<number | ''>('');
  const [editPeriodId, setEditPeriodId] = useState<number | ''>('');

  useEffect(() => {
    if (teacherId === '' && teachersQuery.data?.length) setTeacherId(teachersQuery.data[0]!.id!);
  }, [teacherId, teachersQuery.data]);

  useEffect(() => {
    if (dayId === '' && daysQuery.data?.length) setDayId(daysQuery.data[0]!.id!);
  }, [dayId, daysQuery.data]);

  useEffect(() => {
    if (periodId === '' && periodsQuery.data?.length) setPeriodId(periodsQuery.data[0]!.id!);
  }, [periodId, periodsQuery.data]);

  const listQuery = useQuery({
    queryKey: ['unavailability', teacherId],
    queryFn: () => listUnavailability(Number(teacherId)),
    enabled: teacherId !== '',
  });

  const teacherNameById = useMemo(() => {
    const map = new Map<number, string>();
    for (const t of teachersQuery.data ?? []) {
      if (t.id != null) map.set(t.id, `${t.firstName ?? ''} ${t.lastName ?? ''}`.trim());
    }
    return map;
  }, [teachersQuery.data]);

  const dayNameById = useMemo(() => {
    const map = new Map<number, string>();
    for (const d of daysQuery.data ?? []) {
      if (d.id != null) map.set(d.id, d.name ?? `Day ${d.id}`);
    }
    return map;
  }, [daysQuery.data]);

  const periodNameById = useMemo(() => {
    const map = new Map<number, string>();
    for (const p of periodsQuery.data ?? []) {
      if (p.id != null) {
        const time =
          p.startTime && p.endTime ? ` (${p.startTime}-${p.endTime})` : '';
        map.set(p.id, `${p.name ?? `Period ${p.id}`}${time}`);
      }
    }
    return map;
  }, [periodsQuery.data]);

  const ready = useMemo(
    () => schoolId && teacherId !== '' && dayId !== '' && periodId !== '',
    [schoolId, teacherId, dayId, periodId],
  );

  const createMutation = useMutation({
    mutationFn: createUnavailability,
    onSuccess: async () => {
      enqueueSnackbar('Unavailability saved', { variant: 'success' });
      await qc.invalidateQueries({ queryKey: ['unavailability', teacherId] });
    },
    onError: () => enqueueSnackbar('Failed to save', { variant: 'error' }),
  });

  const updateMutation = useMutation({
    mutationFn: ({ id, payload }: { id: number; payload: TeacherUnavailabilityDTO }) =>
      updateUnavailability(id, payload),
    onSuccess: async () => {
      enqueueSnackbar('Unavailability updated', { variant: 'success' });
      setEditingId(null);
      await qc.invalidateQueries({ queryKey: ['unavailability', teacherId] });
    },
    onError: () => enqueueSnackbar('Failed to update', { variant: 'error' }),
  });

  const deleteMutation = useMutation({
    mutationFn: deleteUnavailability,
    onSuccess: async () => {
      enqueueSnackbar('Unavailability deleted', { variant: 'success' });
      await qc.invalidateQueries({ queryKey: ['unavailability', teacherId] });
    },
    onError: () => enqueueSnackbar('Failed to delete', { variant: 'error' }),
  });

  function startEdit(row: TeacherUnavailabilityDTO) {
    setEditingId(row.id ?? null);
    setEditDayId(row.dayId);
    setEditPeriodId(row.periodId);
  }

  return (
    <Box>
      <PageHeader
        title="Teacher Unavailability"
        subtitle="Block, edit, or remove specific day+period slots for a teacher."
        right={<SchoolPicker />}
      />

      <RequireSchool>
        <Card sx={{ mb: 2 }}>
          <CardContent>
            <Typography variant="h6" fontWeight={800}>
              Add blocked slot
            </Typography>
            <Divider sx={{ my: 2 }} />
            <Grid container spacing={1.5}>
              <Grid item xs={12} md={4}>
                <TextField
                  select
                  label="Teacher"
                  value={teacherId}
                  onChange={(e) => setTeacherId(e.target.value ? Number(e.target.value) : '')}
                  fullWidth
                >
                  {(teachersQuery.data ?? []).map((t) => (
                    <MenuItem key={t.id} value={t.id}>
                      {t.firstName} {t.lastName}
                    </MenuItem>
                  ))}
                </TextField>
              </Grid>
              <Grid item xs={12} md={4}>
                <TextField
                  select
                  label="Day"
                  value={dayId}
                  onChange={(e) => setDayId(e.target.value ? Number(e.target.value) : '')}
                  fullWidth
                >
                  {(daysQuery.data ?? []).map((d) => (
                    <MenuItem key={d.id} value={d.id}>
                      {d.name}
                    </MenuItem>
                  ))}
                </TextField>
              </Grid>
              <Grid item xs={12} md={4}>
                <TextField
                  select
                  label="Period"
                  value={periodId}
                  onChange={(e) => setPeriodId(e.target.value ? Number(e.target.value) : '')}
                  fullWidth
                >
                  {(periodsQuery.data ?? []).map((p) => (
                    <MenuItem key={p.id} value={p.id}>
                      {p.name} {p.startTime}-{p.endTime}
                    </MenuItem>
                  ))}
                </TextField>
              </Grid>
            </Grid>
            <Stack direction="row" justifyContent="flex-end" sx={{ mt: 2 }}>
              <Button
                variant="contained"
                startIcon={<AddIcon />}
                disabled={!ready || createMutation.isPending}
                onClick={() =>
                  createMutation.mutate({
                    schoolId: schoolId!,
                    teacherId: Number(teacherId),
                    dayId: Number(dayId),
                    periodId: Number(periodId),
                  })
                }
                sx={{ borderRadius: 3, px: 3 }}
              >
                Save
              </Button>
            </Stack>
          </CardContent>
        </Card>

        <Card>
          <CardContent>
            <Typography variant="h6" fontWeight={800} sx={{ mb: 1.5 }}>
              Blocked slots
            </Typography>
            {teachersQuery.isLoading ||
            daysQuery.isLoading ||
            periodsQuery.isLoading ||
            listQuery.isLoading ? (
              <LoadingState />
            ) : teachersQuery.isError ||
              daysQuery.isError ||
              periodsQuery.isError ||
              listQuery.isError ? (
              <ErrorState />
            ) : (
              <Stack spacing={1}>
                {(listQuery.data ?? []).map((u) => {
                  const isEditing = editingId === u.id;
                  return (
                    <Box
                      key={u.id}
                      sx={{
                        p: 1.5,
                        border: (x) => `1px solid ${x.palette.divider}`,
                        borderRadius: 3,
                        bgcolor: 'background.default',
                      }}
                    >
                      {isEditing ? (
                        <Grid container spacing={1.5} alignItems="center">
                          <Grid item xs={12} md={4}>
                            <TextField
                              select
                              label="Day"
                              value={editDayId}
                              onChange={(e) =>
                                setEditDayId(e.target.value ? Number(e.target.value) : '')
                              }
                              fullWidth
                              size="small"
                            >
                              {(daysQuery.data ?? []).map((d) => (
                                <MenuItem key={d.id} value={d.id}>
                                  {d.name}
                                </MenuItem>
                              ))}
                            </TextField>
                          </Grid>
                          <Grid item xs={12} md={4}>
                            <TextField
                              select
                              label="Period"
                              value={editPeriodId}
                              onChange={(e) =>
                                setEditPeriodId(e.target.value ? Number(e.target.value) : '')
                              }
                              fullWidth
                              size="small"
                            >
                              {(periodsQuery.data ?? []).map((p) => (
                                <MenuItem key={p.id} value={p.id}>
                                  {p.name} {p.startTime}-{p.endTime}
                                </MenuItem>
                              ))}
                            </TextField>
                          </Grid>
                          <Grid item xs={12} md={4}>
                            <Stack direction="row" spacing={1} justifyContent="flex-end">
                              <IconButton
                                color="primary"
                                disabled={
                                  editDayId === '' ||
                                  editPeriodId === '' ||
                                  updateMutation.isPending
                                }
                                onClick={() =>
                                  updateMutation.mutate({
                                    id: u.id!,
                                    payload: {
                                      schoolId: u.schoolId,
                                      teacherId: u.teacherId,
                                      dayId: Number(editDayId),
                                      periodId: Number(editPeriodId),
                                    },
                                  })
                                }
                              >
                                <SaveIcon />
                              </IconButton>
                              <IconButton onClick={() => setEditingId(null)}>
                                <CloseIcon />
                              </IconButton>
                            </Stack>
                          </Grid>
                        </Grid>
                      ) : (
                        <Stack
                          direction="row"
                          justifyContent="space-between"
                          alignItems="center"
                          gap={2}
                        >
                          <Box>
                            <Typography fontWeight={800}>
                              {teacherNameById.get(u.teacherId) || 'Teacher'} •{' '}
                              {dayNameById.get(u.dayId) || 'Day'} •{' '}
                              {periodNameById.get(u.periodId) || 'Period'}
                            </Typography>
                          </Box>
                          <Stack direction="row" spacing={0.5}>
                            <IconButton size="small" onClick={() => startEdit(u)}>
                              <EditIcon fontSize="small" />
                            </IconButton>
                            <IconButton
                              size="small"
                              color="error"
                              disabled={deleteMutation.isPending}
                              onClick={() => {
                                if (u.id != null) deleteMutation.mutate(u.id);
                              }}
                            >
                              <DeleteIcon fontSize="small" />
                            </IconButton>
                          </Stack>
                        </Stack>
                      )}
                    </Box>
                  );
                })}
                {!listQuery.data?.length ? (
                  <Typography variant="body2" color="text.secondary">
                    No blocked slots yet.
                  </Typography>
                ) : null}
              </Stack>
            )}
          </CardContent>
        </Card>
      </RequireSchool>
    </Box>
  );
}
