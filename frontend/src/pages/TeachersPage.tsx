import { useMemo, useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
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
import Autocomplete from '@mui/material/Autocomplete';
import AddIcon from '@mui/icons-material/Add';
import { enqueueSnackbar } from 'notistack';

import PageHeader from '../components/PageHeader';
import SchoolPicker from '../components/SchoolPicker';
import RequireSchool from '../components/RequireSchool';
import {
  assignTeacherSubject,
  createTeacher,
  deleteTeacher,
  listClasses,
  listSections,
  listSubjects,
  listTeachers,
  updateTeacher,
} from '../api/endpoints';
import { useActiveSchoolId } from '../app/schoolStore';
import { ErrorState, LoadingState } from '../components/States';
import type { SubjectDTO } from '../api/types';

export default function TeachersPage() {
  const qc = useQueryClient();
  const { schoolId } = useActiveSchoolId();

  const [firstName, setFirstName] = useState('');
  const [lastName, setLastName] = useState('');
  const [education, setEducation] = useState('');
  const [maxWeeklyPeriods, setMaxWeeklyPeriods] = useState<number>(30);
  const [qualificationLevel, setQualificationLevel] = useState('');
  const [selectedSubjects, setSelectedSubjects] = useState<SubjectDTO[]>([]);
  const [classTeacherClassId, setClassTeacherClassId] = useState<number | ''>('');
  const [classTeacherSectionId, setClassTeacherSectionId] = useState<number | ''>('');
  const [editingId, setEditingId] = useState<number | null>(null);

  const query = useQuery({
    queryKey: ['teachers', schoolId],
    queryFn: () => listTeachers(schoolId!),
    enabled: !!schoolId,
  });

  const subjectsQuery = useQuery({
    queryKey: ['subjects', schoolId],
    queryFn: () => listSubjects(schoolId!),
    enabled: !!schoolId,
  });

  const classesQuery = useQuery({
    queryKey: ['classes', schoolId],
    queryFn: () => listClasses(schoolId!),
    enabled: !!schoolId,
  });

  const classTeacherSectionsQuery = useQuery({
    queryKey: ['sections', classTeacherClassId],
    queryFn: () => listSections(Number(classTeacherClassId)),
    enabled: classTeacherClassId !== '',
  });

  const mutation = useMutation({
    mutationFn: async (payload: {
      id?: number;
      schoolId: number;
      firstName: string;
      lastName: string;
      education?: string | null;
      weeklyWorkHours?: number | null;
      qualificationLevel?: string | null;
      classTeacherOfClassId?: number | null;
      classTeacherOfSectionId?: number | null;
    }) => {
      const saved = payload.id
        ? await updateTeacher(payload.id, payload)
        : await createTeacher(payload);
      if (!payload.id && selectedSubjects.length) {
        await Promise.all(
          selectedSubjects.map((subject) =>
            assignTeacherSubject({ teacherId: saved.id!, subjectId: subject.id! }),
          ),
        );
      }
      return saved;
    },
    onSuccess: async () => {
      enqueueSnackbar(editingId ? 'Teacher updated' : 'Teacher added', { variant: 'success' });
      setFirstName('');
      setLastName('');
      setEducation('');
      setMaxWeeklyPeriods(30);
      setQualificationLevel('');
      setSelectedSubjects([]);
      setClassTeacherClassId('');
      setClassTeacherSectionId('');
      setEditingId(null);
      await qc.invalidateQueries({ queryKey: ['teachers', schoolId] });
    },
    onError: () => enqueueSnackbar('Failed to save teacher', { variant: 'error' }),
  });

  return (
    <Box>
      <PageHeader
        title="Teachers"
        subtitle="Add teachers, their max weekly periods, and subject capabilities."
        right={<SchoolPicker />}
      />

      <RequireSchool>
        <Card sx={{ mb: 2 }}>
          <CardContent>
            <Typography variant="h6" fontWeight={800}>
              {editingId ? 'Edit teacher' : 'Add teacher'}
            </Typography>
            <Divider sx={{ my: 2 }} />
            <Grid container spacing={1.5}>
              <Grid item xs={12} md={6}>
                <TextField
                  label="First name"
                  value={firstName}
                  onChange={(e) => setFirstName(e.target.value)}
                  fullWidth
                />
              </Grid>
              <Grid item xs={12} md={6}>
                <TextField
                  label="Last name"
                  value={lastName}
                  onChange={(e) => setLastName(e.target.value)}
                  fullWidth
                />
              </Grid>
              <Grid item xs={12} md={6}>
                <TextField
                  label="Education"
                  value={education}
                  onChange={(e) => setEducation(e.target.value)}
                  fullWidth
                />
              </Grid>
              <Grid item xs={12} md={6}>
                <TextField
                  label="Max periods per week"
                  type="number"
                  value={maxWeeklyPeriods}
                  onChange={(e) => setMaxWeeklyPeriods(Number(e.target.value))}
                  fullWidth
                />
              </Grid>
              <Grid item xs={12} md={6}>
                <TextField
                  label="Qualification level (e.g. Math Teacher → Class 6-10)"
                  value={qualificationLevel}
                  onChange={(e) => setQualificationLevel(e.target.value)}
                  fullWidth
                  helperText="Use consistent bands like Junior / Senior to prevent junior teachers on advanced classes."
                />
              </Grid>
              <Grid item xs={12} md={6}>
                <TextField
                  select
                  label="Class teacher of (class)"
                  value={classTeacherClassId}
                  onChange={(e) => {
                    setClassTeacherClassId(e.target.value ? Number(e.target.value) : '');
                    setClassTeacherSectionId('');
                  }}
                  fullWidth
                  helperText="Optional. Class teacher gets period 1 every day for this class."
                >
                  <MenuItem value="">None</MenuItem>
                  {(classesQuery.data ?? []).map((c) => (
                    <MenuItem key={c.id} value={c.id}>
                      {c.name}
                    </MenuItem>
                  ))}
                </TextField>
              </Grid>
              <Grid item xs={12} md={6}>
                <TextField
                  select
                  label="Class teacher of (section)"
                  value={classTeacherSectionId}
                  onChange={(e) =>
                    setClassTeacherSectionId(e.target.value ? Number(e.target.value) : '')
                  }
                  fullWidth
                  disabled={classTeacherClassId === ''}
                >
                  <MenuItem value="">None</MenuItem>
                  {(classTeacherSectionsQuery.data ?? []).map((s) => (
                    <MenuItem key={s.id} value={s.id}>
                      {s.name}
                    </MenuItem>
                  ))}
                </TextField>
              </Grid>
              <Grid item xs={12} md={6}>
                <Autocomplete
                  multiple
                  options={subjectsQuery.data ?? []}
                  loading={subjectsQuery.isLoading}
                  getOptionLabel={(option) => option.name}
                  value={selectedSubjects}
                  onChange={(_, value) => {
                    setSelectedSubjects(value);
                  }}
                  renderInput={(params) => (
                    <TextField
                      {...params}
                      label="Subjects this teacher can teach"
                      placeholder="Select one or more subjects"
                    />
                  )}
                />
              </Grid>
            </Grid>
            <Stack direction="row" justifyContent="flex-end" sx={{ mt: 2 }}>
              <Button
                variant="contained"
                startIcon={<AddIcon />}
                disabled={!firstName || !lastName || !schoolId || mutation.isPending}
                onClick={() =>
                  mutation.mutate({
                    id: editingId ?? undefined,
                    schoolId: schoolId!,
                    firstName,
                    lastName,
                    education: education || null,
                    weeklyWorkHours: maxWeeklyPeriods || null,
                    qualificationLevel: qualificationLevel || null,
                    classTeacherOfClassId:
                      classTeacherClassId === '' ? null : Number(classTeacherClassId),
                    classTeacherOfSectionId:
                      classTeacherSectionId === '' ? null : Number(classTeacherSectionId),
                  })
                }
                sx={{ borderRadius: 3, px: 3 }}
              >
                {editingId ? 'Update' : 'Add'}
              </Button>
            </Stack>
          </CardContent>
        </Card>

        <Card>
          <CardContent>
            <Typography variant="h6" fontWeight={800} sx={{ mb: 1.5 }}>
              Teachers
            </Typography>
            {query.isLoading ? (
              <LoadingState />
            ) : query.isError ? (
              <ErrorState />
            ) : (
              <Stack spacing={1}>
                {(query.data ?? []).map((t) => (
                  <Box
                    key={t.id}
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
                      <Typography fontWeight={800}>
                        {t.firstName} {t.lastName}
                      </Typography>
                      <Typography variant="body2" color="text.secondary">
                        {t.education || '—'} • Max periods/week: {t.weeklyWorkHours ?? '—'}
                        {t.classTeacherOfClassId && t.classTeacherOfSectionId
                          ? ' • Class teacher assigned'
                          : ''}
                      </Typography>
                    </Box>
                    <Stack direction="row" spacing={1}>
                      <Button
                        size="small"
                        variant="outlined"
                        onClick={() => {
                          setEditingId(t.id!);
                          setFirstName(t.firstName);
                          setLastName(t.lastName);
                          setEducation(t.education ?? '');
                          setMaxWeeklyPeriods(t.weeklyWorkHours ?? 30);
                          setQualificationLevel(t.qualificationLevel ?? '');
                          setClassTeacherClassId(t.classTeacherOfClassId ?? '');
                          setClassTeacherSectionId(t.classTeacherOfSectionId ?? '');
                        }}
                      >
                        Edit
                      </Button>
                      <Button
                        size="small"
                        color="error"
                        variant="outlined"
                        onClick={async () => {
                          await deleteTeacher(t.id!);
                          enqueueSnackbar('Teacher deleted', { variant: 'success' });
                          await qc.invalidateQueries({ queryKey: ['teachers', schoolId] });
                        }}
                      >
                        Delete
                      </Button>
                    </Stack>
                  </Box>
                ))}
                {!query.data?.length ? (
                  <Typography variant="body2" color="text.secondary">
                    No teachers yet.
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

