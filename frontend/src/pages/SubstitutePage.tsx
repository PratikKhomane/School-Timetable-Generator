import { useEffect, useMemo, useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import {
  Box,
  Card,
  CardContent,
  Divider,
  Grid,
  MenuItem,
  Stack,
  TextField,
  Typography,
} from '@mui/material';

import PageHeader from '../components/PageHeader';
import SchoolPicker from '../components/SchoolPicker';
import RequireSchool from '../components/RequireSchool';
import { getSubstituteSuggestions, listDays, listPeriods, listSubjects } from '../api/endpoints';
import { useActiveSchoolId } from '../app/schoolStore';
import { EmptyState, ErrorState, LoadingState } from '../components/States';

export default function SubstitutePage() {
  const { schoolId } = useActiveSchoolId();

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
  const subjectsQuery = useQuery({
    queryKey: ['subjects', schoolId],
    queryFn: () => listSubjects(schoolId!),
    enabled: !!schoolId,
  });

  const [day, setDay] = useState<number | ''>('');
  const [period, setPeriod] = useState<number | ''>('');
  const [subjectId, setSubjectId] = useState<number | ''>('');

  useEffect(() => {
    const d = (daysQuery.data ?? []).slice().sort((a, b) => a.orderIndex - b.orderIndex)[0];
    if (day === '' && d?.orderIndex) setDay(d.orderIndex);
  }, [day, daysQuery.data]);

  useEffect(() => {
    const p = (periodsQuery.data ?? []).slice().sort((a, b) => a.orderIndex - b.orderIndex)[0];
    if (period === '' && p?.orderIndex) setPeriod(p.orderIndex);
  }, [period, periodsQuery.data]);

  useEffect(() => {
    if (subjectId === '' && subjectsQuery.data?.length) setSubjectId(subjectsQuery.data[0]!.id!);
  }, [subjectId, subjectsQuery.data]);

  const ready = useMemo(
    () => schoolId && day !== '' && period !== '' && subjectId !== '',
    [schoolId, day, period, subjectId],
  );

  const query = useQuery({
    queryKey: ['substitutes', schoolId, day, period, subjectId],
    queryFn: () =>
      getSubstituteSuggestions({
        schoolId: schoolId!,
        day: Number(day),
        period: Number(period),
        subjectId: Number(subjectId),
      }),
    enabled: !!ready,
  });

  return (
    <Box>
      <PageHeader
        title="Substitute Suggestions"
        subtitle="Find best-fit substitute teachers for a given day/period/subject."
        right={<SchoolPicker />}
      />

      <RequireSchool>
        <Card sx={{ mb: 2 }}>
          <CardContent>
            <Typography variant="h6" fontWeight={800}>
              Query parameters
            </Typography>
            <Typography variant="body2" color="text.secondary" sx={{ mt: 0.5 }}>
              Pick a day, period, and subject to find available substitutes.
            </Typography>
            <Divider sx={{ my: 2 }} />
            <Grid container spacing={1.5}>
              <Grid item xs={12} md={4}>
                <TextField
                  select
                  label="Day"
                  value={day}
                  onChange={(e) => setDay(e.target.value ? Number(e.target.value) : '')}
                  fullWidth
                >
                  {(daysQuery.data ?? [])
                    .slice()
                    .sort((a, b) => a.orderIndex - b.orderIndex)
                    .map((d) => (
                      <MenuItem key={d.id} value={d.orderIndex}>
                        {d.name}
                      </MenuItem>
                    ))}
                </TextField>
              </Grid>
              <Grid item xs={12} md={4}>
                <TextField
                  select
                  label="Period"
                  value={period}
                  onChange={(e) =>
                    setPeriod(e.target.value ? Number(e.target.value) : '')
                  }
                  fullWidth
                >
                  {(periodsQuery.data ?? [])
                    .slice()
                    .sort((a, b) => a.orderIndex - b.orderIndex)
                    .map((p) => (
                      <MenuItem key={p.id} value={p.orderIndex}>
                        {p.name} {p.startTime}-{p.endTime}
                      </MenuItem>
                    ))}
                </TextField>
              </Grid>
              <Grid item xs={12} md={4}>
                <TextField
                  select
                  label="Subject"
                  value={subjectId}
                  onChange={(e) =>
                    setSubjectId(e.target.value ? Number(e.target.value) : '')
                  }
                  fullWidth
                >
                  {(subjectsQuery.data ?? []).map((s) => (
                    <MenuItem key={s.id} value={s.id}>
                      {s.name}
                    </MenuItem>
                  ))}
                </TextField>
              </Grid>
            </Grid>
          </CardContent>
        </Card>

        <Card>
          <CardContent>
            <Typography variant="h6" fontWeight={800} sx={{ mb: 1.5 }}>
              Suggestions
            </Typography>
            {daysQuery.isLoading || periodsQuery.isLoading || subjectsQuery.isLoading || query.isLoading ? (
              <LoadingState />
            ) : daysQuery.isError || periodsQuery.isError || subjectsQuery.isError || query.isError ? (
              <ErrorState />
            ) : query.data?.length ? (
              <Stack spacing={1}>
                {query.data
                  .slice()
                  .sort((a, b) => b.score - a.score)
                  .map((s) => (
                    <Box
                      key={s.teacherId}
                      sx={{
                        p: 1.5,
                        border: (t) => `1px solid ${t.palette.divider}`,
                        borderRadius: 3,
                        bgcolor: 'background.default',
                        display: 'flex',
                        justifyContent: 'space-between',
                        gap: 2,
                        alignItems: 'center',
                      }}
                    >
                      <Box>
                        <Typography fontWeight={900}>{s.teacherName}</Typography>
                      </Box>
                      <Typography fontWeight={900}>Score: {s.score}</Typography>
                    </Box>
                  ))}
              </Stack>
            ) : (
              <EmptyState
                title="No suggestions"
                description="Try a different day/period/subject or generate a timetable first."
              />
            )}
          </CardContent>
        </Card>
      </RequireSchool>
    </Box>
  );
}

