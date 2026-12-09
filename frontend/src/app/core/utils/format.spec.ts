import { describe, expect, it } from 'vitest';
import { descripcionRol, fecha, fechaHora, iniciales, porcentaje, rutaInicio, soles } from './format';

describe('formato de datos', () => {
  it('formatea montos en soles', () => {
    expect(soles(1234.5)).toBe('S/ 1,234.50');
    expect(soles(0)).toBe('S/ 0.00');
    expect(soles(null)).toBe('S/ 0.00');
    expect(soles('12.3')).toBe('S/ 12.30');
    expect(soles(Number.NaN)).toBe('S/ 0.00');
  });

  it('formatea fechas ISO a dd/MM/yyyy', () => {
    expect(fecha('2026-12-08')).toBe('08/12/2026');
    expect(fechaHora('2026-12-08T14:35:20')).toBe('08/12/2026 14:35');
    expect(fecha(null)).toBe('—');
  });

  it('calcula iniciales', () => {
    expect(iniciales('Ana María', 'Rojas')).toBe('AR');
    expect(iniciales('Ana María')).toBe('AM');
    expect(iniciales('')).toBe('KP');
  });

  it('describe roles y rutas de inicio', () => {
    expect(descripcionRol('PADRE')).toBe('Padre de familia');
    expect(descripcionRol('CAJERO')).toBe('Cajero');
    expect(descripcionRol('ADMIN')).toBe('Administrador');
    expect(rutaInicio('PADRE')).toBe('/padre/inicio');
    expect(rutaInicio('CAJERO')).toBe('/cajero/punto-venta');
    expect(rutaInicio('ADMIN')).toBe('/admin/ventas-dia');
    expect(rutaInicio(null)).toBe('/login');
  });

  it('formatea porcentajes con un decimal', () => {
    expect(porcentaje(62.456)).toBe('62.5 %');
    expect(porcentaje(null)).toBe('0 %');
  });
});
