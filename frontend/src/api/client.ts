import axios from 'axios';

const baseURL = import.meta.env.VITE_API_BASE_URL?.trim() || '';

export const api = axios.create({
  baseURL,
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 30_000,
});

export class ApiError extends Error {
  status?: number;
  details?: unknown;
  constructor(message: string, status?: number, details?: unknown) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.details = details;
  }
}

export function toApiError(err: unknown): ApiError {
  if (axios.isAxiosError(err)) {
    const message =
      (err.response?.data as any)?.message ||
      err.message ||
      'Request failed';
    return new ApiError(message, err.response?.status, err.response?.data);
  }
  return new ApiError('Unexpected error');
}

