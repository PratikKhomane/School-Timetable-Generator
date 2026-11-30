import { Box, Chip, Table, TableBody, TableCell, TableHead, TableRow, Typography } from '@mui/material';
import type { GridMap } from '../api/endpoints';
import type { TimetableGridCell } from '../api/types';

function renderCell(cell: TimetableGridCell | undefined) {
  if (!cell) return <Typography variant="body2" color="text.secondary">—</Typography>;
  return (
    <Box sx={{ display: 'grid', gap: 0.4 }}>
      <Typography fontWeight={800} variant="body2">
        {cell.subjectName ?? '—'}
      </Typography>
      <Typography variant="caption" color="text.secondary">
        {cell.className ?? '—'} • {cell.sectionName ?? '—'}
      </Typography>
      <Typography variant="caption" color="text.secondary">
        {cell.teacherName ?? '—'}{cell.roomName ? ` • ${cell.roomName}` : ''}
      </Typography>
    </Box>
  );
}

export default function GridTable(props: {
  grid: GridMap;
  dayKeys?: number[];
  periodKeys?: number[];
  dayLabel?: (dayIndex: number) => string;
  periodLabel?: (periodIndex: number) => string;
  isBreakPeriod?: (periodIndex: number) => boolean;
}) {
  const { grid, dayLabel, periodLabel, isBreakPeriod } = props;

  const dayKeys =
    props.dayKeys ??
    Object.keys(grid)
      .map(Number)
      .filter((n) => Number.isFinite(n))
      .sort((a, b) => a - b);

  const periodKeys =
    props.periodKeys ??
    Array.from(
      new Set(dayKeys.flatMap((d) => Object.keys(grid[String(d)] ?? {}).map(Number))),
    )
      .filter((n) => Number.isFinite(n))
      .sort((a, b) => a - b);

  return (
    <Box sx={{ overflow: 'auto' }}>
      <Table size="small" sx={{ minWidth: 900 }}>
        <TableHead>
          <TableRow>
            <TableCell sx={{ position: 'sticky', left: 0, bgcolor: 'background.paper', zIndex: 1 }}>
              <Typography fontWeight={800}>Day</Typography>
            </TableCell>
            {periodKeys.map((p) => (
              <TableCell key={p} align="center">
                <Chip
                  label={periodLabel ? periodLabel(p) : `P${p + 1}`}
                  size="small"
                  variant={isBreakPeriod?.(p) ? 'filled' : 'outlined'}
                  color={isBreakPeriod?.(p) ? 'default' : 'primary'}
                />
              </TableCell>
            ))}
          </TableRow>
        </TableHead>
        <TableBody>
          {dayKeys.map((d) => (
            <TableRow key={d} hover>
              <TableCell
                sx={{
                  position: 'sticky',
                  left: 0,
                  bgcolor: 'background.paper',
                  zIndex: 1,
                  width: 160,
                }}
              >
                <Typography fontWeight={800}>{dayLabel ? dayLabel(d) : `Day ${d + 1}`}</Typography>
              </TableCell>
              {periodKeys.map((p) => (
                <TableCell
                  key={p}
                  sx={{
                    verticalAlign: 'top',
                    minWidth: 180,
                    bgcolor: isBreakPeriod?.(p) ? 'action.hover' : undefined,
                  }}
                >
                  {isBreakPeriod?.(p) ? (
                    <Typography variant="body2" color="text.secondary" fontStyle="italic">
                      Break
                    </Typography>
                  ) : (
                    renderCell(grid[String(d)]?.[String(p)])
                  )}
                </TableCell>
              ))}
            </TableRow>
          ))}
          {!dayKeys.length ? (
            <TableRow>
              <TableCell colSpan={Math.max(periodKeys.length, 1) + 1}>
                <Typography variant="body2" color="text.secondary">
                  No entries yet.
                </Typography>
              </TableCell>
            </TableRow>
          ) : null}
        </TableBody>
      </Table>
    </Box>
  );
}
