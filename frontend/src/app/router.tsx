import { createBrowserRouter, Navigate } from 'react-router-dom';
import RequireAuth from './routes/RequireAuth';
import AppShell from './shell/AppShell';
import LoginPage from '../pages/LoginPage';
import DashboardPage from '../pages/DashboardPage';
import SchoolsPage from '../pages/SchoolsPage';
import TeachersPage from '../pages/TeachersPage';
import SubjectsPage from '../pages/SubjectsPage';
import RoomsPage from '../pages/RoomsPage';
import ClassesPage from '../pages/ClassesPage';
import SectionsPage from '../pages/SectionsPage';
import DaysPage from '../pages/DaysPage';
import PeriodsPage from '../pages/PeriodsPage';
import AssignmentsPage from '../pages/AssignmentsPage';
import UnavailabilityPage from '../pages/UnavailabilityPage';
import TimetablesPage from '../pages/TimetablesPage';
import GridViewerPage from '../pages/GridViewerPage';
import ConflictsPage from '../pages/ConflictsPage';
import SubstitutePage from '../pages/SubstitutePage';
import WorkloadPage from '../pages/WorkloadPage';

export const router = createBrowserRouter([
  { path: '/', element: <Navigate to="/app" replace /> },
  { path: '/login', element: <LoginPage /> },
  {
    path: '/app',
    element: (
      <RequireAuth>
        <AppShell />
      </RequireAuth>
    ),
    children: [
      { index: true, element: <DashboardPage /> },
      { path: 'schools', element: <SchoolsPage /> },
      { path: 'teachers', element: <TeachersPage /> },
      { path: 'subjects', element: <SubjectsPage /> },
      { path: 'rooms', element: <RoomsPage /> },
      { path: 'classes', element: <ClassesPage /> },
      { path: 'sections', element: <SectionsPage /> },
      { path: 'days', element: <DaysPage /> },
      { path: 'periods', element: <PeriodsPage /> },
      { path: 'assignments', element: <AssignmentsPage /> },
      { path: 'unavailability', element: <UnavailabilityPage /> },
      { path: 'timetables', element: <TimetablesPage /> },
      { path: 'grid', element: <GridViewerPage /> },
      { path: 'conflicts', element: <ConflictsPage /> },
      { path: 'substitutes', element: <SubstitutePage /> },
      { path: 'workload', element: <WorkloadPage /> },
    ],
  },
  { path: '*', element: <Navigate to="/app" replace /> },
]);

