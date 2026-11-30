import { useMemo } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Box,
  Button,
  Stack,
  TextField,
  Typography,
  alpha,
} from '@mui/material';
import { useForm } from 'react-hook-form';
import { enqueueSnackbar } from 'notistack';

import { adminLogin } from '../api/endpoints';
import { setLoggedIn } from '../auth/auth';

type FormValues = { username: string; password: string };

export default function LoginPage() {
  const navigate = useNavigate();
  const defaultValues = useMemo<FormValues>(
    () => ({ username: '', password: '' }),
    [],
  );

  const {
    register,
    handleSubmit,
    formState: { isSubmitting },
  } = useForm<FormValues>({ defaultValues });

  return (
    <Box
      sx={{
        minHeight: '100vh',
        display: 'grid',
        gridTemplateColumns: { xs: '1fr', md: '1.05fr 0.95fr' },
      }}
    >
      <Box
        sx={{
          position: 'relative',
          display: { xs: 'none', md: 'flex' },
          flexDirection: 'column',
          justifyContent: 'space-between',
          p: 6,
          color: 'common.white',
          overflow: 'hidden',
          background: `
            linear-gradient(155deg, #0B4F4A 0%, #0F766E 42%, #1F3A5F 100%)
          `,
        }}
      >
        <Box
          sx={{
            position: 'absolute',
            inset: 0,
            backgroundImage: `
              radial-gradient(circle at 20% 20%, rgba(255,255,255,0.14) 0%, transparent 28%),
              radial-gradient(circle at 80% 70%, rgba(255,255,255,0.1) 0%, transparent 30%),
              linear-gradient(rgba(255,255,255,0.05) 1px, transparent 1px),
              linear-gradient(90deg, rgba(255,255,255,0.05) 1px, transparent 1px)
            `,
            backgroundSize: 'auto, auto, 36px 36px, 36px 36px',
            pointerEvents: 'none',
          }}
        />

        <Stack spacing={1.5} sx={{ position: 'relative' }}>
          <Box
            sx={{
              width: 48,
              height: 48,
              borderRadius: 2.5,
              bgcolor: alpha('#fff', 0.14),
              display: 'grid',
              placeItems: 'center',
              fontWeight: 800,
              letterSpacing: '-0.04em',
            }}
          >
            TS
          </Box>
          <Typography
            variant="h3"
            sx={{
              fontFamily: '"Fraunces", Georgia, serif',
              fontWeight: 700,
              maxWidth: 420,
              lineHeight: 1.15,
              mt: 4,
            }}
          >
            Timetable Studio
          </Typography>
          <Typography sx={{ maxWidth: 380, color: alpha('#fff', 0.82), fontSize: '1.05rem' }}>
            Build conflict-free school schedules with a clear workflow—from setup to generation
            to export.
          </Typography>
        </Stack>

        <Stack spacing={1.25} sx={{ position: 'relative' }}>
          {['Whole-school generation', 'Teacher-wise grid view', 'Excel export ready'].map(
            (item) => (
              <Box
                key={item}
                sx={{
                  display: 'inline-flex',
                  alignItems: 'center',
                  gap: 1,
                  px: 1.5,
                  py: 1,
                  borderRadius: 2,
                  bgcolor: alpha('#fff', 0.1),
                  width: 'fit-content',
                  backdropFilter: 'blur(8px)',
                }}
              >
                <Box
                  sx={{
                    width: 7,
                    height: 7,
                    borderRadius: 1,
                    bgcolor: '#9FE8CF',
                  }}
                />
                <Typography variant="body2" fontWeight={700}>
                  {item}
                </Typography>
              </Box>
            ),
          )}
        </Stack>
      </Box>

      <Box
        sx={{
          display: 'grid',
          placeItems: 'center',
          p: { xs: 3, md: 5 },
          background: (t) => t.palette.background.default,
        }}
      >
        <Box
          className="page-enter"
          sx={{
            width: '100%',
            maxWidth: 420,
            p: { xs: 3, md: 4 },
            borderRadius: 4,
            border: (t) => `1px solid ${t.palette.divider}`,
            bgcolor: 'background.paper',
            boxShadow: '0 18px 50px rgba(20,33,43,0.08)',
          }}
        >
          <Typography
            variant="h4"
            sx={{ fontFamily: '"Fraunces", Georgia, serif', fontWeight: 700 }}
          >
            Welcome back
          </Typography>
          <Typography color="text.secondary" sx={{ mt: 0.75 }}>
            Sign in to manage schools, assignments, and timetables.
          </Typography>

          <Box
            component="form"
            onSubmit={handleSubmit(async (values) => {
              const res = await adminLogin(values);
              if (res === 'LOGIN_SUCCESS') {
                setLoggedIn(true);
                enqueueSnackbar('Welcome back!', { variant: 'success' });
                navigate('/app', { replace: true });
                return;
              }
              enqueueSnackbar('Invalid credentials', { variant: 'error' });
            })}
            sx={{ mt: 3.5, display: 'grid', gap: 2 }}
          >
            <TextField
              label="Username"
              autoComplete="username"
              fullWidth
              {...register('username', { required: true })}
            />
            <TextField
              label="Password"
              type="password"
              autoComplete="current-password"
              fullWidth
              {...register('password', { required: true })}
            />
            <Button
              type="submit"
              variant="contained"
              size="large"
              disabled={isSubmitting}
              sx={{ mt: 0.5, py: 1.35 }}
            >
              {isSubmitting ? 'Signing in…' : 'Sign in'}
            </Button>
          </Box>
        </Box>
      </Box>
    </Box>
  );
}
