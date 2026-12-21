export type Role = 'SUPER_ADMIN' | 'ADMIN' | 'FLEET_MANAGER' | 'DISPATCHER' | 'DRIVER';

export interface UserSummary {
  id: string;
  organisationId: string;
  organisationName: string;
  firstName: string;
  lastName: string;
  email: string;
  phone?: string;
  role: Role;
  currency: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  expiresInMs: number;
  user: UserSummary;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export type VehicleStatus = 'AVAILABLE' | 'ASSIGNED' | 'IN_TRANSIT' | 'MAINTENANCE' | 'OUT_OF_SERVICE';

export interface Vehicle {
  id: string;
  registrationNumber: string;
  make: string;
  model: string;
  year: number;
  vehicleType: string;
  vin: string;
  capacityKg: number;
  fuelType: string;
  currentMileageKm: number;
  insuranceExpiry?: string;
  licenceExpiry?: string;
  status: VehicleStatus;
}

export interface Driver {
  id: string;
  fullName: string;
  email: string;
  phone: string;
  licenceNumber: string;
  licenceCategory: string;
  licenceExpiryDate: string;
  employmentStatus: string;
  availabilityStatus: string;
  rating: number;
  assignedVehicleId?: string;
}

export type ShipmentStatus =
  | 'CREATED'
  | 'PENDING'
  | 'ASSIGNED'
  | 'PICKED_UP'
  | 'IN_TRANSIT'
  | 'OUT_FOR_DELIVERY'
  | 'DELIVERED'
  | 'DELAYED'
  | 'CANCELLED'
  | 'FAILED';

export interface Shipment {
  id: string;
  trackingNumber: string;
  senderName: string;
  recipientName: string;
  pickupAddress: string;
  deliveryAddress: string;
  weightKg: number;
  priority: string;
  status: ShipmentStatus;
  quotedRevenue: number;
  expectedDeliveryAt?: string;
  assignedDriverId?: string;
  assignedVehicleId?: string;
  createdAt: string;
}

export interface DashboardOverview {
  currency: string;
  totalVehicles: number;
  availableVehicles: number;
  vehiclesOnDelivery: number;
  vehiclesInMaintenance: number;
  activeDrivers: number;
  totalShipments: number;
  pendingShipments: number;
  completedDeliveries: number;
  delayedDeliveries: number;
  maintenanceAlerts: number;
  monthlyOperationalCosts: number;
  deliveredRevenue: number;
}
