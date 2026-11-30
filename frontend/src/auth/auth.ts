const STORAGE_KEY = 'tt_logged_in';

export function isLoggedIn(): boolean {
  return localStorage.getItem(STORAGE_KEY) === 'true';
}

export function setLoggedIn(value: boolean) {
  localStorage.setItem(STORAGE_KEY, value ? 'true' : 'false');
}

