import { useMemo } from 'react';
import { Box, Table, TableBody, TableCell, TableHead, TableRow, Typography } from '@mui/material';
import type { SchoolDayGridMap } from '../api/endpoints';
import type { TimetableGridCell } from '../api/types';

function classCode(cell: TimetableGridCell): string {
  const cls = (cell.className ?? '').replace(/\s+/g, '');
  const sec = (cell.sectionName ?? '').replace(/\s+/g, '');
  if (!sec) return cls || '—';
  if (cls.toUpperCase().endsWith(sec.toUpperCase())) return cls;
  return `${cls}${sec}`;
}

function gradeKey(name: string | null | undefined): number {
  const match = (name ?? '').match(/(\d+)/);
  return match ? Number(match[1]) : Number.MAX_SAFE_INTEGER;
}

export default function SchoolDayGridTable(props: {
  grid: SchoolDayGridMap;
  dayKeys?: number[];
  periodKeys?: number[];
  dayLabel?: (dayIndex: number) => string;
  periodLabel?: (periodIndex: number) => string;
  isBreakPeriod?: (periodIndex: number) => boolean;
}) {
  const { grid, dayLabel, isBreakPeriod } = props;

  const dayKeys =
    props.dayKeys ??
    Object.keys(grid)
      .map(Number)
      .filter((n) => Number.isFinite(n))
      .sort((a, b) => a - b);

  const allPeriodKeys =
    props.periodKeys ??
    Array.from(
      new Set(dayKeys.flatMap((d) => Object.keys(grid[String(d)] ?? {}).map(Number))),
    )
      .filter((n) => Number.isFinite(n))
      .sort((a, b) => a - b);

  // Match master timetable: teaching periods only (skip breaks), numbered 1..N under each day.
  const periodKeys = useMemo(() => {
    const teaching = allPeriodKeys.filter((p) => !isBreakPeriod?.(p));
    return teaching.length ? teaching : allPeriodKeys;
  }, [allPeriodKeys, isBreakPeriod]);

  const teachers = useMemo(() => {
    const map = new Map<number, string>();
    for (const d of dayKeys) {
      const dayMap = grid[String(d)] ?? {};
      for (const p of Object.keys(dayMap)) {
        for (const cell of dayMap[p] ?? []) {
          if (cell.teacherId != null) {
            map.set(cell.teacherId, cell.teacherName?.trim() || `Teacher ${cell.teacherId}`);
          }
        }
      }
    }
    return Array.from(map.entries())
      .map(([id, name]) => ({ id, name }))
      .sort((a, b) => a.name.localeCompare(b.name, undefined, { sensitivity: 'base' }));
  }, [grid, dayKeys]);

  const lookup = useMemo(() => {
    const map = new Map<string, TimetableGridCell>();
    for (const d of dayKeys) {
      const dayMap = grid[String(d)] ?? {};
      for (const p of Object.keys(dayMap)) {
        const cells = [...(dayMap[p] ?? [])].sort((a, b) => {
          const g = gradeKey(a.className) - gradeKey(b.className);
          if (g !== 0) return g;
          return (a.sectionName ?? '').localeCompare(b.sectionName ?? '', undefined, {
            sensitivity: 'base',
          });
        });
        for (const cell of cells) {
          if (cell.teacherId == null) continue;
          const key = `${cell.teacherId}:${d}:${p}`;
          if (!map.has(key)) map.set(key, cell);
        }
      }
    }
    return map;
  }, [grid, dayKeys]);

  const stickySr = {
    position: 'sticky' as const,
    left: 0,
    bgcolor: 'background.paper',
    zIndex: 2,
    width: 48,
    minWidth: 48,
  };

  const stickyName = {
    position: 'sticky' as const,
    left: 48,
    bgcolor: 'background.paper',
    zIndex: 2,
    minWidth: 160,
  };

  return (
    <Box sx={{ overflow: 'auto' }}>
      <Typography variant="subtitle1" fontWeight={800} sx={{ mb: 1 }}>
        General Timetable (Teacher-wise)
      </Typography>
      <Table size="small" sx={{ minWidth: 1400, borderCollapse: 'collapse' }}>
        <TableHead>
          <TableRow>
            <TableCell
              rowSpan={2}
              sx={{ ...stickySr, border: (t) => `1px solid ${t.palette.divider}`, fontWeight: 800 }}
            >
              Sr
            </TableCell>
            <TableCell
              rowSpan={2}
              sx={{ ...stickyName, border: (t) => `1px solid ${t.palette.divider}`, fontWeight: 800 }}
            >
              Teacher Name
            </TableCell>
            {dayKeys.map((d) => (
              <TableCell
                key={`day-${d}`}
                align="center"
                colSpan={Math.max(periodKeys.length, 1)}
                sx={{ border: (t) => `1px solid ${t.palette.divider}`, fontWeight: 800 }}
              >
                {dayLabel ? dayLabel(d) : `Day ${d + 1}`}
              </TableCell>
            ))}
          </TableRow>
          <TableRow>
            {dayKeys.map((d) =>
              periodKeys.map((p, idx) => (
                <TableCell
                  key={`p-${d}-${p}`}
                  align="center"
                  sx={{
                    border: (t) => `1px solid ${t.palette.divider}`,
                    fontWeight: 700,
                    minWidth: 72,
                    px: 0.5,
                  }}
                >
                  {idx + 1}
                </TableCell>
              )),
            )}
          </TableRow>
        </TableHead>
        <TableBody>
          {teachers.map((teacher, index) => (
            <TableRow key={teacher.id} hover>
              <TableCell
                sx={{ ...stickySr, border: (t) => `1px solid ${t.palette.divider}`, fontWeight: 700 }}
              >
                {index + 1}
              </TableCell>
              <TableCell
                sx={{ ...stickyName, border: (t) => `1px solid ${t.palette.divider}`, fontWeight: 700 }}
              >
                {teacher.name}
              </TableCell>
              {dayKeys.map((d) =>
                periodKeys.map((p) => {
                  const cell = lookup.get(`${teacher.id}:${d}:${p}`);
                  return (
                    <TableCell
                      key={`${teacher.id}-${d}-${p}`}
                      align="center"
                      sx={{
                        border: (t) => `1px solid ${t.palette.divider}`,
                        verticalAlign: 'middle',
                        px: 0.5,
                        py: 0.75,
                      }}
                    >
                      {cell ? (
                        <Box>
                          <Typography variant="caption" fontWeight={800} display="block" lineHeight={1.2}>
                            {cell.subjectName ?? '—'}
                          </Typography>
                          <Typography variant="caption" color="text.secondary" display="block" lineHeight={1.2}>
                            {classCode(cell)}
                          </Typography>
                        </Box>
                      ) : null}
                    </TableCell>
                  );
                }),
              )}
            </TableRow>
          ))}
          {!teachers.length ? (
            <TableRow>
              <TableCell colSpan={2 + dayKeys.length * Math.max(periodKeys.length, 1)}>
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
