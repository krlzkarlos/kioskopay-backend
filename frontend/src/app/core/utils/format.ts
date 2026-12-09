import { Rol } from '../models/api.models';

const MONEDA = new Intl.NumberFormat('en-US', {
  minimumFractionDigits: 2,
  maximumFractionDigits: 2,
});

/** Formatea un monto como S/ 1,234.50 (formato usado en los mockups). */
export function soles(valor: number | string | null | undefined): string {
  if (valor === null || valor === undefined || valor === '') {
    return 'S/ 0.00';
  }
  const numero = typeof valor === 'string' ? Number(valor) : valor;
  if (!Number.isFinite(numero)) {
    return 'S/ 0.00';
  }
  return `S/ ${MONEDA.format(numero)}`;
}

function partes(iso: string): { fecha: string; hora: string } {
  const [fecha = '', horaCompleta = ''] = iso.split('T');
  const [anio = '', mes = '', dia = ''] = fecha.split('-');
  const hora = horaCompleta.slice(0, 5);
  return {
    fecha: anio && mes && dia ? `${dia}/${mes}/${anio}` : fecha,
    hora,
  };
}

export function fecha(iso: string | null | undefined): string {
  if (!iso) {
    return '—';
  }
  const { fecha: valor } = partes(iso);
  return valor || '—';
}

export function fechaHora(iso: string | null | undefined): string {
  if (!iso) {
    return '—';
  }
  const { fecha: valor, hora } = partes(iso);
  return hora ? `${valor} ${hora}` : valor;
}

export function hoyIso(): string {
  const ahora = new Date();
  const offset = ahora.getTimezoneOffset();
  return new Date(ahora.getTime() - offset * 60_000).toISOString().slice(0, 10);
}

export function primerDiaDelMesIso(): string {
  const ahora = new Date();
  const anio = ahora.getFullYear();
  const mes = String(ahora.getMonth() + 1).padStart(2, '0');
  return `${anio}-${mes}-01`;
}

export function iniciales(nombres: string | null | undefined, apellidos?: string | null): string {
  const nombre = (nombres ?? '').trim();
  const apellido = (apellidos ?? '').trim();
  const primera = nombre.charAt(0);
  const segunda = apellido.charAt(0) || nombre.split(/\s+/)[1]?.charAt(0) || '';
  return `${primera}${segunda}`.toUpperCase() || 'KP';
}

export function nombreCompleto(persona: { nombres: string; apellidos: string } | null | undefined): string {
  if (!persona) {
    return '—';
  }
  return `${persona.nombres} ${persona.apellidos}`.trim();
}

export function descripcionRol(rol: Rol | string | null | undefined): string {
  switch (rol) {
    case 'PADRE':
      return 'Padre de familia';
    case 'CAJERO':
      return 'Cajero';
    case 'ADMIN':
      return 'Administrador';
    default:
      return 'Usuario';
  }
}

export function rutaInicio(rol: Rol | string | null | undefined): string {
  switch (rol) {
    case 'PADRE':
      return '/padre/inicio';
    case 'CAJERO':
      return '/cajero/punto-venta';
    case 'ADMIN':
      return '/admin/ventas-dia';
    default:
      return '/login';
  }
}

export function porcentaje(valor: number | null | undefined): string {
  if (valor === null || valor === undefined || !Number.isFinite(valor)) {
    return '0 %';
  }
  const redondeado = Math.round(valor * 10) / 10;
  return `${redondeado} %`;
}
