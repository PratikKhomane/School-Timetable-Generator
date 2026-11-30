import { ReactNode } from 'react';
import { useActiveSchoolId } from '../app/schoolStore';
import { EmptyState } from './States';

export default function RequireSchool({ children }: { children: ReactNode }) {
  const { schoolId } = useActiveSchoolId();
  if (!schoolId) {
    return (
      <EmptyState
        title="Select an active school"
        description="Use the school picker (top right on the Dashboard) or create a school first."
      />
    );
  }
  return <>{children}</>;
}

