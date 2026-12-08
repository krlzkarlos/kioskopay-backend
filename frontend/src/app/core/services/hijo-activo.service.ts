import { computed, inject, Injectable, signal } from '@angular/core';
import { Alumno } from '../models/api.models';
import { AlumnoService } from './alumno.service';

const CLAVE_HIJO = 'kioscopay.hijoActivo';

function leerId(): number | null {
  try {
    const valor = localStorage.getItem(CLAVE_HIJO);
    const id = valor ? Number(valor) : Number.NaN;
    return Number.isFinite(id) ? id : null;
  } catch {
    return null;
  }
}

/** Mantiene la lista de hijos del padre y el hijo seleccionado en toda la aplicación. */
@Injectable({ providedIn: 'root' })
export class HijoActivoService {
  private readonly alumnoService = inject(AlumnoService);

  private readonly _hijos = signal<Alumno[]>([]);
  private readonly _idSeleccionado = signal<number | null>(leerId());
  private readonly _cargando = signal(false);

  readonly hijos = this._hijos.asReadonly();
  readonly cargando = this._cargando.asReadonly();
  readonly idSeleccionado = this._idSeleccionado.asReadonly();
  readonly hijoActivo = computed<Alumno | null>(() => {
    const hijos = this._hijos();
    return hijos.find((hijo) => hijo.idAlumno === this._idSeleccionado()) ?? hijos[0] ?? null;
  });

  cargar(): void {
    if (this._cargando()) {
      return;
    }
    this._cargando.set(true);
    this.alumnoService.listar().subscribe({
      next: (hijos) => {
        this._hijos.set(hijos);
        const actual = this._idSeleccionado();
        const existe = hijos.some((hijo) => hijo.idAlumno === actual);
        if (!existe && hijos.length) {
          this.seleccionar(hijos[0].idAlumno);
        }
        if (!hijos.length) {
          this._idSeleccionado.set(null);
        }
        this._cargando.set(false);
      },
      error: () => this._cargando.set(false),
    });
  }

  seleccionar(idAlumno: number): void {
    this._idSeleccionado.set(idAlumno);
    try {
      localStorage.setItem(CLAVE_HIJO, String(idAlumno));
    } catch {
      // Sin almacenamiento disponible.
    }
  }
}
