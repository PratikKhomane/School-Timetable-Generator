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
import { createDay, deleteDay, listDays, updateDay } from '../api/endpoints';
import { useActiveSchoolId } from '../app/schoolStore';
import { ErrorState, LoadingState } from '../components/States';

export default function DaysPage() {
  const qc = useQueryClient();
  const { schoolId } = useActiveSchoolId();
  const [name, setName] = useState('Monday');
  const [orderIndex, setOrderIndex] = useState(1);
  const [workingDay, setWorkingDay] = useState(true);
  const [periodsPerDay, setPeriodsPerDay] = useState<number>(6);
  const [editingId, setEditingId] = useState<number | null>(null);

  const query = useQuery({
    queryKey: ['days', schoolId],
    queryFn: () => listDays(schoolId!),
    enabled: !!schoolId,
  });

  const mutation = useMutation({
    mutationFn: (payload: {
      id?: number;
      schoolId: number;
      name: string;
      orderIndex: number;
      workingDay: boolean;
      periodsPerDay: number;
    }) =>
      payload.id
        ? updateDay(payload.id, payload)
        : createDay(payload),
    onSuccess: async () => {
      enqueueSnackbar(editingId ? 'Day updated' : 'Day added', { variant: 'success' });
      setEditingId(null);
      await qc.invalidateQueries({ queryKey: ['days', schoolId] });
    },
    onError: () => enqueueSnackbar('Failed to save day', { variant: 'error' }),
  });

  const resetForm = () => {
    setName('Monday');
    setOrderIndex(1);
    setWorkingDay(true);
    setPeriodsPerDay(6);
    setEditingId(null);
  };

  return (
    <Box>
      <PageHeader
        title="Days"
        subtitle="Define working days, their order, and how many periods each day has."
        right={<SchoolPicker />}
      />

      <RequireSchool>
        <Card sx={{ mb: 2 }}>
          <CardContent>
            <Typography variant="h6" fontWeight={800}>
              {editingId ? 'Edit day' : 'Add day'}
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
              <Grid item xs={12} md={2}>
                <TextField
                  label="Periods per day"
                  type="number"
                  value={periodsPerDay}
                  onChange={(e) => setPeriodsPerDay(Number(e.target.value))}
                  fullWidth
                  helperText="Teaching periods only — lunch/tea breaks are set on the Periods page and do not reduce this count"
                />
              </Grid>
              <Grid item xs={12} md={4} sx={{ display: 'flex', alignItems: 'center' }}>
                <FormControlLabel
                  control={
                    <Checkbox
                      checked={workingDay}
                      onChange={(e) => setWorkingDay(e.target.checked)}
                    />
                  }
                  label="Working day"
                />
              </Grid>
            </Grid>
            <Stack direction="row" justifyContent="flex-end" spacing={1} sx={{ mt: 2 }}>
              {editingId ? (
                <Button variant="text" onClick={resetForm}>
                  Cancel
                </Button>
              ) : null}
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
                    workingDay,
                    periodsPerDay,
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
              Days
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
                  .map((d) => (
                    <Box
                      key={d.id}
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
                        <Typography fontWeight={800}>{d.name}</Typography>
                        <Typography variant="body2" color="text.secondary">
                          Order: {d.orderIndex} • Periods/day: {d.periodsPerDay ?? '—'} •{' '}
                          {d.workingDay ? 'Working' : 'Holiday'}
                        </Typography>
                      </Box>
                      <Stack direction="row" spacing={1}>
                        <Button
                          size="small"
                          variant="outlined"
                          onClick={() => {
                            setEditingId(d.id!);
                            setName(d.name);
                            setOrderIndex(d.orderIndex);
                            setWorkingDay(d.workingDay);
                            setPeriodsPerDay(d.periodsPerDay ?? 6);
                          }}
                        >
                          Edit
                        </Button>
                        <Button
                          size="small"
                          color="error"
                          variant="outlined"
                          onClick={async () => {
                            await deleteDay(d.id!);
                            enqueueSnackbar('Day deleted', { variant: 'success' });
                            await qc.invalidateQueries({ queryKey: ['days', schoolId] });
                          }}
                        >
                          Delete
                        </Button>
                      </Stack>
                    </Box>
                  ))}
                {!query.data?.length ? (
                  <Typography variant="body2" color="text.secondary">
                    No days yet.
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
