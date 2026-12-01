// import { useEffect, useMemo, useState } from 'react';
// import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
// import {
//   Box,
//   Button,
//   Card,
//   CardContent,
//   Checkbox,
//   Divider,
//   FormControlLabel,
//   Grid,
//   MenuItem,
//   Stack,
//   TextField,
//   Typography,
// } from '@mui/material';
// import AddIcon from '@mui/icons-material/Add';
// import { enqueueSnackbar } from 'notistack';

// import PageHeader from '../components/PageHeader';
// import SchoolPicker from '../components/SchoolPicker';
// import RequireSchool from '../components/RequireSchool';
// import {
//   createAssignment,
//   listAssignments,
//   listClasses,
//   listSections,
//   listSubjects,
//   listTeachers,
// } from '../api/endpoints';
// import type { TeachingAssignmentDTO } from '../api/types';
// import { useActiveSchoolId } from '../app/schoolStore';
// import { ErrorState, LoadingState } from '../components/States';

// function teacherLabel(teacher: { firstName?: string; lastName?: string; id?: number }) {
//   const name = [teacher.firstName, teacher.lastName].filter(Boolean).join(' ').trim();
//   return name || `Teacher #${teacher.id}`;
// }

// export default function AssignmentsPage() {
//   const qc = useQueryClient();
//   const { schoolId } = useActiveSchoolId();

//   const classesQuery = useQuery({
//     queryKey: ['classes', schoolId],
//     queryFn: () => listClasses(schoolId!),
//     enabled: !!schoolId,
//   });
//   const subjectsQuery = useQuery({
//     queryKey: ['subjects', schoolId],
//     queryFn: () => listSubjects(schoolId!),
//     enabled: !!schoolId,
//   });
//   const teachersQuery = useQuery({
//     queryKey: ['teachers', schoolId],
//     queryFn: () => listTeachers(schoolId!),
//     enabled: !!schoolId,
//   });
//   const assignmentsQuery = useQuery({
//     queryKey: ['assignments', schoolId],
//     queryFn: () => listAssignments(schoolId!),
//     enabled: !!schoolId,
//   });

//   const [classId, setClassId] = useState<number | ''>('');
//   const [sectionId, setSectionId] = useState<number | ''>('');
//   const [subjectId, setSubjectId] = useState<number | ''>('');
//   const [teacherId, setTeacherId] = useState<number | ''>('');
//   const [periodsPerWeek, setPeriodsPerWeek] = useState<number>(4);
//   const [labRequired, setLabRequired] = useState(false);
//   const [filterTeacherId, setFilterTeacherId] = useState<number | ''>('');

//   useEffect(() => {
//     if (classId === '' && classesQuery.data?.length) setClassId(classesQuery.data[0]!.id!);
//   }, [classId, classesQuery.data]);

//   const sectionsQuery = useQuery({
//     queryKey: ['sections', classId],
//     queryFn: () => listSections(Number(classId)),
//     enabled: classId !== '',
//   });

//   useEffect(() => {
//     if (sectionId === '' && sectionsQuery.data?.length) setSectionId(sectionsQuery.data[0]!.id!);
//   }, [sectionId, sectionsQuery.data]);

//   useEffect(() => {
//     if (subjectId === '' && subjectsQuery.data?.length) setSubjectId(subjectsQuery.data[0]!.id!);
//   }, [subjectId, subjectsQuery.data]);

//   useEffect(() => {
//     if (teacherId === '' && teachersQuery.data?.length) setTeacherId(teachersQuery.data[0]!.id!);
//   }, [teacherId, teachersQuery.data]);

//   const ready = useMemo(
//     () =>
//       schoolId &&
//       classId !== '' &&
//       sectionId !== '' &&
//       subjectId !== '' &&
//       teacherId !== '',
//     [schoolId, classId, sectionId, subjectId, teacherId],
//   );

//   const filteredAssignments = useMemo(() => {
//     const list = assignmentsQuery.data ?? [];
//     if (filterTeacherId === '') return list;
//     return list.filter((assignment) => assignment.teacherId === filterTeacherId);
//   }, [assignmentsQuery.data, filterTeacherId]);

