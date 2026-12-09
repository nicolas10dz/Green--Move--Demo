export type PaymentMethod = 'EFECTIVO' | 'TARJETA' | 'NEQUI' | 'DAVIPLATA';

export interface Payment {
  id?: number;
  idViaje: number;
  monto: number;
  metodoPago: PaymentMethod;
  fechaPago?: string;
  notificacionCorreo?: string;
}