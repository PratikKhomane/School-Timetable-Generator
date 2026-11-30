import { FormControl, InputLabel, MenuItem, Select } from '@mui/material';
import { useQuery } from '@tanstack/react-query';
import { listSchools } from '../api/endpoints';
import { useActiveSchoolId } from '../app/schoolStore';

export default function SchoolPicker() {
  const { schoolId, setSchoolId } = useActiveSchoolId();
  const { data } = useQuery({ queryKey: ['schools'], queryFn: listSchools });

  return (
    <FormControl
      size="small"
      sx={{
        minWidth: 240,
        '& .MuiOutlinedInput-root': {
          bgcolor: 'background.paper',
        },
      }}
    >
      <InputLabel id="school-picker-label">Active school</InputLabel>
      <Select
        labelId="school-picker-label"
        label="Active school"
        value={schoolId ?? ''}
        onChange={(e) => setSchoolId(e.target.value ? Number(e.target.value) : null)}
      >
        <MenuItem value="">
          <em>None</em>
        </MenuItem>
        {(data ?? []).map((s) => (
          <MenuItem key={s.id} value={s.id}>
            {s.schoolName}
          </MenuItem>
        ))}
      </Select>
    </FormControl>
  );
}
