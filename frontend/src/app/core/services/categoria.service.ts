import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Categoria, CategoriaRequest } from '../models/api.models';

@Injectable({ providedIn: 'root' })
export class CategoriaService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/categorias`;

  listar(): Observable<Categoria[]> {
    return this.http.get<Categoria[]>(this.url);
  }

  crear(request: CategoriaRequest): Observable<Categoria> {
    return this.http.post<Categoria>(this.url, request);
  }

  actualizar(idCategoria: number, request: CategoriaRequest): Observable<Categoria> {
    return this.http.put<Categoria>(`${this.url}/${idCategoria}`, request);
  }

  desactivar(idCategoria: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${idCategoria}`);
  }
}
