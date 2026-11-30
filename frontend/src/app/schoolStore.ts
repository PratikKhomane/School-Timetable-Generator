import * as React from 'react';

const STORAGE_KEY = 'tt_active_school_id';

export function getActiveSchoolId(): number | null {
  const raw = localStorage.getItem(STORAGE_KEY);
  if (!raw) return null;
  const n = Number(raw);
  return Number.isFinite(n) ? n : null;
}

export function setActiveSchoolId(id: number | null) {
  if (id == null) {
    localStorage.removeItem(STORAGE_KEY);
  } else {
    localStorage.setItem(STORAGE_KEY, String(id));
  }
}

export function useActiveSchoolId() {
  const [schoolId, setSchoolId] = React.useState<number | null>(() =>
    getActiveSchoolId(),
  );

  const set = React.useCallback((id: number | null) => {
    setActiveSchoolId(id);
    setSchoolId(id);
  }, []);

  return { schoolId, setSchoolId: set };
}

