import { useState } from 'react';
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
import AddIcon from '@mui/icons-material/Add';
import { enqueueSnackbar } from 'notistack';

import PageHeader from '../components/PageHeader';
import SchoolPicker from '../components/SchoolPicker';
import RequireSchool from '../components/RequireSchool';
import { createRoom, deleteRoom, listRooms, updateRoom } from '../api/endpoints';
import { useActiveSchoolId } from '../app/schoolStore';
import { ErrorState, LoadingState } from '../components/States';

export default function RoomsPage() {
  const qc = useQueryClient();
  const { schoolId } = useActiveSchoolId();

  const [name, setName] = useState('');
  const [capacity, setCapacity] = useState<number>(40);
  const [type, setType] = useState('CLASSROOM');
  const [editingId, setEditingId] = useState<number | null>(null);

  const query = useQuery({
    queryKey: ['rooms', schoolId],
    queryFn: () => listRooms(schoolId!),
    enabled: !!schoolId,
  });

  const mutation = useMutation({
    mutationFn: (payload: { id?: number; schoolId: number; name: string; capacity?: number | null; type?: string | null }) =>
      payload.id ? updateRoom(payload.id, payload) : createRoom(payload),
    onSuccess: async () => {
      enqueueSnackbar('Room added', { variant: 'success' });
      setName('');
      setEditingId(null);
      await qc.invalidateQueries({ queryKey: ['rooms', schoolId] });
    },
    onError: () => enqueueSnackbar('Failed to add room', { variant: 'error' }),
  });

  return (
    <Box>
      <PageHeader
        title="Rooms"
        subtitle="Define classrooms, labs, and special rooms to satisfy capacity/type constraints."
        right={<SchoolPicker />}
      />

      <RequireSchool>
        <Card sx={{ mb: 2 }}>
          <CardContent>
            <Typography variant="h6" fontWeight={800}>
              Add room
            </Typography>
            <Divider sx={{ my: 2 }} />
            <Grid container spacing={1.5}>
              <Grid item xs={12} md={6}>
                <TextField
                  label="Name"
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                  fullWidth
                />
              </Grid>
              <Grid item xs={12} md={3}>
                <TextField
                  label="Capacity"
                  type="number"
                  value={capacity}
                  onChange={(e) => setCapacity(Number(e.target.value))}
                  fullWidth
                />
              </Grid>
              <Grid item xs={12} md={3}>
                <TextField
                  select
                  label="Type"
                  value={type}
                  onChange={(e) => setType(e.target.value)}
                  fullWidth
                >
                  <MenuItem value="CLASSROOM">Classroom</MenuItem>
                  <MenuItem value="LAB">Lab</MenuItem>
                  <MenuItem value="AUDITORIUM">Auditorium</MenuItem>
                  <MenuItem value="OTHER">Other</MenuItem>
                </TextField>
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
                    capacity: capacity ?? null,
                    type: type || null,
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
              Rooms
            </Typography>
            {query.isLoading ? (
              <LoadingState />
            ) : query.isError ? (
              <ErrorState />
            ) : (
              <Stack spacing={1}>
                {(query.data ?? []).map((r) => (
                  <Box
                    key={r.id}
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
                      <Typography fontWeight={800}>{r.name}</Typography>
                      <Typography variant="body2" color="text.secondary">
                        {r.type || '—'} • Capacity: {r.capacity ?? '—'}
                      </Typography>
                    </Box>
                    <Stack direction="row" spacing={1}>
                      <Button
                        size="small"
                        variant="outlined"
                        onClick={() => {
                          setEditingId(r.id!);
                          setName(r.name);
                          setCapacity(r.capacity ?? 0);
                          setType(r.type ?? 'CLASSROOM');
                        }}
                      >
                        Edit
                      </Button>
                      <Button
                        size="small"
                        color="error"
                        variant="outlined"
                        onClick={async () => {
                          await deleteRoom(r.id!);
                          await qc.invalidateQueries({ queryKey: ['rooms', schoolId] });
                        }}
                      >
                        Delete
                      </Button>
                    </Stack>
                  </Box>
                ))}
                {!query.data?.length ? (
                  <Typography variant="body2" color="text.secondary">
                    No rooms yet.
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

