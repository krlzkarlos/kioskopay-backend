import { HttpClient, HttpContext } from '@angular/common/http';
import { computed, inject, Injectable, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { SILENT_ERROR } from '../http/error-context';
import { LoginRequest, LoginResponse, RegistroPadreRequest, Rol, Usuario } from '../models/api.models';

export interface Sesion {
  token: string;
  tipo: string;
  rol: Rol;
  nombres: string;
  correo: string;
}

const CLAVE_SESION = 'kioscopay.sesion';

function leerSesion(): Sesion | null {
  try {
    const crudo = localStorage.getItem(CLAVE_SESION);
    if (!crudo) {
      return null;
    }
    const sesion = JSON.parse(crudo) as Sesion;
    return sesion && sesion.token && sesion.rol ? sesion : null;
  } catch {
    return null;
  }
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);

  private readonly _sesion = signal<Sesion | null>(leerSesion());

  readonly sesion = this._sesion.asReadonly();
  readonly autenticado = computed(() => this._sesion() !== null);
  readonly rol = computed<Rol | null>(() => this._sesion()?.rol ?? null);
  readonly nombres = computed(() => this._sesion()?.nombres ?? '');
  readonly correo = computed(() => this._sesion()?.correo ?? '');
  readonly token = computed(() => this._sesion()?.token ?? null);

  login(request: LoginRequest): Observable<LoginResponse> {
    return this.http
      .post<LoginResponse>(`${environment.apiUrl}/auth/login`, request)
      .pipe(tap((respuesta) => this.guardarSesion(respuesta)));
  }

  registrar(request: RegistroPadreRequest): Observable<Usuario> {
    return this.http.post<Usuario>(`${environment.apiUrl}/auth/registro`, request, {
      context: new HttpContext().set(SILENT_ERROR, true),
    });
  }

  guardarSesion(respuesta: LoginResponse): void {
    const sesion: Sesion = {
      token: respuesta.token,
      tipo: respuesta.tipo || 'Bearer',
      rol: respuesta.rol,
      nombres: respuesta.nombres,
      correo: respuesta.correo,
    };
    this._sesion.set(sesion);
    try {
      localStorage.setItem(CLAVE_SESION, JSON.stringify(sesion));
    } catch {
      // Almacenamiento no disponible (modo privado): la sesión vive en memoria.
    }
  }

  cerrarSesion(): void {
    this._sesion.set(null);
    try {
      localStorage.removeItem(CLAVE_SESION);
    } catch {
      // Sin almacenamiento disponible.
    }
  }
}