//   const assignmentsByTeacher = useMemo(() => {
//     const groups = new Map<string, { teacherId: number; items: TeachingAssignmentDTO[] }>();

//     for (const assignment of filteredAssignments) {
//       const key = assignment.teacherName ?? `Teacher #${assignment.teacherId}`;
//       const existing = groups.get(key);
//       if (existing) {
//         existing.items.push(assignment);
//       } else {
//         groups.set(key, {
//           teacherId: assignment.teacherId!,
//           items: [assignment],
//         });
//       }
//     }

//     return Array.from(groups.entries()).sort((a, b) => a[0].localeCompare(b[0]));
//   }, [filteredAssignments]);

//   const teacherTotals = useMemo(() => {
//     const totals = new Map<number, number>();
//     for (const assignment of filteredAssignments) {
//       if (!assignment.teacherId) continue;
//       totals.set(
//         assignment.teacherId,
//         (totals.get(assignment.teacherId) ?? 0) + (assignment.periodsPerWeek ?? 0),
//       );
//     }
//     return totals;
//   }, [filteredAssignments]);

//   const mutation = useMutation({
//     mutationFn: createAssignment,
//     onSuccess: async () => {
//       enqueueSnackbar('Assignment created', { variant: 'success' });
//       await qc.invalidateQueries({ queryKey: ['assignments', schoolId] });
//     },
//     onError: () => enqueueSnackbar('Failed to create assignment', { variant: 'error' }),
//   });

//   return (
//     <Box>
//       <PageHeader
//         title="Teaching Assignments"
//         subtitle="Map classes to subjects and teachers. Filter and review assignments teacher-wise."
//         right={<SchoolPicker />}
//       />

//       <RequireSchool>
//         <Card sx={{ mb: 2 }}>
//           <CardContent>
//             <Typography variant="h6" fontWeight={800}>
//               Create assignment
//             </Typography>
//             <Divider sx={{ my: 2 }} />
//             <Grid container spacing={1.5}>
//               <Grid item xs={12} md={6}>
//                 <TextField
//                   select
//                   label="Class"
//                   value={classId}
//                   onChange={(e) => setClassId(e.target.value ? Number(e.target.value) : '')}
//                   fullWidth
//                 >
//                   {(classesQuery.data ?? []).map((c) => (
//                     <MenuItem key={c.id} value={c.id}>
//                       {c.name}
//                     </MenuItem>
//                   ))}
//                 </TextField>
//               </Grid>
//               <Grid item xs={12} md={6}>
//                 <TextField
//                   select
//                   label="Section"
//                   value={sectionId}
//                   onChange={(e) => setSectionId(e.target.value ? Number(e.target.value) : '')}
//                   fullWidth
//                 >
//                   {(sectionsQuery.data ?? []).map((s) => (
//                     <MenuItem key={s.id} value={s.id}>
//                       {s.name}
//                     </MenuItem>
//                   ))}
//                 </TextField>
//               </Grid>
//               <Grid item xs={12} md={6}>
//                 <TextField
//                   select
//                   label="Subject"
//                   value={subjectId}
//                   onChange={(e) => setSubjectId(e.target.value ? Number(e.target.value) : '')}
//                   fullWidth
//                 >
//                   {(subjectsQuery.data ?? []).map((s) => (
//                     <MenuItem key={s.id} value={s.id}>
//                       {s.name}
//                     </MenuItem>
//                   ))}
//                 </TextField>
//               </Grid>
//               <Grid item xs={12} md={6}>
//                 <TextField
//                   select
//                   label="Teacher"
//                   value={teacherId}
//                   onChange={(e) => setTeacherId(e.target.value ? Number(e.target.value) : '')}
//                   fullWidth
//                 >
//                   {(teachersQuery.data ?? []).map((t) => (
//                     <MenuItem key={t.id} value={t.id}>
//                       {teacherLabel(t)}
//                     </MenuItem>
//                   ))}
//                 </TextField>
//               </Grid>
//               <Grid item xs={12} md={6}>
//                 <TextField
//                   label="Periods per week"
//                   type="number"
//                   value={periodsPerWeek}
//                   onChange={(e) => setPeriodsPerWeek(Number(e.target.value))}
//                   fullWidth
//                 />
//               </Grid>
//               <Grid item xs={12} md={6} sx={{ display: 'flex', alignItems: 'center' }}>
//                 <FormControlLabel
//                   control={
//                     <Checkbox
//                       checked={labRequired}
//                       onChange={(e) => setLabRequired(e.target.checked)}
//                     />
//                   }
//                   label="Lab required"
//                 />
//               </Grid>
//             </Grid>
//             <Stack direction="row" justifyContent="flex-end" sx={{ mt: 2 }}>
//               <Button
//                 variant="contained"
//                 startIcon={<AddIcon />}
//                 disabled={!ready || mutation.isPending}
//                 onClick={() =>
//                   mutation.mutate({
//                     schoolId: schoolId!,
//                     classId: Number(classId),
//                     sectionId: Number(sectionId),
//                     subjectId: Number(subjectId),
//                     teacherId: Number(teacherId),
//                     periodsPerWeek,
//                     labRequired,
//                   })
//                 }
//                 sx={{ borderRadius: 3, px: 3 }}
//               >
//                 Create
//               </Button>
//             </Stack>
//           </CardContent>
//         </Card>

