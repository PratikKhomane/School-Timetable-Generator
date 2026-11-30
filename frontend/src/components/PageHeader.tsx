import { Box, Breadcrumbs, Link, Typography } from '@mui/material';
import { Link as RouterLink } from 'react-router-dom';

export default function PageHeader(props: {
  title: string;
  subtitle?: string;
  crumbs?: { label: string; to?: string }[];
  right?: React.ReactNode;
}) {
  const { title, subtitle, crumbs, right } = props;
  return (
    <Box
      sx={{
        display: 'flex',
        alignItems: { xs: 'flex-start', md: 'center' },
        justifyContent: 'space-between',
        gap: 2,
        flexWrap: 'wrap',
        mb: 3,
        p: { xs: 2, md: 2.5 },
        borderRadius: 3,
        border: (t) => `1px solid ${t.palette.divider}`,
        background: (t) =>
          `linear-gradient(135deg, ${t.palette.background.paper} 0%, rgba(232,241,240,0.7) 100%)`,
        boxShadow: '0 8px 28px rgba(20,33,43,0.04)',
        position: 'relative',
        overflow: 'hidden',
        '&::before': {
          content: '""',
          position: 'absolute',
          left: 0,
          top: 0,
          bottom: 0,
          width: 4,
          background: (t) =>
            `linear-gradient(180deg, ${t.palette.primary.main}, ${t.palette.secondary.main})`,
        },
      }}
    >
      <Box sx={{ pl: 0.5 }}>
        {crumbs?.length ? (
          <Breadcrumbs sx={{ mb: 0.5 }}>
            {crumbs.map((c, idx) =>
              c.to ? (
                <Link
                  key={idx}
                  component={RouterLink}
                  to={c.to}
                  color="inherit"
                  underline="hover"
                  variant="body2"
                >
                  {c.label}
                </Link>
              ) : (
                <Typography key={idx} variant="body2" color="text.secondary">
                  {c.label}
                </Typography>
              ),
            )}
          </Breadcrumbs>
        ) : null}
        <Typography
          variant="h5"
          sx={{
            fontFamily: '"Fraunces", Georgia, serif',
            fontWeight: 700,
            lineHeight: 1.2,
            letterSpacing: '-0.02em',
          }}
        >
          {title}
        </Typography>
        {subtitle ? (
          <Typography variant="body2" color="text.secondary" sx={{ mt: 0.6, maxWidth: 640 }}>
            {subtitle}
          </Typography>
        ) : null}
      </Box>
      {right ? (
        <Box sx={{ display: 'flex', gap: 1.25, alignItems: 'center', flexWrap: 'wrap' }}>{right}</Box>
      ) : null}
    </Box>
  );
}
