export interface Zona {
  idZona: number;
  nombre: string;
  capacidadTotal: number;
  ocupacionActual: number;
  estado: 'activo' | 'inactivo';
}

export interface DisponibilidadZona {
  idZona: number;
  nombre: string;
  capacidadTotal: number;
  ocupacionActual: number;
  espaciosDisponibles: number;
  estadoDisponibilidad: 'Disponible' | 'No disponible';
}

export interface Vehiculo {
  idVehiculo?: number;
  idUsuario?: number;
  placa: string;
  marcaModelo?: string;
  estado?: 'activo' | 'inactivo';
}

export interface UsuarioPrueba {
  idUsuario?: number;
  carne: string;
  nombreCompleto: string;
  fechaVigencia: string;
  estado?: 'activo' | 'inactivo';
  vehiculos: Vehiculo[];
}

export interface ValidacionResponse {
  usuarioValido: boolean;
  vehiculoAutorizado: boolean;
  aprobado: boolean;
  motivo: string;
  usuario?: UsuarioPrueba;
  vehiculos?: Vehiculo[];
}

export interface Movimiento {
  idMovimiento?: number;
  idZona: number;
  nombreZona?: string;
  carne?: string;
  nombreUsuario?: string;
  placa?: string;
  tipoMovimiento: 'INGRESO' | 'SALIDA';
  fechaHora?: string;
  ocupacionActual?: number;
  espaciosDisponibles?: number;
  estadoDisponibilidad?: string;
}

export interface ReporteOcupacion {
  fechaInicio: string | null;
  fechaFin: string | null;
  porZona: { nombreZona: string; ingresos: number; salidas: number; totalMovimientos: number }[];
  ranking: { nombreZona: string; totalMovimientos: number }[];
}
