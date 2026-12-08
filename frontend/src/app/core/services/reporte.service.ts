import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ReporteConsumo, ReporteVentasDia } from '../models/api.models';

@Injectable({ providedIn: 'root' })
export class ReporteService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/reportes`;

  consumos(idAlumno: number, desde: string, hasta: string): Observable<ReporteConsumo> {
    const params = new HttpParams().set('idAlumno', idAlumno).set('desde', desde).set('hasta', hasta);
    return this.http.get<ReporteConsumo>(`${this.url}/consumos`, { params });
  }

  ventasDelDia(fecha?: string | null): Observable<ReporteVentasDia> {
    let params = new HttpParams();
    if (fecha) {
      params = params.set('fecha', fecha);
    }
    return this.http.get<ReporteVentasDia>(`${this.url}/ventas-dia`, { params });
  }
}
