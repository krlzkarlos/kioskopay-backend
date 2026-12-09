import { Injectable, signal } from '@angular/core';

export interface OpcionesConfirmacion {
  titulo: string;
  mensaje: string;
  confirmar?: string;
  cancelar?: string;
  peligro?: boolean;
}

interface EstadoConfirmacion extends OpcionesConfirmacion {
  abierto: boolean;
}

@Injectable({ providedIn: 'root' })
export class ConfirmService {
  readonly estado = signal<EstadoConfirmacion | null>(null);

  private resolver: ((valor: boolean) => void) | null = null;

  confirmar(opciones: OpcionesConfirmacion): Promise<boolean> {
    this.resolver?.(false);
    return new Promise<boolean>((resolver) => {
      this.resolver = resolver;
      this.estado.set({ ...opciones, abierto: true });
    });
  }

  responder(valor: boolean): void {
    this.resolver?.(valor);
    this.resolver = null;
    this.estado.set(null);
  }
}
