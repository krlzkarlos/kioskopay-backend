import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { PageResponse, Producto, ProductoRequest } from '../models/api.models';

@Injectable({ providedIn: 'root' })
export class ProductoService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/productos`;

  buscar(nombre: string | null, page = 0, size = 10): Observable<PageResponse<Producto>> {
    let params = new HttpParams().set('page', page).set('size', size).set('sort', 'nombre,asc');
    if (nombre && nombre.trim()) {
      params = params.set('nombre', nombre.trim());
    }
    return this.http.get<PageResponse<Producto>>(this.url, { params });
  }

  listarTodos(): Observable<PageResponse<Producto>> {
    return this.buscar(null, 0, 200);
  }

  obtener(idProducto: number): Observable<Producto> {
    return this.http.get<Producto>(`${this.url}/${idProducto}`);
  }

  crear(request: ProductoRequest): Observable<Producto> {
    return this.http.post<Producto>(this.url, request);
  }

  actualizar(idProducto: number, request: ProductoRequest): Observable<Producto> {
    return this.http.put<Producto>(`${this.url}/${idProducto}`, request);
  }

  desactivar(idProducto: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${idProducto}`);
  }
}
