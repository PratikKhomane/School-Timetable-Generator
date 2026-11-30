import { Box, Card, CardContent, Stack, Typography } from '@mui/material';
import { useQuery } from '@tanstack/react-query';

import PageHeader from '../components/PageHeader';
import SchoolPicker from '../components/SchoolPicker';
import RequireSchool from '../components/RequireSchool';
import { getWorkload } from '../api/endpoints';
import { useActiveSchoolId } from '../app/schoolStore';
import { EmptyState, ErrorState, LoadingState } from '../components/States';

export default function WorkloadPage() {
  const { schoolId } = useActiveSchoolId();
  const query = useQuery({
    queryKey: ['workload', schoolId],
    queryFn: () => getWorkload(schoolId!),
    enabled: !!schoolId,
  });

  return (
    <Box>
      <PageHeader
        title="Workload"
        subtitle="Track weekly vs scheduled periods across teacher/subject/class/section."
        right={<SchoolPicker />}
      />

      <RequireSchool>
        <Card>
          <CardContent>
            <Typography variant="h6" fontWeight={800} sx={{ mb: 1.5 }}>
              Workload rows
            </Typography>
            {query.isLoading ? (
              <LoadingState />
            ) : query.isError ? (
              <ErrorState />
            ) : query.data?.length ? (
              <Stack spacing={1}>
                {query.data.map((w, idx) => (
                  <Box
                    key={idx}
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
                      <Typography fontWeight={900}>
                        {w.teacherName || 'Teacher'} • {w.subjectName || 'Subject'}
                      </Typography>
                      <Typography variant="body2" color="text.secondary">
                        Class {w.className || '—'}
                        {w.sectionName ? ` / Section ${w.sectionName}` : ''}
                      </Typography>
                    </Box>
                    <Box sx={{ textAlign: 'right' }}>
                      <Typography fontWeight={900}>
                        {w.scheduledPeriods}/{w.weeklyPeriods}
                      </Typography>
                      <Typography variant="body2" color="text.secondary">
                        Remaining: {w.remainingPeriods}
                      </Typography>
                    </Box>
                  </Box>
                ))}
              </Stack>
            ) : (
              <EmptyState
                title="No workload data"
                description="Generate a timetable to populate workload analysis."
              />
            )}
          </CardContent>
        </Card>
      </RequireSchool>
    </Box>
  );
}

