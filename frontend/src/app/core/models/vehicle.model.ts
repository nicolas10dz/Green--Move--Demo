export interface Vehicle {
  id?: number;
  placa: string;
  modelo: string;
  tipo: string;
  capacidad: number;
  idConductor?: number;
}