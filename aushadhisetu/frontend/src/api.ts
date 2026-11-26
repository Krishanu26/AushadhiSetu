import type { Activity, AuthResponse, DashboardSummary, InventoryItem, Medicine, Reservation, ReservationStatus, User } from './types';

const API_BASE = import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api';
const TOKEN_KEY = 'aushadhisetu_token';

export function getToken() { return localStorage.getItem(TOKEN_KEY); }
export function setToken(token: string) { localStorage.setItem(TOKEN_KEY, token); }
export function clearToken() { localStorage.removeItem(TOKEN_KEY); }

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const token = getToken();
  const headers = new Headers(options.headers);
  if (!headers.has('Content-Type') && options.body) headers.set('Content-Type', 'application/json');
  if (token) headers.set('Authorization', `Bearer ${token}`);
  let response: Response;
  try {
    response = await fetch(`${API_BASE}${path}`, { ...options, headers });
  } catch {
    throw new Error('Cannot reach the API. Start the Java backend at http://localhost:8080 and try again.');
  }
  const contentType = response.headers.get('content-type') ?? '';
  const payload = contentType.includes('application/json') ? await response.json() : null;
  if (!response.ok) throw new Error(payload?.message ?? `Request failed (${response.status})`);
  return payload as T;
}

export const api = {
  login: (email: string, password: string) => request<AuthResponse>('/auth/login', { method: 'POST', body: JSON.stringify({ email, password }) }),
  register: (name: string, email: string, password: string) => request<AuthResponse>('/auth/register', { method: 'POST', body: JSON.stringify({ name, email, password }) }),
  me: () => request<User>('/auth/me'),
  dashboard: () => request<DashboardSummary>('/dashboard/summary'),
  activity: () => request<Activity[]>('/dashboard/activity'),
  searchAvailability: (q: string, city: string) => request<InventoryItem[]>(`/catalog/availability?q=${encodeURIComponent(q)}&city=${encodeURIComponent(city)}`),
  medicines: (q = '') => request<Medicine[]>(`/catalog/medicines?q=${encodeURIComponent(q)}`),
  inventory: () => request<InventoryItem[]>('/inventory/mine'),
  addBatch: (body: { medicineId: string; batchNumber: string; expiryDate: string; quantity: number; mrp: number }) => request<InventoryItem>('/inventory/batches', { method: 'POST', body: JSON.stringify(body) }),
  adjustStock: (id: string, quantityDelta: number, note: string) => request<InventoryItem>(`/inventory/batches/${id}/adjust`, { method: 'PATCH', body: JSON.stringify({ quantityDelta, note }) }),
  createReservation: (batchId: string, quantity: number, note: string) => request<Reservation>('/reservations', { method: 'POST', body: JSON.stringify({ batchId, quantity, note }) }),
  myReservations: () => request<Reservation[]>('/reservations/mine'),
  pharmacyReservations: () => request<Reservation[]>('/reservations/pharmacy'),
  updateReservation: (id: string, status: ReservationStatus) => request<Reservation>(`/reservations/${id}/status`, { method: 'PATCH', body: JSON.stringify({ status }) }),
};
