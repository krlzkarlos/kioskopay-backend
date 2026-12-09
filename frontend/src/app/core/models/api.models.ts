export type Rol = 'PADRE' | 'CAJERO' | 'ADMIN';

export type EstadoVenta = 'PAGADA' | 'ANULADA';
export type TipoMovimiento = 'RECARGA' | 'CONSUMO' | 'REEMBOLSO';
export type TipoRestriccion = 'PRODUCTO' | 'CATEGORIA';

export interface HalLink {
  href: string;
}

export type HalLinks = Record<string, HalLink>;

export interface HalEntity {
  _links?: HalLinks;
}

export interface HalCollection<T> extends HalEntity {
  _embedded?: Record<string, T[]>;
}

export interface PageInfo {
  size: number;
  number: number;
  totalElements: number;
  totalPages: number;
}

export interface PageResponse<T> {
  content: T[];
  page: PageInfo;
}

export interface ApiErrorBody {
  fecha?: string;
  estado?: number;
  error?: string;
  mensaje?: string;
  ruta?: string;
  detalles?: Record<string, string> | null;
}

export interface LoginRequest {
  correo: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  tipo: string;
  rol: Rol;
  nombres: string;
  correo: string;
}

export interface RegistroPadreRequest {
  nombres: string;
  apellidos: string;
  dni: string;
  correo: string;
  password: string;
}

export interface Usuario {
  idUsuario: number;
  nombres: string;
  apellidos: string;
  correo: string;
  rol: Rol;
}

export interface Alumno extends HalEntity {
  idAlumno: number;
  codigoAlumno: string;
  nombres: string;
  apellidos: string;
  grado: string;
  seccion: string;
  activo: boolean;
  idBilletera: number | null;
  saldo: number | null;
  limiteDiario: number | null;
}

export interface AlumnoRequest {
  nombres: string;
  apellidos: string;
  grado: string;
  seccion: string;
}

export interface Billetera extends HalEntity {
  idBilletera: number;
  idAlumno: number;
  alumno: string;
  saldo: number;
  limiteDiario: number;
  fechaActualizacion: string;
}

export interface Movimiento {
  idMovimiento: number;
  tipo: TipoMovimiento;
  monto: number;
  saldoResultante: number;
  idVenta: number | null;
  fecha: string;
}

export interface RecargaRequest {
  monto: number;
  medioPago: string;
}

export interface LimiteRequest {
  limiteDiario: number;
}

export interface Categoria {
  idCategoria: number;
  nombre: string;
  activo: boolean;
}

export interface CategoriaRequest {
  nombre: string;
}

export interface Producto {
  idProducto: number;
  idCategoria: number;
  categoria: string;
  nombre: string;
  precio: number;
  stock: number;
  octogonos: number;
  esSaludable: boolean;
  activo: boolean;
}

export interface ProductoRequest {
  idCategoria: number;
  nombre: string;
  precio: number;
  stock: number;
  octogonos: number;
}

export interface Restriccion {
  idRestriccion: number;
  tipo: TipoRestriccion;
  idProducto: number | null;
  idCategoria: number | null;
  nombre: string;
}

export interface RestriccionRequest {
  idProducto?: number | null;
  idCategoria?: number | null;
}

export interface ItemVentaRequest {
  idProducto: number;
  cantidad: number;
}

export interface VentaRequest {
  codigoAlumno: string;
  items: ItemVentaRequest[];
}

export interface DetalleVenta {
  idProducto: number;
  producto: string;
  cantidad: number;
  precioUnitario: number;
  subtotal: number;
  esSaludable: boolean;
}

export interface Venta extends HalEntity {
  idVenta: number;
  idAlumno: number;
  codigoAlumno: string;
  alumno: string;
  cajero: string;
  total: number;
  estado: EstadoVenta;
  fecha: string;
  detalles: DetalleVenta[];
}

export interface ReporteConsumo {
  idAlumno: number;
  alumno: string;
  desde: string;
  hasta: string;
  totalGastado: number;
  porcentajeSaludable: number;
  cantidadCompras: number;
  cantidadAnuladas: number;
  compras: Venta[];
}

export interface ReporteVentasDia {
  fecha: string;
  totalVendido: number;
  numeroVentas: number;
  productoMasVendido: string | null;
  unidadesProductoMasVendido: number;
}

export interface ItemCarrito {
  producto: Producto;
  cantidad: number;
}
