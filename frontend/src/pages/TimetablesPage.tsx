import { useMemo, useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  Box,
  Button,
  Card,
  CardContent,
  Checkbox,
  Divider,
  FormControlLabel,
  Grid,
  MenuItem,
  Stack,
  TextField,
  Typography,
} from '@mui/material';
import DownloadIcon from '@mui/icons-material/Download';
import AutoFixHighIcon from '@mui/icons-material/AutoFixHigh';
import { enqueueSnackbar } from 'notistack';

import PageHeader from '../components/PageHeader';
import SchoolPicker from '../components/SchoolPicker';
import RequireSchool from '../components/RequireSchool';
import {
  exportClassExcel,
  exportExcel,
  exportTeacherExcel,
  generateTimetableForSchool,
  listClasses,
  listSections,
  listTeachers,
  listTimetables,
} from '../api/endpoints';
import { useActiveSchoolId } from '../app/schoolStore';
import { ErrorState, LoadingState } from '../components/States';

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

type ClassSectionPair = {
  classId: number;
  className: string;
  sectionId: number;
  sectionName: string;
};

export default function TimetablesPage() {
  const qc = useQueryClient();
  const { schoolId } = useActiveSchoolId();

  const [excludeRoomConstraints, setExcludeRoomConstraints] = useState(true);
  const [generateClassId, setGenerateClassId] = useState<number | ''>('');
  const [generateSectionId, setGenerateSectionId] = useState<number | ''>('');
  const [exportingKey, setExportingKey] = useState<string | null>(null);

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

  const generateSectionsQuery = useQuery({
    queryKey: ['sections', generateClassId],
    queryFn: () => listSections(Number(generateClassId)),
    enabled: generateClassId !== '',
  });

  const timetablesQuery = useQuery({
    queryKey: ['timetables', schoolId],
    queryFn: () => listTimetables(schoolId!),
    enabled: !!schoolId,
  });

  const generateMutation = useMutation({
    mutationFn: () =>
      generateTimetableForSchool(schoolId!, {
        excludeRoomConstraints,
        classId: generateClassId === '' ? null : Number(generateClassId),
        sectionId: generateSectionId === '' ? null : Number(generateSectionId),
      }),
    onSuccess: async () => {
      enqueueSnackbar('Timetable generated successfully', { variant: 'success' });
      await qc.invalidateQueries({ queryKey: ['timetables', schoolId] });
      await qc.invalidateQueries({ queryKey: ['grid'] });
    },
    onError: (err) =>
      enqueueSnackbar(err instanceof Error ? err.message : 'Failed to generate', {
        variant: 'error',
      }),
  });

  const exportAllMutation = useMutation({
    mutationFn: () => exportExcel(schoolId!),
    onSuccess: (blob) => {
      downloadBlob(blob, 'school-timetable.xlsx');
      enqueueSnackbar('School timetable downloaded', { variant: 'success' });
    },
    onError: () => enqueueSnackbar('Failed to export', { variant: 'error' }),
  });

  const hasGeneratedTimetable = useMemo(
    () => (timetablesQuery.data ?? []).some((t) => t.generated),
    [timetablesQuery.data],
  );

  const latestGeneratedAt = useMemo(() => {
    const generated = (timetablesQuery.data ?? []).filter((t) => t.generated);
    if (!generated.length) return null;
    return generated[generated.length - 1];
  }, [timetablesQuery.data]);

  const classSectionPairsQuery = useQuery({
    queryKey: ['class-section-pairs', schoolId, classesQuery.data?.map((c) => c.id).join(',')],
    queryFn: async (): Promise<ClassSectionPair[]> => {
      const classes = classesQuery.data ?? [];
      const pairs: ClassSectionPair[] = [];
      for (const cls of classes) {
        if (!cls.id) continue;
        const sections = await listSections(cls.id);
        for (const section of sections) {
          if (!section.id) continue;
          pairs.push({
            classId: cls.id,
            className: cls.name ?? `Class ${cls.id}`,
            sectionId: section.id,
            sectionName: section.name ?? `Section ${section.id}`,
          });
        }
      }
      const grade = (name: string) => {
        const m = name.match(/(\d+)/);
        return m ? Number(m[1]) : Number.MAX_SAFE_INTEGER;
      };
      pairs.sort((a, b) => {
        const g = grade(a.className) - grade(b.className);
        if (g !== 0) return g;
        return a.sectionName.localeCompare(b.sectionName, undefined, { sensitivity: 'base' });
      });
      return pairs;
    },
    enabled: !!schoolId && !!classesQuery.data?.length && hasGeneratedTimetable,
  });

  async function handleClassExport(pair: ClassSectionPair) {
    if (!schoolId) return;
    const key = `class-${pair.classId}-${pair.sectionId}`;
    setExportingKey(key);
    try {
      const blob = await exportClassExcel(schoolId, pair.classId, pair.sectionId);
      downloadBlob(blob, `${pair.className}-${pair.sectionName}-timetable.xlsx`);
      enqueueSnackbar(`Downloaded ${pair.className} ${pair.sectionName}`, { variant: 'success' });
    } catch {
      enqueueSnackbar('Failed to export class timetable', { variant: 'error' });
    } finally {
      setExportingKey(null);
    }
  }

  async function handleTeacherExport(teacherId: number, teacherName: string) {
    if (!schoolId) return;
    const key = `teacher-${teacherId}`;
    setExportingKey(key);
    try {
      const blob = await exportTeacherExcel(schoolId, teacherId);
      downloadBlob(blob, `${teacherName.replace(/\s+/g, '-')}-timetable.xlsx`);
      enqueueSnackbar(`Downloaded ${teacherName}`, { variant: 'success' });
    } catch {
      enqueueSnackbar('Failed to export teacher timetable', { variant: 'error' });
    } finally {
      setExportingKey(null);
    }
  }

  return (
    <Box>
      <PageHeader
        title="Timetables"
        subtitle="Generate school timetables and download Excel files per class or teacher."
        right={
          <>
            <SchoolPicker />
            <Button
              variant="outlined"
              startIcon={<DownloadIcon />}
              disabled={!schoolId || !hasGeneratedTimetable || exportAllMutation.isPending}
              onClick={() => exportAllMutation.mutate()}
              sx={{ borderRadius: 3 }}
            >
              Download Excel
            </Button>
            <Button
              variant="contained"
              startIcon={<AutoFixHighIcon />}
              disabled={!schoolId || generateMutation.isPending}
              onClick={() => generateMutation.mutate()}
              sx={{ borderRadius: 3 }}
            >
              {generateMutation.isPending ? 'Generating (up to 15 min for all classes)…' : 'Generate'}
            </Button>
          </>
        }
      />

      <RequireSchool>
        <Card sx={{ mb: 2 }}>
          <CardContent>
            <Typography variant="h6" fontWeight={800}>
              How it works
            </Typography>
            <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>
              Configure days, periods, and teaching assignments first. Generate for the whole school,
              a single class, or one class section. Other classes stay unchanged when generating
              partially. After generation, download Excel files for each class or teacher below.
            </Typography>
          </CardContent>
        </Card>

        <Card sx={{ mb: 2 }}>
          <CardContent>
            <Typography variant="h6" fontWeight={800}>
              Generation options
            </Typography>
            <Divider sx={{ my: 2 }} />
            <Grid container spacing={1.5}>
              <Grid item xs={12} md={4}>
                <TextField
                  select
                  label="Generate for class (optional)"
                  value={generateClassId}
                  onChange={(e) => {
                    const value = e.target.value ? Number(e.target.value) : '';
                    setGenerateClassId(value);
                    setGenerateSectionId('');
                  }}
                  fullWidth
                >
                  <MenuItem value="">All classes</MenuItem>
                  {(classesQuery.data ?? []).map((c) => (
                    <MenuItem key={c.id} value={c.id}>
                      {c.name}
                    </MenuItem>
                  ))}
                </TextField>
              </Grid>
              <Grid item xs={12} md={4}>
                <TextField
                  select
                  label="Section (optional)"
                  value={generateSectionId}
                  onChange={(e) =>
                    setGenerateSectionId(e.target.value ? Number(e.target.value) : '')
                  }
                  fullWidth
                  disabled={generateClassId === ''}
                  helperText={
                    generateClassId === ''
                      ? 'Select a class first to generate one section only'
                      : 'Leave empty to generate all sections of the selected class'
                  }
                >
                  <MenuItem value="">All sections</MenuItem>
                  {(generateSectionsQuery.data ?? []).map((s) => (
                    <MenuItem key={s.id} value={s.id}>
                      {s.name}
                    </MenuItem>
                  ))}
                </TextField>
              </Grid>
              <Grid item xs={12} md={4} sx={{ display: 'flex', alignItems: 'center' }}>
                <FormControlLabel
                  control={
                    <Checkbox
                      checked={excludeRoomConstraints}
                      onChange={(e) => setExcludeRoomConstraints(e.target.checked)}
                    />
                  }
                  label="Exclude room/capacity/lab constraints (no room assignment required)"
                />
              </Grid>
            </Grid>
            {latestGeneratedAt ? (
              <Typography variant="body2" color="success.main" sx={{ mt: 2 }}>
                Last generated: {latestGeneratedAt.generated ? 'Yes' : 'No'}
                {latestGeneratedAt.academicYear ? ` • ${latestGeneratedAt.academicYear}` : ''}
              </Typography>
            ) : null}
          </CardContent>
        </Card>

        <Card sx={{ mb: 2 }}>
          <CardContent>
            <Typography variant="h6" fontWeight={800} sx={{ mb: 1.5 }}>
              Download class timetables
            </Typography>
            {!hasGeneratedTimetable ? (
              <Typography variant="body2" color="text.secondary">
                Generate a timetable first, then download Excel files for each class and section.
              </Typography>
            ) : classSectionPairsQuery.isLoading ? (
              <LoadingState />
            ) : classSectionPairsQuery.isError ? (
              <ErrorState />
            ) : (
              <Stack spacing={1}>
                {(classSectionPairsQuery.data ?? []).map((pair) => {
                  const key = `class-${pair.classId}-${pair.sectionId}`;
                  return (
                    <Box
                      key={key}
                      sx={{
                        p: 1.5,
                        border: (x) => `1px solid ${x.palette.divider}`,
                        borderRadius: 3,
                        display: 'flex',
                        justifyContent: 'space-between',
                        alignItems: 'center',
                        gap: 2,
                      }}
                    >
                      <Typography fontWeight={700}>
                        {pair.className} — Section {pair.sectionName}
                      </Typography>
                      <Button
                        size="small"
                        variant="outlined"
                        startIcon={<DownloadIcon />}
                        disabled={exportingKey === key}
                        onClick={() => handleClassExport(pair)}
                        sx={{ borderRadius: 3 }}
                      >
                        Excel
                      </Button>
                    </Box>
                  );
                })}
                {!classSectionPairsQuery.data?.length ? (
                  <Typography variant="body2" color="text.secondary">
                    No classes or sections found for this school.
                  </Typography>
                ) : null}
              </Stack>
            )}
          </CardContent>
        </Card>

        <Card>
          <CardContent>
            <Typography variant="h6" fontWeight={800} sx={{ mb: 1.5 }}>
              Download teacher timetables
            </Typography>
            {!hasGeneratedTimetable ? (
              <Typography variant="body2" color="text.secondary">
                Generate a timetable first, then download Excel files for each teacher.
              </Typography>
            ) : teachersQuery.isLoading ? (
              <LoadingState />
            ) : teachersQuery.isError ? (
              <ErrorState />
            ) : (
              <Stack spacing={1}>
                {(teachersQuery.data ?? []).map((teacher) => {
                  if (!teacher.id) return null;
                  const name =
                    [teacher.firstName, teacher.lastName].filter(Boolean).join(' ').trim() ||
                    `Teacher ${teacher.id}`;
                  const key = `teacher-${teacher.id}`;
                  return (
                    <Box
                      key={key}
                      sx={{
                        p: 1.5,
                        border: (x) => `1px solid ${x.palette.divider}`,
                        borderRadius: 3,
                        display: 'flex',
                        justifyContent: 'space-between',
                        alignItems: 'center',
                        gap: 2,
                      }}
                    >
                      <Typography fontWeight={700}>{name}</Typography>
                      <Button
                        size="small"
                        variant="outlined"
                        startIcon={<DownloadIcon />}
                        disabled={exportingKey === key}
                        onClick={() => handleTeacherExport(teacher.id!, name)}
                        sx={{ borderRadius: 3 }}
                      >
                        Excel
                      </Button>
                    </Box>
                  );
                })}
                {!teachersQuery.data?.length ? (
                  <Typography variant="body2" color="text.secondary">
                    No teachers found for this school.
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
