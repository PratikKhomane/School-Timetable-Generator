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
import { createSubject, deleteSubject, listSubjects, updateSubject } from '../api/endpoints';
import type { SubjectDTO } from '../api/types';
import { useActiveSchoolId } from '../app/schoolStore';
import { ErrorState, LoadingState } from '../components/States';

export default function SubjectsPage() {
  const qc = useQueryClient();
  const { schoolId } = useActiveSchoolId();

  const [name, setName] = useState('');
  const [type, setType] = useState('THEORY');
  const [category, setCategory] = useState('CORE');
  const [periodsPerWeek, setPeriodsPerWeek] = useState<number>(4);
  const [editingId, setEditingId] = useState<number | null>(null);

  const query = useQuery({
    queryKey: ['subjects', schoolId],
    queryFn: () => listSubjects(schoolId!),
    enabled: !!schoolId,
  });

  const mutation = useMutation({
    mutationFn: (payload: SubjectDTO) =>
      payload.id ? updateSubject(payload.id, payload) : createSubject(payload),
    onSuccess: async () => {
      enqueueSnackbar('Subject added', { variant: 'success' });
      setName('');
      setEditingId(null);
      await qc.invalidateQueries({ queryKey: ['subjects', schoolId] });
    },
    onError: () => enqueueSnackbar('Failed to add subject', { variant: 'error' }),
  });

  return (
    <Box>
      <PageHeader
        title="Subjects"
        subtitle="Create subjects with weekly period requirements."
        right={<SchoolPicker />}
      />

      <RequireSchool>
        <Card sx={{ mb: 2 }}>
          <CardContent>
            <Typography variant="h6" fontWeight={800}>
              Add subject
            </Typography>
            <Divider sx={{ my: 2 }} />
            <Box display="grid" gridTemplateColumns={{ xs: '1fr', md: '1fr 1fr' }} gap={1.5}>
              <TextField
                label="Name"
                value={name}
                onChange={(e) => setName(e.target.value)}
                fullWidth
              />
              <TextField
                select
                label="Type"
                value={type}
                onChange={(e) => setType(e.target.value)}
                fullWidth
              >
                <MenuItem value="THEORY">Theory</MenuItem>
                <MenuItem value="LAB">Lab</MenuItem>
                <MenuItem value="SPORTS">Sports</MenuItem>
                <MenuItem value="OTHER">Other</MenuItem>
              </TextField>
              <TextField
                select
                label="Category (grade-band)"
                value={category}
                onChange={(e) => setCategory(e.target.value)}
                fullWidth
                helperText="Used for auto subject selection per class grade"
              >
                <MenuItem value="CORE">Core</MenuItem>
                <MenuItem value="LANGUAGE">Language</MenuItem>
                <MenuItem value="MATH">Math (whole)</MenuItem>
                <MenuItem value="COMBINED_SOCIAL_SCIENCE">Combined Social Science (5-6)</MenuItem>
                <MenuItem value="SCIENCE">Science (7-8)</MenuItem>
                <MenuItem value="SOCIOLOGY">Sociology / Social Studies (7-8)</MenuItem>
                <MenuItem value="SCIENCE_1">Science 1 (9-10)</MenuItem>
                <MenuItem value="SCIENCE_2">Science 2 (9-10)</MenuItem>
                <MenuItem value="HISTORY">History (9-10)</MenuItem>
                <MenuItem value="GEOGRAPHY">Geography (9-10)</MenuItem>
                <MenuItem value="ALGEBRA">Algebra (9-10)</MenuItem>
                <MenuItem value="GEOMETRY">Geometry (9-10)</MenuItem>
                <MenuItem value="EXTRA">Extra</MenuItem>
              </TextField>
              <TextField
                label="Periods per week"
                type="number"
                value={periodsPerWeek}
                onChange={(e) => setPeriodsPerWeek(Number(e.target.value))}
                fullWidth
              />
            </Box>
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
                    type,
                    category,
                    periodsPerWeek: periodsPerWeek ?? null,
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
              Subjects
            </Typography>
            {query.isLoading ? (
              <LoadingState />
            ) : query.isError ? (
              <ErrorState />
            ) : (
              <Stack spacing={1}>
                {(query.data ?? []).map((s) => (
                  <Box
                    key={s.id}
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
                      <Typography fontWeight={800}>{s.name}</Typography>
                      <Typography variant="body2" color="text.secondary">
                        {s.type || '—'} • {s.category || '—'} • Periods/week:{' '}
                        {s.periodsPerWeek ?? '—'}
                      </Typography>
                    </Box>
                    <Stack direction="row" spacing={1}>
                      <Button
                        size="small"
                        variant="outlined"
                        onClick={() => {
                          setEditingId(s.id!);
                          setName(s.name);
                          setType(s.type ?? 'THEORY');
                          setCategory(s.category ?? 'CORE');
                          setPeriodsPerWeek(s.periodsPerWeek ?? 0);
                        }}
                      >
                        Edit
                      </Button>
                      <Button
                        size="small"
                        color="error"
                        variant="outlined"
                        onClick={async () => {
                          await deleteSubject(s.id!);
                          await qc.invalidateQueries({ queryKey: ['subjects', schoolId] });
                        }}
                      >
                        Delete
                      </Button>
                    </Stack>
                  </Box>
                ))}
                {!query.data?.length ? (
                  <Typography variant="body2" color="text.secondary">
                    No subjects yet.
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

