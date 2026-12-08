import { HttpErrorResponse } from '@angular/common/http';
import { ApiErrorBody } from '../models/api.models';

export interface ErrorApi {
  estado: number;
  mensaje: string;
  detalles: Record<string, string>;
  esRed: boolean;
}

const POR_DEFECTO = 'No se pudo completar la operación. Inténtalo nuevamente.';

/** Normaliza cualquier error HTTP del backend a un objeto estable para la UI. */
export function extraerError(error: unknown): ErrorApi {
  if (error instanceof HttpErrorResponse) {
    const cuerpo = (error.error ?? {}) as ApiErrorBody;
    if (error.status === 0) {
      return {
        estado: 0,
        mensaje: 'No se pudo conectar con el servidor. Verifica tu conexión o que el backend esté en línea.',
        detalles: {},
        esRed: true,
      };
    }
    return {
      estado: error.status,
      mensaje: cuerpo.mensaje || error.message || POR_DEFECTO,
      detalles: cuerpo.detalles ?? {},
      esRed: false,
    };
  }
  return {
    estado: 0,
    mensaje: error instanceof Error ? error.message : POR_DEFECTO,
    detalles: {},
    esRed: false,
  };
}

/** Indica si el error corresponde a una venta rechazada (saldo, límite, restricción, stock). */
export function esRechazoDeNegocio(error: unknown): boolean {
  return error instanceof HttpErrorResponse && error.status === 422;
}
