import { useEffect, useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import {
  Box,
  Card,
  CardContent,
  Divider,
  MenuItem,
  Stack,
  TextField,
  Typography,
} from '@mui/material';

import PageHeader from '../components/PageHeader';
import SchoolPicker from '../components/SchoolPicker';
import RequireSchool from '../components/RequireSchool';
import { getConflicts, listClasses, listSections, listTimetables } from '../api/endpoints';
import { useActiveSchoolId } from '../app/schoolStore';
import { EmptyState, ErrorState, LoadingState } from '../components/States';

export default function ConflictsPage() {
  const { schoolId } = useActiveSchoolId();
  const [timetableId, setTimetableId] = useState<number | ''>('');

  const timetablesQuery = useQuery({
    queryKey: ['timetables', schoolId],
    queryFn: () => listTimetables(schoolId!),
    enabled: !!schoolId,
  });

  const classesQuery = useQuery({
    queryKey: ['classes', schoolId],
    queryFn: () => listClasses(schoolId!),
    enabled: !!schoolId,
  });

  const classSectionLabelsQuery = useQuery({
    queryKey: ['conflict-class-section-labels', schoolId, classesQuery.data?.map((c) => c.id).join(',')],
    queryFn: async () => {
      const classNameById = new Map<number, string>();
      const sectionNameById = new Map<number, string>();
      for (const cls of classesQuery.data ?? []) {
        if (cls.id == null) continue;
        classNameById.set(cls.id, cls.name);
        const sections = await listSections(cls.id);
        for (const section of sections) {
          if (section.id != null) sectionNameById.set(section.id, section.name);
        }
      }
      return { classNameById, sectionNameById };
    },
    enabled: !!schoolId && !!classesQuery.data?.length,
  });

  useEffect(() => {
    if (timetableId === '' && timetablesQuery.data?.length) {
      setTimetableId(timetablesQuery.data[0]!.id!);
    }
  }, [timetableId, timetablesQuery.data]);

  const conflictsQuery = useQuery({
    queryKey: ['conflicts', timetableId],
    queryFn: () => getConflicts(Number(timetableId)),
    enabled: timetableId !== '',
  });

  return (
    <Box>
      <PageHeader
        title="Conflict Analysis"
        subtitle="Analyze hard/soft constraint violations for a timetable."
        right={<SchoolPicker />}
      />

      <RequireSchool>
        <Card sx={{ mb: 2 }}>
          <CardContent>
            <Typography variant="h6" fontWeight={800}>
              Select timetable
            </Typography>
            <Divider sx={{ my: 2 }} />
            <TextField
              select
              label="Timetable"
              value={timetableId}
              onChange={(e) =>
                setTimetableId(e.target.value ? Number(e.target.value) : '')
              }
              fullWidth
            >
              {(timetablesQuery.data ?? []).map((t) => {
                const className =
                  classSectionLabelsQuery.data?.classNameById.get(t.classId) ?? `Class ${t.classId}`;
                const sectionName =
                  classSectionLabelsQuery.data?.sectionNameById.get(t.sectionId) ??
                  `Section ${t.sectionId}`;
                return (
                  <MenuItem key={t.id} value={t.id}>
                    {className} / {sectionName} • {t.academicYear}
                    {t.generated ? '' : ' (not generated)'}
                  </MenuItem>
                );
              })}
            </TextField>
          </CardContent>
        </Card>

        <Card>
          <CardContent>
            <Typography variant="h6" fontWeight={800} sx={{ mb: 1.5 }}>
              Conflicts
            </Typography>
            {timetablesQuery.isLoading || conflictsQuery.isLoading ? (
              <LoadingState />
            ) : timetablesQuery.isError || conflictsQuery.isError ? (
              <ErrorState />
            ) : conflictsQuery.data?.length ? (
              <Stack spacing={1.25}>
                {conflictsQuery.data.map((c, idx) => (
                  <Box
                    key={idx}
                    sx={{
                      p: 1.5,
                      border: (t) => `1px solid ${t.palette.divider}`,
                      borderRadius: 3,
                      bgcolor: 'background.default',
                    }}
                  >
                    <Typography fontWeight={900}>
                      {c.className || 'Class'} / {c.sectionName || 'Section'} •{' '}
                      {c.subjectName || 'Subject'}
                    </Typography>
                    <Stack spacing={0.75} sx={{ mt: 1 }}>
                      {c.violations.map((v, j) => (
                        <Box key={j}>
                          <Typography variant="body2" fontWeight={800}>
                            {v.constraint}
                          </Typography>
                          <Typography variant="body2" color="text.secondary">
                            {v.message}
                          </Typography>
                        </Box>
                      ))}
                    </Stack>
                  </Box>
                ))}
              </Stack>
            ) : (
              <EmptyState
                title="No conflicts returned"
                description="Generate a timetable first; then analyze again."
              />
            )}
          </CardContent>
        </Card>
      </RequireSchool>
    </Box>
  );
}

