import * as React from 'react';
import { Outlet, useLocation, useNavigate } from 'react-router-dom';
import {
  AppBar,
  Box,
  Divider,
  Drawer,
  IconButton,
  List,
  ListItemButton,
  ListItemIcon,
  ListItemText,
  Stack,
  Toolbar,
  Typography,
  useMediaQuery,
  alpha,
} from '@mui/material';
import DashboardIcon from '@mui/icons-material/Dashboard';
import SchoolIcon from '@mui/icons-material/School';
import PeopleIcon from '@mui/icons-material/People';
import MenuBookIcon from '@mui/icons-material/MenuBook';
import MeetingRoomIcon from '@mui/icons-material/MeetingRoom';
import ClassIcon from '@mui/icons-material/Class';
import ViewWeekIcon from '@mui/icons-material/ViewWeek';
import CalendarMonthIcon from '@mui/icons-material/CalendarMonth';
import AccessTimeIcon from '@mui/icons-material/AccessTime';
import PlaylistAddCheckIcon from '@mui/icons-material/PlaylistAddCheck';
import BlockIcon from '@mui/icons-material/Block';
import TableViewIcon from '@mui/icons-material/TableView';
import GridOnIcon from '@mui/icons-material/GridOn';
import FactCheckIcon from '@mui/icons-material/FactCheck';
import SwapHorizIcon from '@mui/icons-material/SwapHoriz';
import WorkIcon from '@mui/icons-material/Work';
import LogoutIcon from '@mui/icons-material/Logout';
import MenuIcon from '@mui/icons-material/Menu';

import { theme } from '../theme';
import { setLoggedIn } from '../../auth/auth';

const drawerWidth = 286;

type NavItem = {
  label: string;
  to: string;
  icon: React.ReactNode;
};

type NavGroup = {
  title: string;
  items: NavItem[];
};

const navGroups: NavGroup[] = [
  {
    title: 'Overview',
    items: [{ label: 'Dashboard', to: '/app', icon: <DashboardIcon /> }],
  },
  {
    title: 'School setup',
    items: [
      { label: 'Schools', to: '/app/schools', icon: <SchoolIcon /> },
      { label: 'Teachers', to: '/app/teachers', icon: <PeopleIcon /> },
      { label: 'Subjects', to: '/app/subjects', icon: <MenuBookIcon /> },
      { label: 'Rooms', to: '/app/rooms', icon: <MeetingRoomIcon /> },
      { label: 'Classes', to: '/app/classes', icon: <ClassIcon /> },
      { label: 'Sections', to: '/app/sections', icon: <ViewWeekIcon /> },
      { label: 'Days', to: '/app/days', icon: <CalendarMonthIcon /> },
      { label: 'Periods', to: '/app/periods', icon: <AccessTimeIcon /> },
    ],
  },
  {
    title: 'Scheduling',
    items: [
      { label: 'Assignments', to: '/app/assignments', icon: <PlaylistAddCheckIcon /> },
      { label: 'Unavailability', to: '/app/unavailability', icon: <BlockIcon /> },
      { label: 'Timetables', to: '/app/timetables', icon: <TableViewIcon /> },
      { label: 'Grid Viewer', to: '/app/grid', icon: <GridOnIcon /> },
    ],
  },
  {
    title: 'Insights',
    items: [
      { label: 'Conflicts', to: '/app/conflicts', icon: <FactCheckIcon /> },
      { label: 'Substitutes', to: '/app/substitutes', icon: <SwapHorizIcon /> },
      { label: 'Workload', to: '/app/workload', icon: <WorkIcon /> },
    ],
  },
];

const flatNav = navGroups.flatMap((g) => g.items);

function currentLabel(pathname: string) {
  const exact = flatNav.find((n) => n.to === pathname);
  if (exact) return exact.label;
  const nested = flatNav.find((n) => n.to !== '/app' && pathname.startsWith(n.to));
  return nested?.label ?? 'Timetable Studio';
}

