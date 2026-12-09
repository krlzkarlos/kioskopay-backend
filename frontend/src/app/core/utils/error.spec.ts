import { HttpErrorResponse } from '@angular/common/http';
import { describe, expect, it } from 'vitest';
import { esRechazoDeNegocio, extraerError } from './error';

describe('normalización de errores del backend', () => {
  it('extrae mensaje, estado y detalles del cuerpo del backend', () => {
    const error = new HttpErrorResponse({
      status: 400,
      error: {
        fecha: '2026-12-08T10:00:00',
        estado: 400,
        error: 'Solicitud inválida',
        mensaje: 'Hay errores en el formulario',
        ruta: '/api/alumnos',
        detalles: { nombres: 'Los nombres son obligatorios' },
      },
    });

    const resultado = extraerError(error);
    expect(resultado.estado).toBe(400);
    expect(resultado.mensaje).toBe('Hay errores en el formulario');
    expect(resultado.detalles['nombres']).toBe('Los nombres son obligatorios');
    expect(resultado.esRed).toBe(false);
  });

  it('traduce la caída de red a un mensaje entendible', () => {
    const error = new HttpErrorResponse({ status: 0 });
    const resultado = extraerError(error);
    expect(resultado.estado).toBe(0);
    expect(resultado.esRed).toBe(true);
    expect(resultado.mensaje).toContain('No se pudo conectar');
  });

  it('usa un mensaje por defecto para errores desconocidos', () => {
    expect(extraerError(new Error('fallo')).mensaje).toBe('fallo');
    expect(extraerError(null).mensaje).toContain('No se pudo completar');
  });

  it('detecta los rechazos de negocio 422', () => {
    expect(esRechazoDeNegocio(new HttpErrorResponse({ status: 422 }))).toBe(true);
    expect(esRechazoDeNegocio(new HttpErrorResponse({ status: 500 }))).toBe(false);
    expect(esRechazoDeNegocio(new Error('x'))).toBe(false);
  });
});
