import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { Alumno, AlumnoRequest, HalCollection } from '../models/api.models';
import { halList } from '../utils/hal';

@Injectable({ providedIn: 'root' })
export class AlumnoService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/alumnos`;

  listar(): Observable<Alumno[]> {
    return this.http
      .get<HalCollection<Alumno>>(this.url)
      .pipe(map((respuesta) => halList(respuesta)));
  }

  obtener(idAlumno: number): Observable<Alumno> {
    return this.http.get<Alumno>(`${this.url}/${idAlumno}`);
  }

  registrar(request: AlumnoRequest): Observable<Alumno> {
    return this.http.post<Alumno>(this.url, request);
  }
}
