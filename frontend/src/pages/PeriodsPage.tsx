import { useState } from 'react';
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
  Stack,
  TextField,
  Typography,
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import { enqueueSnackbar } from 'notistack';

import PageHeader from '../components/PageHeader';
import SchoolPicker from '../components/SchoolPicker';
import RequireSchool from '../components/RequireSchool';
import { createPeriod, deletePeriod, listPeriods, updatePeriod } from '../api/endpoints';
import { useActiveSchoolId } from '../app/schoolStore';
import { ErrorState, LoadingState } from '../components/States';

export default function PeriodsPage() {
  const qc = useQueryClient();
  const { schoolId } = useActiveSchoolId();
  const [name, setName] = useState('P1');
  const [orderIndex, setOrderIndex] = useState(1);
  const [breakPeriod, setBreakPeriod] = useState(false);
  const [startTime, setStartTime] = useState('08:00');
  const [endTime, setEndTime] = useState('08:45');
  const [editingId, setEditingId] = useState<number | null>(null);

  const query = useQuery({
    queryKey: ['periods', schoolId],
    queryFn: () => listPeriods(schoolId!),
    enabled: !!schoolId,
  });

  const mutation = useMutation({
    mutationFn: (payload: {
      id?: number;
      schoolId: number;
      name: string;
      orderIndex: number;
      breakPeriod: boolean;
      startTime: string;
      endTime: string;
    }) =>
      payload.id
        ? updatePeriod(payload.id, payload)
        : createPeriod(payload),
    onSuccess: async () => {
      enqueueSnackbar(editingId ? 'Period updated' : 'Period added', { variant: 'success' });
      setEditingId(null);
      await qc.invalidateQueries({ queryKey: ['periods', schoolId] });
    },
    onError: () => enqueueSnackbar('Failed to save period', { variant: 'error' }),
  });

  return (
    <Box>
      <PageHeader
        title="Periods"
        subtitle="Define period labels and optional time ranges. Break periods are excluded from teaching."
        right={<SchoolPicker />}
      />

      <RequireSchool>
        <Card sx={{ mb: 2 }}>
          <CardContent>
            <Typography variant="h6" fontWeight={800}>
              {editingId ? 'Edit period' : 'Add period'}
            </Typography>
            <Divider sx={{ my: 2 }} />
            <Grid container spacing={1.5}>
              <Grid item xs={12} md={4}>
                <TextField
                  label="Name"
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                  fullWidth
                />
              </Grid>
              <Grid item xs={12} md={2}>
                <TextField
                  label="Order index"
                  type="number"
                  value={orderIndex}
                  onChange={(e) => setOrderIndex(Number(e.target.value))}
                  fullWidth
                />
              </Grid>
              <Grid item xs={12} md={3}>
                <TextField
                  label="Start time"
                  value={startTime}
                  onChange={(e) => setStartTime(e.target.value)}
                  fullWidth
                  placeholder="08:00"
                />
              </Grid>
              <Grid item xs={12} md={3}>
                <TextField
                  label="End time"
                  value={endTime}
                  onChange={(e) => setEndTime(e.target.value)}
                  fullWidth
                  placeholder="08:45"
                />
              </Grid>
              <Grid item xs={12} md={8} sx={{ display: 'flex', alignItems: 'center' }}>
                <FormControlLabel
                  control={
                    <Checkbox
                      checked={breakPeriod}
                      onChange={(e) => setBreakPeriod(e.target.checked)}
                    />
                  }
                  label="Break period"
                />
              </Grid>
            </Grid>
            <Stack direction="row" justifyContent="flex-end" sx={{ mt: 2 }}>
              <Button
                variant="contained"
                startIcon={<AddIcon />}
                disabled={!name || mutation.isPending}
                onClick={() =>
                  mutation.mutate({
                    id: editingId ?? undefined,
                    schoolId: schoolId!,
                    name,
                    orderIndex,
                    breakPeriod,
                    startTime,
                    endTime,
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
              Periods
            </Typography>
            {query.isLoading ? (
              <LoadingState />
            ) : query.isError ? (
              <ErrorState />
            ) : (
              <Stack spacing={1}>
                {(query.data ?? [])
                  .slice()
                  .sort((a, b) => (a.orderIndex ?? 0) - (b.orderIndex ?? 0))
                  .map((p) => (
                    <Box
                      key={p.id}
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
                          {p.name} {p.breakPeriod ? '(Break)' : ''}
                        </Typography>
                        <Typography variant="body2" color="text.secondary">
                          Order: {p.orderIndex}
                          {p.startTime ? ` • ${p.startTime}–${p.endTime}` : ''}
                        </Typography>
                      </Box>
                      <Stack direction="row" spacing={1}>
                        <Button
                          size="small"
                          variant="outlined"
                          onClick={() => {
                            setEditingId(p.id!);
                            setName(p.name);
                            setOrderIndex(p.orderIndex);
                            setBreakPeriod(p.breakPeriod);
                            setStartTime(p.startTime || '08:00');
                            setEndTime(p.endTime || '08:45');
                          }}
                        >
                          Edit
                        </Button>
                        <Button
                          size="small"
                          color="error"
                          variant="outlined"
                          onClick={async () => {
                            await deletePeriod(p.id!);
                            enqueueSnackbar('Period deleted', { variant: 'success' });
                            await qc.invalidateQueries({ queryKey: ['periods', schoolId] });
                          }}
                        >
                          Delete
                        </Button>
                      </Stack>
                    </Box>
                  ))}
                {!query.data?.length ? (
                  <Typography variant="body2" color="text.secondary">
                    No periods yet.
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
