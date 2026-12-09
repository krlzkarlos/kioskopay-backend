import { HttpClient, HttpContext, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { SILENT_ERROR } from '../http/error-context';
import { HalCollection, Venta, VentaRequest } from '../models/api.models';

@Injectable({ providedIn: 'root' })
export class VentaService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/ventas`;

  listar(fecha?: string | null): Observable<Venta[]> {
    let params = new HttpParams();
    if (fecha) {
      params = params.set('fecha', fecha);
    }
    return this.http.get<Venta[] | HalCollection<Venta>>(this.url, { params }).pipe(
      map((respuesta) => {
        if (Array.isArray(respuesta)) {
          return respuesta;
        }
        const grupos = Object.values(respuesta._embedded ?? {});
        return grupos.length ? grupos[0] : [];
      }),
    );
  }

  /** El punto de venta muestra el rechazo (saldo, límite, restricción) dentro del carrito. */
  registrar(request: VentaRequest): Observable<Venta> {
    return this.http.post<Venta>(this.url, request, {
      context: new HttpContext().set(SILENT_ERROR, true),
    });
  }

  obtener(idVenta: number): Observable<Venta> {
    return this.http.get<Venta>(`${this.url}/${idVenta}`);
  }

  anular(idVenta: number): Observable<Venta> {
    return this.http.patch<Venta>(`${this.url}/${idVenta}/anular`, null);
  }
}