//         <Card>
//           <CardContent>
//             <Stack
//               direction={{ xs: 'column', sm: 'row' }}
//               justifyContent="space-between"
//               alignItems={{ xs: 'stretch', sm: 'center' }}
//               spacing={1.5}
//               sx={{ mb: 2 }}
//             >
//               <Typography variant="h6" fontWeight={800}>
//                 Assignments by teacher
//               </Typography>
//               <TextField
//                 select
//                 label="Filter by teacher"
//                 value={filterTeacherId}
//                 onChange={(e) =>
//                   setFilterTeacherId(e.target.value ? Number(e.target.value) : '')
//                 }
//                 sx={{ minWidth: 240 }}
//                 size="small"
//               >
//                 <MenuItem value="">All teachers</MenuItem>
//                 {(teachersQuery.data ?? []).map((t) => (
//                   <MenuItem key={t.id} value={t.id}>
//                     {teacherLabel(t)}
//                   </MenuItem>
//                 ))}
//               </TextField>
//             </Stack>

//             {classesQuery.isLoading ||
//             subjectsQuery.isLoading ||
//             teachersQuery.isLoading ||
//             assignmentsQuery.isLoading ? (
//               <LoadingState />
//             ) : classesQuery.isError ||
//               subjectsQuery.isError ||
//               teachersQuery.isError ||
//               assignmentsQuery.isError ? (
//               <ErrorState />
//             ) : (
//               <Stack spacing={2}>
//                 {assignmentsByTeacher.map(([teacherName, group]) => (
//                   <Box
//                     key={group.teacherId}
//                     sx={{
//                       p: 1.5,
//                       border: (x) => `1px solid ${x.palette.divider}`,
//                       borderRadius: 3,
//                       bgcolor: 'background.default',
//                     }}
//                   >
//                     <Stack
//                       direction="row"
//                       justifyContent="space-between"
//                       alignItems="center"
//                       sx={{ mb: 1 }}
//                     >
//                       <Typography fontWeight={800}>{teacherName}</Typography>
//                       <Typography variant="body2" color="text.secondary">
//                         Total: {teacherTotals.get(group.teacherId) ?? 0} periods/week
//                       </Typography>
//                     </Stack>
//                     <Stack spacing={1}>
//                       {group.items.map((a) => (
//                         <Box
//                           key={a.id}
//                           sx={{
//                             p: 1.25,
//                             borderRadius: 2,
//                             bgcolor: 'background.paper',
//                             border: (x) => `1px solid ${x.palette.divider}`,
//                           }}
//                         >
//                           <Typography fontWeight={700}>
//                             {a.className ?? `Class #${a.classId}`}
//                             {a.sectionName ? ` • ${a.sectionName}` : ''} →{' '}
//                             {a.subjectName ?? `Subject #${a.subjectId}`}
//                           </Typography>
//                           <Typography variant="body2" color="text.secondary">
//                             Periods/week: {a.periodsPerWeek} • Lab required:{' '}
//                             {a.labRequired ? 'Yes' : 'No'}
//                           </Typography>
//                         </Box>
//                       ))}
//                     </Stack>
//                   </Box>
//                 ))}
//                 {!assignmentsByTeacher.length ? (
//                   <Typography variant="body2" color="text.secondary">
//                     No assignments found for this filter.
//                   </Typography>
//                 ) : null}
//               </Stack>
//             )}
//           </CardContent>
//         </Card>
//       </RequireSchool>
//     </Box>
//   );
// }


