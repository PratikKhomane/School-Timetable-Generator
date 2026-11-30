import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  Box,
  Button,
  Card,
  CardContent,
  Divider,
  MenuItem,
  Stack,
  TextField,
  Typography,
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import AutoFixHighIcon from '@mui/icons-material/AutoFixHigh';
import { enqueueSnackbar } from 'notistack';

import PageHeader from '../components/PageHeader';
import SchoolPicker from '../components/SchoolPicker';
import RequireSchool from '../components/RequireSchool';
import {
  applyClassSubjectTemplate,
  createClass,
  deleteClass,
  deleteClassSubject,
  listClasses,
  listClassSubjects,
  updateClass,
} from '../api/endpoints';
import { useActiveSchoolId } from '../app/schoolStore';
import { ErrorState, LoadingState } from '../components/States';

export default function ClassesPage() {
  const qc = useQueryClient();
  const { schoolId } = useActiveSchoolId();
  const [name, setName] = useState('');
  const [gradeLevel, setGradeLevel] = useState<number | ''>('');
  const [editingId, setEditingId] = useState<number | null>(null);
  const [selectedClassId, setSelectedClassId] = useState<number | ''>('');

  const query = useQuery({
    queryKey: ['classes', schoolId],
    queryFn: () => listClasses(schoolId!),
    enabled: !!schoolId,
  });

  const offeringsQuery = useQuery({
    queryKey: ['class-subjects', selectedClassId],
    queryFn: () => listClassSubjects(Number(selectedClassId)),
    enabled: selectedClassId !== '',
  });

  const mutation = useMutation({
    mutationFn: (payload: { id?: number; schoolId: number; name: string; gradeLevel?: number | null }) =>
      payload.id ? updateClass(payload.id, payload) : createClass(payload),
    onSuccess: async () => {
      enqueueSnackbar('Class saved', { variant: 'success' });
      setName('');
      setGradeLevel('');
      setEditingId(null);
      await qc.invalidateQueries({ queryKey: ['classes', schoolId] });
    },
    onError: () => enqueueSnackbar('Failed to save class', { variant: 'error' }),
  });

  const templateMutation = useMutation({
    mutationFn: () => applyClassSubjectTemplate(Number(selectedClassId)),
    onSuccess: async () => {
      enqueueSnackbar('Grade subject template applied', { variant: 'success' });
      await qc.invalidateQueries({ queryKey: ['class-subjects', selectedClassId] });
    },
    onError: () =>
      enqueueSnackbar('Failed to apply template. Set grade level and add subjects first.', {
        variant: 'error',
      }),
  });

  return (
    <Box>
      <PageHeader
        title="Classes"
        subtitle="Define classes/grades and configure which subjects apply per grade band."
        right={<SchoolPicker />}
      />

      <RequireSchool>
        <Card sx={{ mb: 2 }}>
          <CardContent>
            <Typography variant="h6" fontWeight={800}>
              {editingId ? 'Edit class' : 'Add class'}
            </Typography>
            <Divider sx={{ my: 2 }} />
            <Stack direction={{ xs: 'column', md: 'row' }} spacing={1.5}>
              <TextField
                label="Class name"
                value={name}
                onChange={(e) => setName(e.target.value)}
                fullWidth
                placeholder="e.g. Class 9"
              />
              <TextField
                label="Grade level"
                type="number"
                value={gradeLevel}
                onChange={(e) =>
                  setGradeLevel(e.target.value ? Number(e.target.value) : '')
                }
                fullWidth
                helperText="5-6: combined SST; 7-8: Science+Sociology; 9-10: splits"
              />
              <Button
                variant="contained"
                startIcon={<AddIcon />}
                disabled={!name || mutation.isPending}
                onClick={() =>
                  mutation.mutate({
                    id: editingId ?? undefined,
                    schoolId: schoolId!,
                    name,
                    gradeLevel: gradeLevel === '' ? null : Number(gradeLevel),
                  })
                }
                sx={{ borderRadius: 3, px: 3, whiteSpace: 'nowrap' }}
              >
                {editingId ? 'Update' : 'Add'}
              </Button>
            </Stack>
          </CardContent>
        </Card>

        <Card sx={{ mb: 2 }}>
          <CardContent>
            <Typography variant="h6" fontWeight={800} sx={{ mb: 1.5 }}>
              Classes
            </Typography>
            {query.isLoading ? (
              <LoadingState />
            ) : query.isError ? (
              <ErrorState />
            ) : (
              <Stack spacing={1}>
                {(query.data ?? []).map((c) => (
                  <Box
                    key={c.id}
                    sx={{
                      p: 1.5,
                      border: (x) => `1px solid ${x.palette.divider}`,
                      borderRadius: 3,
                      display: 'flex',
                      justifyContent: 'space-between',
                      gap: 2,
                      alignItems: 'center',
                      bgcolor: 'background.default',
                    }}
                  >
                    <Box>
                      <Typography fontWeight={800}>{c.name}</Typography>
                      <Typography variant="body2" color="text.secondary">
                        Grade: {c.gradeLevel ?? '—'}
                      </Typography>
                    </Box>
                    <Stack direction="row" spacing={1}>
                      <Button
                        size="small"
                        variant="outlined"
                        onClick={() => {
                          setEditingId(c.id!);
                          setName(c.name);
                          setGradeLevel(c.gradeLevel ?? '');
                        }}
                      >
                        Edit
                      </Button>
                      <Button
                        size="small"
                        color="error"
                        variant="outlined"
                        onClick={async () => {
                          await deleteClass(c.id!);
                          enqueueSnackbar('Class deleted', { variant: 'success' });
                          await qc.invalidateQueries({ queryKey: ['classes', schoolId] });
                        }}
                      >
                        Delete
                      </Button>
                    </Stack>
                  </Box>
                ))}
                {!query.data?.length ? (
                  <Typography variant="body2" color="text.secondary">
                    No classes yet.
                  </Typography>
                ) : null}
              </Stack>
            )}
          </CardContent>
        </Card>

        <Card>
          <CardContent>
            <Typography variant="h6" fontWeight={800}>
              Class subject offerings
            </Typography>
            <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
              Only subjects listed here are scheduled for that class during generation.
            </Typography>
            <Stack direction={{ xs: 'column', md: 'row' }} spacing={1.5} sx={{ mb: 2 }}>
              <TextField
                select
                label="Class"
                value={selectedClassId}
                onChange={(e) =>
                  setSelectedClassId(e.target.value ? Number(e.target.value) : '')
                }
                fullWidth
              >
                {(query.data ?? []).map((c) => (
                  <MenuItem key={c.id} value={c.id}>
                    {c.name} (Grade {c.gradeLevel ?? '?'})
                  </MenuItem>
                ))}
              </TextField>
              <Button
                variant="contained"
                startIcon={<AutoFixHighIcon />}
                disabled={selectedClassId === '' || templateMutation.isPending}
                onClick={() => templateMutation.mutate()}
                sx={{ borderRadius: 3, whiteSpace: 'nowrap' }}
              >
                Apply grade template
              </Button>
            </Stack>
            {selectedClassId === '' ? (
              <Typography variant="body2" color="text.secondary">
                Select a class to view or auto-configure subjects.
              </Typography>
            ) : offeringsQuery.isLoading ? (
              <LoadingState />
            ) : (
              <Stack spacing={1}>
                {(offeringsQuery.data ?? []).map((o) => (
                  <Box
                    key={o.id}
                    sx={{
                      p: 1.5,
                      border: (x) => `1px solid ${x.palette.divider}`,
                      borderRadius: 3,
                      display: 'flex',
                      justifyContent: 'space-between',
                      alignItems: 'center',
                    }}
                  >
                    <Box>
                      <Typography fontWeight={800}>{o.subjectName}</Typography>
                      <Typography variant="body2" color="text.secondary">
                        {o.subjectCategory ?? '—'} • Periods/week: {o.periodsPerWeek ?? '—'}
                      </Typography>
                    </Box>
                    <Button
                      size="small"
                      color="error"
                      variant="outlined"
                      onClick={async () => {
                        await deleteClassSubject(o.id!);
                        await qc.invalidateQueries({ queryKey: ['class-subjects', selectedClassId] });
                      }}
                    >
                      Remove
                    </Button>
                  </Box>
                ))}
                {!offeringsQuery.data?.length ? (
                  <Typography variant="body2" color="text.secondary">
                    No offerings yet. Click &quot;Apply grade template&quot; after adding subjects.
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
