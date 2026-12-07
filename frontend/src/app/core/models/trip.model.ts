export type TripStatus =
  | 'solicitado'
  | 'aceptado'
  | 'en curso'
  | 'finalizado'
  | 'cancelado';

export interface Trip {
  id: number;
  origen: string;
  destino: string;
  estado: TripStatus;
  precio: number;
  distanciaKm?: number;
  idPasajero: number;
  idConductor?: number;
  idVehiculo?: number;
  fechaCreacion?: string;
  notificacionCorreo?: string;
}

export interface CreateTripRequest {
  origen: string;
  destino: string;
  idPasajero: number;
}

export interface FinishTripRequest {
  distanciaKm: number;
}

export interface RateTripRequest {
  calificacion: number;
  comentario?: string;
}