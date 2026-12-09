import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Billetera, LimiteRequest, Movimiento, PageResponse, RecargaRequest } from '../models/api.models';

@Injectable({ providedIn: 'root' })
export class BilleteraService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/billeteras`;

  obtener(idBilletera: number): Observable<Billetera> {
    return this.http.get<Billetera>(`${this.url}/${idBilletera}`);
  }

  recargar(idBilletera: number, request: RecargaRequest): Observable<Billetera> {
    return this.http.post<Billetera>(`${this.url}/${idBilletera}/recargas`, request);
  }

  movimientos(idBilletera: number, page = 0, size = 10): Observable<PageResponse<Movimiento>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageResponse<Movimiento>>(`${this.url}/${idBilletera}/movimientos`, { params });
  }

  actualizarLimite(idBilletera: number, limiteDiario: number): Observable<Billetera> {
    const request: LimiteRequest = { limiteDiario };
    return this.http.put<Billetera>(`${this.url}/${idBilletera}/limite`, request);
  }
}
