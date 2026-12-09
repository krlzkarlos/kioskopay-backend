import { Injectable, signal } from '@angular/core';

export type ToastTipo = 'success' | 'error' | 'warning' | 'info';

export interface Toast {
  id: number;
  tipo: ToastTipo;
  titulo: string;
  mensaje: string;
}

let contador = 0;

@Injectable({ providedIn: 'root' })
export class ToastService {
  private readonly _toasts = signal<Toast[]>([]);
  readonly toasts = this._toasts.asReadonly();

  private readonly titulos: Record<ToastTipo, string> = {
    success: 'Listo',
    error: 'Ocurrió un error',
    warning: 'Atención',
    info: 'Información',
  };

  mostrar(tipo: ToastTipo, mensaje: string, titulo?: string): number {
    const id = ++contador;
    const toast: Toast = {
      id,
      tipo,
      titulo: titulo ?? this.titulos[tipo],
      mensaje,
    };
    this._toasts.update((actuales) => [...actuales.slice(-3), toast]);
    setTimeout(() => this.cerrar(id), tipo === 'error' ? 6500 : 4200);
    return id;
  }

  success(mensaje: string, titulo?: string): number {
    return this.mostrar('success', mensaje, titulo);
  }

  error(mensaje: string, titulo?: string): number {
    return this.mostrar('error', mensaje, titulo);
  }

  warning(mensaje: string, titulo?: string): number {
    return this.mostrar('warning', mensaje, titulo);
  }

  info(mensaje: string, titulo?: string): number {
    return this.mostrar('info', mensaje, titulo);
  }

  cerrar(id: number): void {
    this._toasts.update((actuales) => actuales.filter((toast) => toast.id !== id));
  }
}
