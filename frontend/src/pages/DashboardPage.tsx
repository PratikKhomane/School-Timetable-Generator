import { useMemo } from 'react';
import { useQuery } from '@tanstack/react-query';
import {
  Box,
  Card,
  CardContent,
  Chip,
  Grid,
  LinearProgress,
  Stack,
  Typography,
  alpha,
} from '@mui/material';
import { Link as RouterLink } from 'react-router-dom';
import TableViewIcon from '@mui/icons-material/TableView';
import GridOnIcon from '@mui/icons-material/GridOn';
import TrendingUpIcon from '@mui/icons-material/TrendingUp';

import PageHeader from '../components/PageHeader';
import SchoolPicker from '../components/SchoolPicker';
import { getAnalytics, listTimetables } from '../api/endpoints';
import { useActiveSchoolId } from '../app/schoolStore';
import { EmptyState, ErrorState, LoadingState } from '../components/States';

function MetricCard(props: {
  label: string;
  value: string;
  hint: string;
  progress?: number;
  action?: { to: string; label: string };
  icon: React.ReactNode;
}) {
  const { label, value, hint, progress, action, icon } = props;
  return (
    <Card sx={{ height: '100%' }}>
      <CardContent sx={{ p: 2.5 }}>
        <Stack direction="row" justifyContent="space-between" alignItems="flex-start">
          <Typography variant="overline" color="text.secondary">
            {label}
          </Typography>
          <Box
            sx={{
              width: 36,
              height: 36,
              borderRadius: 2,
              display: 'grid',
              placeItems: 'center',
              bgcolor: (t) => alpha(t.palette.primary.main, 0.1),
              color: 'primary.dark',
            }}
          >
            {icon}
          </Box>
        </Stack>
        <Typography
          variant="h4"
          sx={{
            mt: 1,
            fontFamily: '"Fraunces", Georgia, serif',
            fontWeight: 700,
            letterSpacing: '-0.03em',
          }}
        >
          {value}
        </Typography>
        <Typography variant="body2" color="text.secondary" sx={{ mt: 0.5 }}>
          {hint}
        </Typography>
        {typeof progress === 'number' ? (
          <Box sx={{ mt: 2 }}>
            <LinearProgress
              variant="determinate"
              value={Math.min(100, Math.max(0, progress))}
              sx={{ height: 8 }}
            />
          </Box>
        ) : null}
        {action ? (
          <Chip
            component={RouterLink}
            to={action.to}
            label={action.label}
            clickable
            sx={{ mt: 2 }}
            color="primary"
            variant="outlined"
          />
        ) : null}
      </CardContent>
    </Card>
  );
}

