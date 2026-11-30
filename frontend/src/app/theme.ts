import { createTheme, alpha } from '@mui/material/styles';

const ink = '#14212B';
const teal = '#0F766E';
const tealDeep = '#0B4F4A';
const mist = '#E8F1F0';
const paper = '#FFFFFF';
const soft = '#F3F7F6';

export const theme = createTheme({
  palette: {
    mode: 'light',
    primary: {
      main: teal,
      dark: tealDeep,
      light: '#2A9A91',
      contrastText: '#FFFFFF',
    },
    secondary: {
      main: '#1F3A5F',
      contrastText: '#FFFFFF',
    },
    success: {
      main: '#2F9E76',
    },
    warning: {
      main: '#C9852C',
    },
    error: {
      main: '#C4474A',
    },
    info: {
      main: '#2F6FED',
    },
    text: {
      primary: ink,
      secondary: alpha(ink, 0.62),
    },
    divider: alpha(ink, 0.08),
    background: {
      default: soft,
      paper: paper,
    },
  },
  shape: {
    borderRadius: 14,
  },
  typography: {
    fontFamily: [
      '"Plus Jakarta Sans"',
      'Segoe UI',
      'Helvetica',
      'Arial',
      'sans-serif',
    ].join(','),
    h1: { fontFamily: '"Fraunces", Georgia, serif', fontWeight: 700 },
    h2: { fontFamily: '"Fraunces", Georgia, serif', fontWeight: 700 },
    h3: { fontFamily: '"Fraunces", Georgia, serif', fontWeight: 700 },
    h4: { fontFamily: '"Fraunces", Georgia, serif', fontWeight: 700 },
    h5: { fontFamily: '"Fraunces", Georgia, serif', fontWeight: 700 },
    h6: { fontWeight: 800, letterSpacing: '-0.01em' },
    subtitle1: { fontWeight: 700 },
    button: { textTransform: 'none', fontWeight: 700, letterSpacing: 0 },
    overline: {
      fontWeight: 700,
      letterSpacing: '0.08em',
      fontSize: '0.7rem',
    },
  },
  shadows: [
    'none',
    '0 1px 2px rgba(20,33,43,0.04)',
    '0 4px 14px rgba(20,33,43,0.05)',
    '0 8px 24px rgba(20,33,43,0.06)',
    '0 12px 32px rgba(20,33,43,0.07)',
    '0 16px 40px rgba(20,33,43,0.08)',
    '0 16px 40px rgba(20,33,43,0.08)',
    '0 16px 40px rgba(20,33,43,0.08)',
    '0 16px 40px rgba(20,33,43,0.08)',
    '0 16px 40px rgba(20,33,43,0.08)',
    '0 16px 40px rgba(20,33,43,0.08)',
    '0 16px 40px rgba(20,33,43,0.08)',
    '0 16px 40px rgba(20,33,43,0.08)',
    '0 16px 40px rgba(20,33,43,0.08)',
    '0 16px 40px rgba(20,33,43,0.08)',
    '0 16px 40px rgba(20,33,43,0.08)',
    '0 16px 40px rgba(20,33,43,0.08)',
    '0 16px 40px rgba(20,33,43,0.08)',
    '0 16px 40px rgba(20,33,43,0.08)',
    '0 16px 40px rgba(20,33,43,0.08)',
    '0 16px 40px rgba(20,33,43,0.08)',
    '0 16px 40px rgba(20,33,43,0.08)',
    '0 16px 40px rgba(20,33,43,0.08)',
    '0 16px 40px rgba(20,33,43,0.08)',
    '0 16px 40px rgba(20,33,43,0.08)',
  ],
  components: {
    MuiCssBaseline: {
      styleOverrides: {
        body: {
          backgroundColor: soft,
          backgroundImage: `
            radial-gradient(900px 420px at 0% -10%, ${alpha('#0F766E', 0.12)} 0%, transparent 55%),
            radial-gradient(700px 380px at 100% 0%, ${alpha('#1F3A5F', 0.08)} 0%, transparent 50%),
            linear-gradient(${alpha(ink, 0.03)} 1px, transparent 1px),
            linear-gradient(90deg, ${alpha(ink, 0.03)} 1px, transparent 1px)
          `,
          backgroundSize: 'auto, auto, 28px 28px, 28px 28px',
          backgroundAttachment: 'fixed',
        },
      },
    },
    MuiPaper: {
      defaultProps: {
        elevation: 0,
      },
      styleOverrides: {
        root: {
          backgroundImage: 'none',
        },
      },
    },
    MuiCard: {
      defaultProps: {
        elevation: 0,
      },
      styleOverrides: {
        root: {
          border: `1px solid ${alpha(ink, 0.08)}`,
          backgroundImage: `linear-gradient(180deg, ${paper} 0%, ${alpha(mist, 0.35)} 100%)`,
          boxShadow: '0 8px 28px rgba(20,33,43,0.04)',
        },
      },
    },
    MuiButton: {
      defaultProps: {
        disableElevation: true,
      },
      styleOverrides: {
        root: {
          borderRadius: 12,
          paddingInline: 16,
        },
        containedPrimary: {
          backgroundImage: `linear-gradient(135deg, ${teal} 0%, ${tealDeep} 100%)`,
          '&:hover': {
            backgroundImage: `linear-gradient(135deg, #12857C 0%, ${tealDeep} 100%)`,
          },
        },
        outlined: {
          borderColor: alpha(ink, 0.14),
          backgroundColor: alpha(paper, 0.7),
        },
      },
    },
    MuiTextField: {
      defaultProps: {
        size: 'small',
      },
    },
    MuiOutlinedInput: {
      styleOverrides: {
        root: {
          backgroundColor: alpha(paper, 0.9),
          borderRadius: 12,
          '&:hover .MuiOutlinedInput-notchedOutline': {
            borderColor: alpha(teal, 0.45),
          },
        },
      },
    },
    MuiListItemButton: {
      styleOverrides: {
        root: {
          borderRadius: 12,
          '&.Mui-selected': {
            backgroundColor: alpha(teal, 0.12),
            color: tealDeep,
            '& .MuiListItemIcon-root': {
              color: tealDeep,
            },
            '&:hover': {
              backgroundColor: alpha(teal, 0.16),
            },
          },
        },
      },
    },
    MuiChip: {
      styleOverrides: {
        root: {
          borderRadius: 10,
          fontWeight: 700,
        },
        outlined: {
          backgroundColor: alpha(paper, 0.75),
        },
      },
    },
    MuiLinearProgress: {
      styleOverrides: {
        root: {
          borderRadius: 8,
          backgroundColor: alpha(teal, 0.12),
        },
        bar: {
          borderRadius: 8,
        },
      },
    },
    MuiAppBar: {
      styleOverrides: {
        root: {
          backgroundColor: alpha(paper, 0.78),
        },
      },
    },
    MuiDrawer: {
      styleOverrides: {
        paper: {
          borderRight: `1px solid ${alpha(ink, 0.08)}`,
          backgroundImage: `
            linear-gradient(180deg, ${alpha('#0F766E', 0.06)} 0%, transparent 28%),
            linear-gradient(180deg, ${paper} 0%, ${soft} 100%)
          `,
        },
      },
    },
    MuiTableCell: {
      styleOverrides: {
        head: {
          fontWeight: 800,
          backgroundColor: alpha(mist, 0.65),
        },
      },
    },
  },
});
