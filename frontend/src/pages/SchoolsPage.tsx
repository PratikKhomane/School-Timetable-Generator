import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  Box,
  Button,
  Card,
  CardContent,
  Stack,
  TextField,
  Typography,
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import { enqueueSnackbar } from 'notistack';

import PageHeader from '../components/PageHeader';
import { createSchool, deleteSchool, listSchools, updateSchool } from '../api/endpoints';
import { ErrorState, LoadingState } from '../components/States';

export default function SchoolsPage() {
  const qc = useQueryClient();
  const [schoolName, setSchoolName] = useState('');
  const [email, setEmail] = useState('');
  const [editingId, setEditingId] = useState<number | null>(null);

  const query = useQuery({ queryKey: ['schools'], queryFn: listSchools });
  const mutation = useMutation({
    mutationFn: (payload: { id?: number; schoolName: string; email: string }) =>
      payload.id ? updateSchool(payload.id, payload) : createSchool(payload),
    onSuccess: async () => {
      enqueueSnackbar(editingId ? 'School updated' : 'School created', { variant: 'success' });
      setSchoolName('');
      setEmail('');
      setEditingId(null);
      await qc.invalidateQueries({ queryKey: ['schools'] });
    },
    onError: () => enqueueSnackbar('Failed to save school', { variant: 'error' }),
  });

  return (
    <Box>
      <PageHeader
        title="Schools"
        subtitle="Create and manage schools. Select the active school from the picker on other pages."
      />

      <Card sx={{ mb: 2 }}>
        <CardContent>
          <Typography variant="h6" fontWeight={800}>
            {editingId ? 'Edit school' : 'Add school'}
          </Typography>
          <Stack direction={{ xs: 'column', md: 'row' }} spacing={1.5} sx={{ mt: 2 }}>
            <TextField
              label="School name"
              value={schoolName}
              onChange={(e) => setSchoolName(e.target.value)}
              fullWidth
            />
            <TextField
              label="Email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              fullWidth
            />
            <Button
              variant="contained"
              startIcon={<AddIcon />}
              disabled={!schoolName || !email || mutation.isPending}
              onClick={() =>
                mutation.mutate({
                  id: editingId ?? undefined,
                  schoolName,
                  email,
                })
              }
              sx={{ borderRadius: 3, px: 2.5, whiteSpace: 'nowrap' }}
            >
              {editingId ? 'Update' : 'Create'}
            </Button>
          </Stack>
        </CardContent>
      </Card>

      <Card>
        <CardContent>
          <Typography variant="h6" fontWeight={800} sx={{ mb: 1.5 }}>
            All schools
          </Typography>
          {query.isLoading ? (
            <LoadingState />
          ) : query.isError ? (
            <ErrorState description="Could not load schools. Ensure the backend is running." />
          ) : (
            <Stack spacing={1}>
              {(query.data ?? []).map((s) => (
                <Box
                  key={s.id}
                  sx={{
                    p: 1.5,
                    border: (t) => `1px solid ${t.palette.divider}`,
                    borderRadius: 3,
                    display: 'flex',
                    justifyContent: 'space-between',
                    gap: 2,
                    alignItems: 'center',
                  }}
                >
                  <Box>
                    <Typography fontWeight={800}>{s.schoolName}</Typography>
                    <Typography variant="body2" color="text.secondary">
                      {s.email}
                    </Typography>
                  </Box>
                  <Stack direction="row" spacing={1} alignItems="center">
                    <Button
                      size="small"
                      variant="outlined"
                      onClick={() => {
                        setEditingId(s.id);
                        setSchoolName(s.schoolName);
                        setEmail(s.email);
                      }}
                    >
                      Edit
                    </Button>
                    <Button
                      size="small"
                      color="error"
                      variant="outlined"
                      onClick={async () => {
                        await deleteSchool(s.id);
                        enqueueSnackbar('School deleted', { variant: 'success' });
                        await qc.invalidateQueries({ queryKey: ['schools'] });
                      }}
                    >
                      Delete
                    </Button>
                  </Stack>
                </Box>
              ))}
              {!query.data?.length ? (
                <Typography variant="body2" color="text.secondary">
                  No schools yet.
                </Typography>
              ) : null}
            </Stack>
          )}
        </CardContent>
      </Card>
    </Box>
  );
}
