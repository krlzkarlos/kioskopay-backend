import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { SILENT_ERROR } from '../http/error-context';
import { AuthService } from '../services/auth.service';
import { ToastService } from '../services/toast.service';
import { extraerError } from '../utils/error';

/** Traduce los errores del backend a mensajes globales y cierra la sesión ante un 401. */
export const errorInterceptor: HttpInterceptorFn = (peticion, siguiente) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const toast = inject(ToastService);

  return siguiente(peticion).pipe(
    catchError((error: unknown) => {
      if (!(error instanceof HttpErrorResponse)) {
        return throwError(() => error);
      }

      const esLogin = /\/auth\/login(\/)?$/.test(peticion.url);
      const silencioso = peticion.context.get(SILENT_ERROR);
      const detalle = extraerError(error);

      if (error.status === 401) {
        if (esLogin) {
          return throwError(() => error);
        }
        if (auth.autenticado()) {
          auth.cerrarSesion();
          toast.warning('Tu sesión expiró. Vuelve a iniciar sesión.', 'Sesión finalizada');
        }
        void router.navigate(['/login']);
        return throwError(() => error);
      }

      if (silencioso) {
        return throwError(() => error);
      }

      if (error.status === 403) {
        toast.error('No tienes permisos para realizar esta acción.', 'Acceso denegado');
      } else if (error.status === 400) {
        // Los errores de validación se muestran junto a cada campo del formulario.
        if (!Object.keys(detalle.detalles).length) {
          toast.error(detalle.mensaje, 'Revisa los datos');
        }
      } else if (error.status === 409) {
        toast.warning(detalle.mensaje, 'Registro duplicado');
      } else if (error.status === 422) {
        toast.error(detalle.mensaje, 'Operación rechazada');
      } else if (error.status === 404) {
        toast.error(detalle.mensaje, 'No encontrado');
      } else if (error.status >= 500) {
        toast.error(detalle.mensaje, 'Error del servidor');
      } else {
        toast.error(detalle.mensaje);
      }

      return throwError(() => error);
    }),
  );
};
