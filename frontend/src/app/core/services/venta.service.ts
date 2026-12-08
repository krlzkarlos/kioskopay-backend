import { HttpClient, HttpContext } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { SILENT_ERROR } from '../http/error-context';
import { Venta, VentaRequest } from '../models/api.models';

@Injectable({ providedIn: 'root' })
export class VentaService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/ventas`;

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