export default function AppShell() {
  const location = useLocation();
  const navigate = useNavigate();
  const isDesktop = useMediaQuery(theme.breakpoints.up('lg'));
  const [mobileOpen, setMobileOpen] = React.useState(false);

  const drawer = (
    <Box sx={{ height: '100%', display: 'flex', flexDirection: 'column' }}>
      <Box sx={{ px: 2.25, py: 2.25 }}>
        <Stack direction="row" spacing={1.5} alignItems="center">
          <Box
            className="brand-mark"
            sx={{
              width: 40,
              height: 40,
              borderRadius: 2.5,
              background: (t) =>
                `linear-gradient(145deg, ${t.palette.primary.main} 0%, ${t.palette.secondary.main} 100%)`,
              display: 'grid',
              placeItems: 'center',
              color: 'common.white',
              fontWeight: 800,
              fontSize: 14,
              letterSpacing: '-0.04em',
              flexShrink: 0,
            }}
          >
            TS
          </Box>
          <Box sx={{ minWidth: 0 }}>
            <Typography
              variant="h6"
              sx={{
                fontFamily: '"Fraunces", Georgia, serif',
                fontWeight: 700,
                lineHeight: 1.15,
                fontSize: '1.15rem',
              }}
            >
              Timetable Studio
            </Typography>
            <Typography variant="caption" color="text.secondary">
              Plan · Generate · Publish
            </Typography>
          </Box>
        </Stack>
      </Box>

      <Box sx={{ flex: 1, overflow: 'auto', px: 1, pb: 1 }}>
        {navGroups.map((group) => (
          <Box key={group.title} sx={{ mb: 1.25 }}>
            <Typography
              variant="overline"
              sx={{
                px: 1.5,
                color: 'text.secondary',
                display: 'block',
                mb: 0.25,
              }}
            >
              {group.title}
            </Typography>
            <List dense disablePadding>
              {group.items.map((item) => {
                const selected =
                  location.pathname === item.to ||
                  (item.to !== '/app' && location.pathname.startsWith(item.to));
                return (
                  <ListItemButton
                    key={item.to}
                    selected={selected}
                    onClick={() => {
                      navigate(item.to);
                      setMobileOpen(false);
                    }}
                    sx={{ mx: 0.5, my: 0.15, py: 0.85 }}
                  >
                    <ListItemIcon sx={{ minWidth: 38, color: selected ? 'inherit' : 'text.secondary' }}>
                      {item.icon}
                    </ListItemIcon>
                    <ListItemText
                      primary={item.label}
                      primaryTypographyProps={{ fontWeight: selected ? 800 : 600, fontSize: 13.5 }}
                    />
                  </ListItemButton>
                );
              })}
            </List>
          </Box>
        ))}
      </Box>

      <Divider />
      <List dense sx={{ py: 1, px: 1 }}>
        <ListItemButton
          onClick={() => {
            setLoggedIn(false);
            navigate('/login', { replace: true });
          }}
          sx={{ mx: 0.5, borderRadius: 2 }}
        >
          <ListItemIcon sx={{ minWidth: 38, color: 'text.secondary' }}>
            <LogoutIcon />
          </ListItemIcon>
          <ListItemText primary="Logout" primaryTypographyProps={{ fontWeight: 700 }} />
        </ListItemButton>
      </List>
    </Box>
  );

  return (
    <Box sx={{ display: 'flex', minHeight: '100vh' }}>
      <AppBar
        position="fixed"
        color="transparent"
        elevation={0}
        sx={{
          backdropFilter: 'blur(14px)',
          borderBottom: (t) => `1px solid ${t.palette.divider}`,
          zIndex: (t) => t.zIndex.drawer + 1,
        }}
      >
        <Toolbar sx={{ gap: 1.5, minHeight: { xs: 64, md: 68 } }}>
          {!isDesktop && (
            <IconButton onClick={() => setMobileOpen(true)} edge="start" aria-label="Open menu">
              <MenuIcon />
            </IconButton>
          )}
          <Box sx={{ flex: 1, minWidth: 0 }}>
            <Typography variant="caption" color="text.secondary" sx={{ display: 'block', lineHeight: 1 }}>
              Workspace
            </Typography>
            <Typography variant="subtitle1" fontWeight={800} noWrap>
              {currentLabel(location.pathname)}
            </Typography>
          </Box>
          <Box
            sx={{
              display: { xs: 'none', sm: 'flex' },
              alignItems: 'center',
              px: 1.25,
              py: 0.6,
              borderRadius: 2,
              border: (t) => `1px solid ${t.palette.divider}`,
              bgcolor: (t) => alpha(t.palette.background.paper, 0.8),
            }}
          >
            <Box
              sx={{
                width: 8,
                height: 8,
                borderRadius: 1,
                bgcolor: 'success.main',
                mr: 1,
              }}
            />
            <Typography variant="caption" fontWeight={700} color="text.secondary">
              Ready
            </Typography>
          </Box>
        </Toolbar>
      </AppBar>

      <Box component="nav" sx={{ width: { lg: drawerWidth }, flexShrink: { lg: 0 } }}>
        <Drawer
          variant={isDesktop ? 'permanent' : 'temporary'}
          open={isDesktop ? true : mobileOpen}
          onClose={() => setMobileOpen(false)}
          ModalProps={{ keepMounted: true }}
          sx={{
            '& .MuiDrawer-paper': {
              width: drawerWidth,
              boxSizing: 'border-box',
            },
          }}
        >
          {drawer}
        </Drawer>
      </Box>

      <Box
        component="main"
        className="page-enter"
        sx={{
          flexGrow: 1,
          p: { xs: 2, md: 3.25 },
          pt: { xs: 11, md: 12 },
          maxWidth: 1400,
          width: '100%',
        }}
      >
        <Outlet />
      </Box>
    </Box>
  );
}