export default function DashboardPage() {
  const { schoolId } = useActiveSchoolId();

  const analyticsQuery = useQuery({
    queryKey: ['analytics', schoolId],
    queryFn: () => getAnalytics(schoolId!),
    enabled: !!schoolId,
  });

  const timetablesQuery = useQuery({
    queryKey: ['timetables', schoolId],
    queryFn: () => listTimetables(schoolId!),
    enabled: !!schoolId,
  });

  const summary = useMemo(() => {
    const totalItems = analyticsQuery.data?.length ?? 0;
    const avgUtil =
      (analyticsQuery.data?.reduce((a, b) => a + (b.utilizationPercentage || 0), 0) ?? 0) /
      (totalItems || 1);
    const generatedCount = timetablesQuery.data?.filter((t) => t.generated).length ?? 0;
    const totalTimetables = timetablesQuery.data?.length ?? 0;
    return {
      totalItems,
      avgUtil,
      generatedCount,
      totalTimetables,
    };
  }, [analyticsQuery.data, timetablesQuery.data]);

  return (
    <Box className="page-enter">
      <PageHeader
        title="Dashboard"
        subtitle="Pick a school and track setup + generation health at a glance."
        right={<SchoolPicker />}
      />

      {!schoolId ? (
        <EmptyState
          title="Select a school to begin"
          description="Create a school first (Schools → Add), then select it from the picker."
        />
      ) : analyticsQuery.isLoading || timetablesQuery.isLoading ? (
        <LoadingState />
      ) : analyticsQuery.isError || timetablesQuery.isError ? (
        <ErrorState description="Please ensure the backend is running on port 8080 (or set VITE_API_BASE_URL)." />
      ) : (
        <>
          <Grid container spacing={2}>
            <Grid item xs={12} md={4}>
              <MetricCard
                label="Timetables"
                value={`${summary.generatedCount}/${summary.totalTimetables}`}
                hint="Marked as generated"
                progress={
                  summary.totalTimetables
                    ? (summary.generatedCount / summary.totalTimetables) * 100
                    : 0
                }
                action={{ to: '/app/timetables', label: 'Manage timetables' }}
                icon={<TableViewIcon fontSize="small" />}
              />
            </Grid>
            <Grid item xs={12} md={4}>
              <MetricCard
                label="Utilization"
                value={summary.totalItems ? `${summary.avgUtil.toFixed(1)}%` : '—'}
                hint="Avg. scheduled vs weekly hours"
                progress={Math.min(100, Math.max(0, summary.avgUtil))}
                action={{ to: '/app/grid', label: 'Open grid viewer' }}
                icon={<TrendingUpIcon fontSize="small" />}
              />
            </Grid>
            <Grid item xs={12} md={4}>
              <Card sx={{ height: '100%' }}>
                <CardContent sx={{ p: 2.5 }}>
                  <Stack direction="row" justifyContent="space-between" alignItems="flex-start">
                    <Typography variant="overline" color="text.secondary">
                      Setup checklist
                    </Typography>
                    <Box
                      sx={{
                        width: 36,
                        height: 36,
                        borderRadius: 2,
                        display: 'grid',
                        placeItems: 'center',
                        bgcolor: (t) => alpha(t.palette.secondary.main, 0.1),
                        color: 'secondary.main',
                      }}
                    >
                      <GridOnIcon fontSize="small" />
                    </Box>
                  </Stack>
                  <Stack spacing={1} sx={{ mt: 2 }}>
                    {[
                      { to: '/app/teachers', label: 'Teachers' },
                      { to: '/app/subjects', label: 'Subjects' },
                      { to: '/app/assignments', label: 'Assignments' },
                    ].map((item) => (
                      <Chip
                        key={item.to}
                        component={RouterLink}
                        to={item.to}
                        label={item.label}
                        clickable
                        variant="outlined"
                        sx={{ justifyContent: 'flex-start' }}
                      />
                    ))}
                  </Stack>
                </CardContent>
              </Card>
            </Grid>
          </Grid>

          <Card sx={{ mt: 2 }}>
            <CardContent sx={{ p: 2.5 }}>
              <Typography variant="h6" fontWeight={800}>
                Analytics rows
              </Typography>
              <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
                Each row represents a teacher/subject/class/section target with remaining hours.
              </Typography>

              {analyticsQuery.data?.length ? (
                <Box
                  sx={{
                    display: 'grid',
                    gap: 1.25,
                    gridTemplateColumns: { xs: '1fr', md: 'repeat(2, 1fr)' },
                  }}
                >
                  {analyticsQuery.data.slice(0, 12).map((a, idx) => (
                    <Box
                      key={idx}
                      sx={{
                        p: 1.75,
                        border: (t) => `1px solid ${t.palette.divider}`,
                        borderRadius: 2.5,
                        bgcolor: (t) => alpha(t.palette.background.paper, 0.85),
                        transition: 'transform 160ms ease, box-shadow 160ms ease',
                        '&:hover': {
                          transform: 'translateY(-2px)',
                          boxShadow: '0 10px 24px rgba(20,33,43,0.06)',
                        },
                      }}
                    >
                      <Typography fontWeight={800}>
                        {a.teacherName || 'Teacher'} • {a.subjectName || 'Subject'}
                      </Typography>
                      <Typography variant="body2" color="text.secondary">
                        Class {a.className || '—'}
                        {a.sectionName ? ` / ${a.sectionName}` : ''}
                      </Typography>
                      <Typography variant="body2" color="text.secondary" sx={{ mt: 0.35 }}>
                        Weekly: {a.weeklyPeriods} • Scheduled: {a.scheduledPeriods} • Remaining:{' '}
                        {a.remainingPeriods}
                      </Typography>
                      <Box sx={{ mt: 1.25 }}>
                        <LinearProgress
                          variant="determinate"
                          value={Math.min(100, Math.max(0, a.utilizationPercentage))}
                          sx={{ height: 7 }}
                        />
                      </Box>
                    </Box>
                  ))}
                </Box>
              ) : (
                <EmptyState
                  title="No analytics yet"
                  description="Generate a timetable and revisit this dashboard."
                />
              )}
            </CardContent>
          </Card>
        </>
      )}
    </Box>
  );
}
