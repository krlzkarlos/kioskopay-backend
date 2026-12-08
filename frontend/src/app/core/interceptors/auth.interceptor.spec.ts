import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { environment } from '../../../environments/environment';
import { authInterceptor } from './auth.interceptor';

const SESION = {
  token: 'jwt-de-prueba',
  tipo: 'Bearer',
  rol: 'PADRE',
  nombres: 'Ana Rojas',
  correo: 'ana@kioscopay.pe',
};

describe('authInterceptor', () => {
  let http: HttpClient;
  let controlador: HttpTestingController;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    http = TestBed.inject(HttpClient);
    controlador = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    controlador.verify();
    localStorage.clear();
  });

  it('agrega el encabezado Bearer a las peticiones privadas', () => {
    localStorage.setItem('kioscopay.sesion', JSON.stringify(SESION));

    http.get(`${environment.apiUrl}/alumnos`).subscribe();

    const peticion = controlador.expectOne(`${environment.apiUrl}/alumnos`);
    expect(peticion.request.headers.get('Authorization')).toBe('Bearer jwt-de-prueba');
    peticion.flush({ _embedded: {} });
  });

  it('no agrega el encabezado en login ni registro', () => {
    localStorage.setItem('kioscopay.sesion', JSON.stringify(SESION));

    http.post(`${environment.apiUrl}/auth/login`, { correo: 'a@b.pe', password: 'x' }).subscribe();

    const peticion = controlador.expectOne(`${environment.apiUrl}/auth/login`);
    expect(peticion.request.headers.has('Authorization')).toBe(false);
    peticion.flush({});
  });

  it('no agrega el encabezado si no hay sesión', () => {
    http.get(`${environment.apiUrl}/productos`).subscribe();

    const peticion = controlador.expectOne(`${environment.apiUrl}/productos`);
    expect(peticion.request.headers.has('Authorization')).toBe(false);
    peticion.flush({ content: [], page: { size: 10, number: 0, totalElements: 0, totalPages: 0 } });
  });
});
