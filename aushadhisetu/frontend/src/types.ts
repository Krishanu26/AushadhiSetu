export type Role = 'PATIENT' | 'PHARMACY' | 'ADMIN';

// Local CSV record identifiers are UUID strings.
export interface User { id: string; name: string; email: string; role: Role; }
export interface AuthResponse { token: string; user: User; }
export interface DashboardSummary {
  role: Role; primaryCount: number; secondaryCount: number; tertiaryCount: number;
  stockUnits: number; lowStockBatches: number; expiringBatches: number;
  activePharmacies: number; registeredPatients: number;
}
export interface InventoryItem {
  batchId: string; pharmacyId: string; pharmacyName: string; address: string;
  city: string; state: string; pincode: string; medicineId: string;
  medicineName: string; brand: string; strength: string; dosageForm: string;
  quantity: number; mrp: number; batchNumber: string; expiryDate: string;
  updatedAt: string; prescriptionRequired: boolean;
}
export interface Medicine {
  id: string; name: string; brand: string; strength: string;
  dosageForm: string; prescriptionRequired: boolean;
}
export type ReservationStatus = 'PENDING' | 'CONFIRMED' | 'READY_FOR_PICKUP' | 'FULFILLED' | 'CANCELLED';
export interface Reservation {
  id: string; patientName: string; pharmacyName: string; medicineName: string;
  strength: string; batchNumber: string; quantity: number; unitPrice: number;
  status: ReservationStatus; createdAt: string; updatedAt: string; note?: string;
}
export interface Activity {
  id: string; medicineName: string; pharmacyName: string; type: string;
  quantityDelta: number; actor: string; note: string; createdAt: string;
}
