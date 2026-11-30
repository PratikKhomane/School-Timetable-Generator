import { Alert, Box, CircularProgress, Typography, alpha } from '@mui/material';

export function LoadingState({ label = 'Loading…' }: { label?: string }) {
  return (
    <Box
      sx={{
        display: 'grid',
        placeItems: 'center',
        py: 7,
        borderRadius: 3,
        border: (t) => `1px dashed ${t.palette.divider}`,
        bgcolor: (t) => alpha(t.palette.background.paper, 0.65),
      }}
    >
      <CircularProgress size={34} thickness={4} />
      <Typography variant="body2" color="text.secondary" sx={{ mt: 2, fontWeight: 600 }}>
        {label}
      </Typography>
    </Box>
  );
}

export function ErrorState({
  title = 'Something went wrong',
  description,
}: {
  title?: string;
  description?: string;
}) {
  return (
    <Alert
      severity="error"
      sx={{
        borderRadius: 3,
        border: (t) => `1px solid ${alpha(t.palette.error.main, 0.2)}`,
      }}
    >
      <Typography fontWeight={800}>{title}</Typography>
      {description ? <Typography variant="body2">{description}</Typography> : null}
    </Alert>
  );
}

export function EmptyState({
  title = 'No data yet',
  description,
}: {
  title?: string;
  description?: string;
}) {
  return (
    <Box
      sx={{
        p: 3,
        borderRadius: 3,
        border: (t) => `1px dashed ${t.palette.divider}`,
        bgcolor: (t) => alpha(t.palette.primary.main, 0.04),
        textAlign: 'center',
      }}
    >
      <Typography fontWeight={800}>{title}</Typography>
      {description ? (
        <Typography variant="body2" color="text.secondary" sx={{ mt: 0.75, maxWidth: 420, mx: 'auto' }}>
          {description}
        </Typography>
      ) : null}
    </Box>
  );
}
