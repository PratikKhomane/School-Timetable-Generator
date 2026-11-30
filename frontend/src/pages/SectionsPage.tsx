import { useEffect, useState } from 'react';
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
import { createSection, deleteSection, listClasses, listSections, updateSection } from '../api/endpoints';
import { useActiveSchoolId } from '../app/schoolStore';
import { ErrorState, LoadingState } from '../components/States';

export default function SectionsPage() {
  const qc = useQueryClient();
  const { schoolId } = useActiveSchoolId();
  const [classId, setClassId] = useState<number | ''>('');
  const [name, setName] = useState('');
  const [editingId, setEditingId] = useState<number | null>(null);

  const classesQuery = useQuery({
    queryKey: ['classes', schoolId],
    queryFn: () => listClasses(schoolId!),
    enabled: !!schoolId,
  });

  useEffect(() => {
    if (classId === '' && classesQuery.data?.length) {
      setClassId(classesQuery.data[0]!.id!);
    }
  }, [classId, classesQuery.data]);

  const sectionsQuery = useQuery({
    queryKey: ['sections', classId],
    queryFn: () => listSections(Number(classId)),
    enabled: classId !== '',
  });

  const mutation = useMutation({
    mutationFn: (payload: { classId: number; name: string; id?: number }) =>
      payload.id ? updateSection(payload.id, payload) : createSection(payload),
    onSuccess: async () => {
      enqueueSnackbar('Section added', { variant: 'success' });
      setName('');
      setEditingId(null);
      await qc.invalidateQueries({ queryKey: ['sections', classId] });
    },
    onError: () => enqueueSnackbar('Failed to add section', { variant: 'error' }),
  });

  return (
    <Box>
      <PageHeader
        title="Sections"
        subtitle="Create sections within a class (e.g., Grade 10 → A, B)."
        right={<SchoolPicker />}
      />

      <RequireSchool>
        <Card sx={{ mb: 2 }}>
          <CardContent>
            <Typography variant="h6" fontWeight={800}>
              Add section
            </Typography>
            <Divider sx={{ my: 2 }} />
            <Grid container spacing={1.5}>
              <Grid item xs={12} md={6}>
                <TextField
                  select
                  label="Class"
                  value={classId}
                  onChange={(e) =>
                    setClassId(e.target.value ? Number(e.target.value) : '')
                  }
                  fullWidth
                >
                  {(classesQuery.data ?? []).map((c) => (
                    <MenuItem key={c.id} value={c.id}>
                      {c.name}
                    </MenuItem>
                  ))}
                </TextField>
              </Grid>
              <Grid item xs={12} md={6}>
                <TextField
                  label="Section name"
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                  fullWidth
                />
              </Grid>
            </Grid>
            <Stack direction="row" justifyContent="flex-end" sx={{ mt: 2 }}>
              <Button
                variant="contained"
                startIcon={<AddIcon />}
                disabled={!name || classId === '' || mutation.isPending}
                onClick={() =>
                  mutation.mutate({
                    id: editingId ?? undefined,
                    classId: Number(classId),
                    name,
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
              Sections
            </Typography>
            {classesQuery.isLoading || sectionsQuery.isLoading ? (
              <LoadingState />
            ) : classesQuery.isError || sectionsQuery.isError ? (
              <ErrorState />
            ) : (
              <Stack spacing={1}>
                {(sectionsQuery.data ?? []).map((s) => (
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
                    </Box>
                    <Stack direction="row" spacing={1}>
                      <Button
                        size="small"
                        variant="outlined"
                        onClick={() => {
                          setEditingId(s.id!);
                          setName(s.name);
                        }}
                      >
                        Edit
                      </Button>
                      <Button
                        size="small"
                        color="error"
                        variant="outlined"
                        onClick={async () => {
                          await deleteSection(s.id!);
                          await qc.invalidateQueries({ queryKey: ['sections', classId] });
                        }}
                      >
                        Delete
                      </Button>
                    </Stack>
                  </Box>
                ))}
                {!sectionsQuery.data?.length ? (
                  <Typography variant="body2" color="text.secondary">
                    No sections yet.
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

