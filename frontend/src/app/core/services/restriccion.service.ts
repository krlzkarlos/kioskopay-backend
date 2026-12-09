import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Restriccion, RestriccionRequest } from '../models/api.models';

@Injectable({ providedIn: 'root' })
export class RestriccionService {
  private readonly http = inject(HttpClient);

  private url(idAlumno: number): string {
    return `${environment.apiUrl}/alumnos/${idAlumno}/restricciones`;
  }

  listar(idAlumno: number): Observable<Restriccion[]> {
    return this.http.get<Restriccion[]>(this.url(idAlumno));
  }

  crear(idAlumno: number, request: RestriccionRequest): Observable<Restriccion> {
    return this.http.post<Restriccion>(this.url(idAlumno), request);
  }

  eliminar(idAlumno: number, idRestriccion: number): Observable<void> {
    return this.http.delete<void>(`${this.url(idAlumno)}/${idRestriccion}`);
  }
}