import { useEffect, useMemo, useState } from 'react';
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
  IconButton,
  MenuItem,
  Stack,
  TextField,
  Tooltip,
  Typography,
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import EditIcon from '@mui/icons-material/Edit';
import DeleteIcon from '@mui/icons-material/Delete';
import SaveIcon from '@mui/icons-material/Save';
import CloseIcon from '@mui/icons-material/Close';
import { enqueueSnackbar } from 'notistack';

import PageHeader from '../components/PageHeader';
import SchoolPicker from '../components/SchoolPicker';
import RequireSchool from '../components/RequireSchool';
import {
  createAssignment,
  deleteAssignment,
  listAssignments,
  listClasses,
  listSections,
  listSubjects,
  listTeachers,
  updateAssignment,
} from '../api/endpoints';
import type { TeachingAssignmentDTO } from '../api/types';
import { useActiveSchoolId } from '../app/schoolStore';
import { ErrorState, LoadingState } from '../components/States';

function teacherLabel(teacher: { firstName?: string; lastName?: string; id?: number }) {
  const name = [teacher.firstName, teacher.lastName].filter(Boolean).join(' ').trim();
  return name || `Teacher #${teacher.id}`;
}

export default function AssignmentsPage() {
  const qc = useQueryClient();
  const { schoolId } = useActiveSchoolId();

  const classesQuery = useQuery({
    queryKey: ['classes', schoolId],
    queryFn: () => listClasses(schoolId!),
    enabled: !!schoolId,
  });
  const subjectsQuery = useQuery({
    queryKey: ['subjects', schoolId],
    queryFn: () => listSubjects(schoolId!),
    enabled: !!schoolId,
  });
  const teachersQuery = useQuery({
    queryKey: ['teachers', schoolId],
    queryFn: () => listTeachers(schoolId!),
    enabled: !!schoolId,
  });
  const assignmentsQuery = useQuery({
    queryKey: ['assignments', schoolId],
    queryFn: () => listAssignments(schoolId!),
    enabled: !!schoolId,
  });

  const [editingId, setEditingId] = useState<number | null>(null);
  const [classId, setClassId] = useState<number | ''>('');
  const [sectionId, setSectionId] = useState<number | ''>('');
  const [subjectId, setSubjectId] = useState<number | ''>('');
  const [teacherId, setTeacherId] = useState<number | ''>('');
  const [periodsPerWeek, setPeriodsPerWeek] = useState<number>(4);
  const [labRequired, setLabRequired] = useState(false);
  const [filterTeacherId, setFilterTeacherId] = useState<number | ''>('');

  useEffect(() => {
    if (classId === '' && classesQuery.data?.length) setClassId(classesQuery.data[0]!.id!);
  }, [classId, classesQuery.data]);

  const sectionsQuery = useQuery({
    queryKey: ['sections', classId],
    queryFn: () => listSections(Number(classId)),
    enabled: classId !== '',
  });

  useEffect(() => {
    if (sectionId === '' && sectionsQuery.data?.length) {
      setSectionId(sectionsQuery.data[0]!.id!);
    }
  }, [sectionId, sectionsQuery.data]);

  useEffect(() => {
    if (subjectId === '' && subjectsQuery.data?.length) setSubjectId(subjectsQuery.data[0]!.id!);
  }, [subjectId, subjectsQuery.data]);

  useEffect(() => {
    if (teacherId === '' && teachersQuery.data?.length) setTeacherId(teachersQuery.data[0]!.id!);
  }, [teacherId, teachersQuery.data]);

  const ready = useMemo(
    () =>
      schoolId &&
      classId !== '' &&
      sectionId !== '' &&
      subjectId !== '' &&
      teacherId !== '',
    [schoolId, classId, sectionId, subjectId, teacherId],
  );

  const filteredAssignments = useMemo(() => {
    const list = assignmentsQuery.data ?? [];
    if (filterTeacherId === '') return list;
    return list.filter((assignment) => assignment.teacherId === filterTeacherId);
  }, [assignmentsQuery.data, filterTeacherId]);

  const assignmentsByTeacher = useMemo(() => {
    const groups = new Map<string, { teacherId: number; items: TeachingAssignmentDTO[] }>();

    for (const assignment of filteredAssignments) {
      const key = assignment.teacherName ?? `Teacher #${assignment.teacherId}`;
      const existing = groups.get(key);
      if (existing) {
        existing.items.push(assignment);
      } else {
        groups.set(key, {
          teacherId: assignment.teacherId!,
          items: [assignment],
        });
      }
    }

    return Array.from(groups.entries()).sort((a, b) => a[0].localeCompare(b[0]));
  }, [filteredAssignments]);

  const teacherTotals = useMemo(() => {
    const totals = new Map<number, number>();
    for (const assignment of filteredAssignments) {
      if (!assignment.teacherId) continue;
      totals.set(
        assignment.teacherId,
        (totals.get(assignment.teacherId) ?? 0) + (assignment.periodsPerWeek ?? 0),
      );
    }
    return totals;
  }, [filteredAssignments]);

  const resetForm = () => {
    setEditingId(null);
    setPeriodsPerWeek(4);
    setLabRequired(false);
  };

  const createMutation = useMutation({
    mutationFn: createAssignment,
    onSuccess: async () => {
      enqueueSnackbar('Assignment created', { variant: 'success' });
      await qc.invalidateQueries({ queryKey: ['assignments', schoolId] });
    },
    onError: () => enqueueSnackbar('Failed to create assignment', { variant: 'error' }),
  });

  const updateMutation = useMutation({
    mutationFn: ({ id, payload }: { id: number; payload: TeachingAssignmentDTO }) =>
      updateAssignment(id, payload),
    onSuccess: async () => {
      enqueueSnackbar('Assignment updated', { variant: 'success' });
      resetForm();
      await qc.invalidateQueries({ queryKey: ['assignments', schoolId] });
    },
    onError: () => enqueueSnackbar('Failed to update assignment', { variant: 'error' }),
  });

  const deleteMutation = useMutation({
    mutationFn: deleteAssignment,
    onSuccess: async (_data, deletedId) => {
      enqueueSnackbar('Assignment deleted', { variant: 'success' });
      if (editingId === deletedId) resetForm();
      await qc.invalidateQueries({ queryKey: ['assignments', schoolId] });
    },
    onError: () => enqueueSnackbar('Failed to delete assignment', { variant: 'error' }),
  });

  const handleEdit = (a: TeachingAssignmentDTO) => {
    if (!a.id) return;
    setEditingId(a.id);
    setClassId(a.classId);
    setSectionId(a.sectionId);
    setSubjectId(a.subjectId);
    setTeacherId(a.teacherId);
    setPeriodsPerWeek(a.periodsPerWeek);
    setLabRequired(Boolean(a.labRequired));
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handleDelete = (a: TeachingAssignmentDTO) => {
    if (!a.id) return;
    const label = `${a.className ?? `Class #${a.classId}`}${
      a.sectionName ? ` • ${a.sectionName}` : ''
    } → ${a.subjectName ?? `Subject #${a.subjectId}`}`;
    if (window.confirm(`Delete assignment "${label}"?`)) {
      deleteMutation.mutate(a.id);
    }
  };

  const handleSubmit = () => {
    const payload: TeachingAssignmentDTO = {
      schoolId: schoolId!,
      classId: Number(classId),
      sectionId: Number(sectionId),
      subjectId: Number(subjectId),
      teacherId: Number(teacherId),
      periodsPerWeek,
      labRequired,
    };

    if (editingId !== null) {
      updateMutation.mutate({ id: editingId, payload });
    } else {
      createMutation.mutate(payload);
    }
  };

  const isSaving = createMutation.isPending || updateMutation.isPending;

  return (
    <Box>
      <PageHeader
        title="Teaching Assignments"
        subtitle="Map classes to subjects and teachers. Filter and review assignments teacher-wise."
        right={<SchoolPicker />}
      />

      <RequireSchool>
        <Card sx={{ mb: 2 }}>
          <CardContent>
            <Stack direction="row" justifyContent="space-between" alignItems="center">
              <Typography variant="h6" fontWeight={800}>
                {editingId !== null ? 'Edit assignment' : 'Create assignment'}
              </Typography>
              {editingId !== null ? (
                <Button
                  size="small"
                  color="inherit"
                  startIcon={<CloseIcon />}
                  onClick={resetForm}
                >
                  Cancel edit
                </Button>
              ) : null}
            </Stack>
            <Divider sx={{ my: 2 }} />
            <Grid container spacing={1.5}>
               <Grid size={{ xs: 12, md: 6 }}> 
                <TextField
                  select
                  label="Class"
                  value={classId}
                  onChange={(e) => {
                    setClassId(e.target.value ? Number(e.target.value) : '');
                    setSectionId('');
                  }}
                  fullWidth
                >
                  {(classesQuery.data ?? []).map((c) => (
                    <MenuItem key={c.id} value={c.id}>
                      {c.name}
                    </MenuItem>
                  ))}
                </TextField>
              </Grid>
              <Grid size={{ xs: 12, md: 6 }}>
                <TextField
                  select
                  label="Section"
                  value={sectionId}
                  onChange={(e) => setSectionId(e.target.value ? Number(e.target.value) : '')}
                  fullWidth
                >
                  {(sectionsQuery.data ?? []).map((s) => (
                    <MenuItem key={s.id} value={s.id}>
                      {s.name}
                    </MenuItem>
                  ))}
                </TextField>
              </Grid>
              <Grid size={{ xs: 12, md: 6 }}>
                <TextField
                  select
                  label="Subject"
                  value={subjectId}
                  onChange={(e) => setSubjectId(e.target.value ? Number(e.target.value) : '')}
                  fullWidth
                >
                  {(subjectsQuery.data ?? []).map((s) => (
                    <MenuItem key={s.id} value={s.id}>
                      {s.name}
                    </MenuItem>
                  ))}
                </TextField>
              </Grid>
              <Grid size={{ xs: 12, md: 6 }}>
                <TextField
                  select
                  label="Teacher"
                  value={teacherId}
                  onChange={(e) => setTeacherId(e.target.value ? Number(e.target.value) : '')}
                  fullWidth
                >
                  {(teachersQuery.data ?? []).map((t) => (
                    <MenuItem key={t.id} value={t.id}>
                      {teacherLabel(t)}
                    </MenuItem>
                  ))}
                </TextField>
              </Grid>
              <Grid size={{ xs: 12, md: 6 }}>
                <TextField
                  label="Periods per week"
                  type="number"
                  value={periodsPerWeek}
                  onChange={(e) => setPeriodsPerWeek(Number(e.target.value))}
                  fullWidth
                />
              </Grid>
              <Grid size={{ xs: 12, md: 6 }} sx={{ display: 'flex', alignItems: 'center' }}>
                <FormControlLabel
                  control={
                    <Checkbox
                      checked={labRequired}
                      onChange={(e) => setLabRequired(e.target.checked)}
                    />
                  }
                  label="Lab required"
                />
              </Grid>
            </Grid>
            <Stack direction="row" justifyContent="flex-end" spacing={1} sx={{ mt: 2 }}>
              {editingId !== null ? (
                <Button variant="outlined" onClick={resetForm} sx={{ borderRadius: 3 }}>
                  Cancel
                </Button>
              ) : null}
              <Button
                variant="contained"
                startIcon={editingId !== null ? <SaveIcon /> : <AddIcon />}
                disabled={!ready || isSaving}
                onClick={handleSubmit}
                sx={{ borderRadius: 3, px: 3 }}
              >
                {editingId !== null ? 'Update' : 'Create'}
              </Button>
            </Stack>
          </CardContent>
        </Card>

        <Card>
          <CardContent>
            <Stack
              direction={{ xs: 'column', sm: 'row' }}
              justifyContent="space-between"
              alignItems={{ xs: 'stretch', sm: 'center' }}
              spacing={1.5}
              sx={{ mb: 2 }}
            >
              <Typography variant="h6" fontWeight={800}>
                Assignments by teacher
              </Typography>
              <TextField
                select
                label="Filter by teacher"
                value={filterTeacherId}
                onChange={(e) =>
                  setFilterTeacherId(e.target.value ? Number(e.target.value) : '')
                }
                sx={{ minWidth: 240 }}
                size="small"
              >
                <MenuItem value="">All teachers</MenuItem>
                {(teachersQuery.data ?? []).map((t) => (
                  <MenuItem key={t.id} value={t.id}>
                    {teacherLabel(t)}
                  </MenuItem>
                ))}
              </TextField>
            </Stack>

            {classesQuery.isLoading ||
            subjectsQuery.isLoading ||
            teachersQuery.isLoading ||
            assignmentsQuery.isLoading ? (
              <LoadingState />
            ) : classesQuery.isError ||
              subjectsQuery.isError ||
              teachersQuery.isError ||
              assignmentsQuery.isError ? (
              <ErrorState />
            ) : (
              <Stack spacing={2}>
                {assignmentsByTeacher.map(([teacherName, group]) => (
                  <Box
                    key={group.teacherId}
                    sx={{
                      p: 1.5,
                      border: (x) => `1px solid ${x.palette.divider}`,
                      borderRadius: 3,
                      bgcolor: 'background.default',
                    }}
                  >
                    <Stack
                      direction="row"
                      justifyContent="space-between"
                      alignItems="center"
                      sx={{ mb: 1 }}
                    >
                      <Typography fontWeight={800}>{teacherName}</Typography>
                      <Typography variant="body2" color="text.secondary">
                        Total: {teacherTotals.get(group.teacherId) ?? 0} periods/week
                      </Typography>
                    </Stack>
                    <Stack spacing={1}>
                      {group.items.map((a) => (
                        <Box
                          key={a.id}
                          sx={{
                            p: 1.25,
                            borderRadius: 2,
                            bgcolor: 'background.paper',
                            border: (x) =>
                              editingId === a.id
                                ? `1px solid ${x.palette.primary.main}`
                                : `1px solid ${x.palette.divider}`,
                          }}
                        >
                          <Stack
                            direction="row"
                            justifyContent="space-between"
                            alignItems="center"
                            spacing={1}
                          >
                            <Box>
                              <Typography fontWeight={700}>
                                {a.className ?? `Class #${a.classId}`}
                                {a.sectionName ? ` • ${a.sectionName}` : ''} →{' '}
                                {a.subjectName ?? `Subject #${a.subjectId}`}
                              </Typography>
                              <Typography variant="body2" color="text.secondary">
                                Periods/week: {a.periodsPerWeek} • Lab required:{' '}
                                {a.labRequired ? 'Yes' : 'No'}
                              </Typography>
                            </Box>
                            <Stack direction="row" spacing={0.5}>
                              <Tooltip title="Edit assignment">
                                <IconButton
                                  size="small"
                                  color="primary"
                                  onClick={() => handleEdit(a)}
                                >
                                  <EditIcon fontSize="small" />
                                </IconButton>
                              </Tooltip>
                              <Tooltip title="Delete assignment">
                                <IconButton
                                  size="small"
                                  color="error"
                                  disabled={deleteMutation.isPending}
                                  onClick={() => handleDelete(a)}
                                >
                                  <DeleteIcon fontSize="small" />
                                </IconButton>
                              </Tooltip>
                            </Stack>
                          </Stack>
                        </Box>
                      ))}
                    </Stack>
                  </Box>
                ))}
                {!assignmentsByTeacher.length ? (
                  <Typography variant="body2" color="text.secondary">
                    No assignments found for this filter.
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