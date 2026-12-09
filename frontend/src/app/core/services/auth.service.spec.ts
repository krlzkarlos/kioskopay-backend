import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { environment } from '../../../environments/environment';
import { AuthService } from './auth.service';

describe('AuthService', () => {
  let servicio: AuthService;
  let http: HttpTestingController;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    servicio = TestBed.inject(AuthService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
    localStorage.clear();
  });

  it('inicia sesión y persiste el token y el rol', async () => {
    const respuesta = firstValueFrom(
      servicio.login({ correo: 'padre@kioscopay.pe', password: 'secreto123' }),
    );

    const peticion = http.expectOne(`${environment.apiUrl}/auth/login`);
    expect(peticion.request.method).toBe('POST');
    peticion.flush({
      token: 'jwt-de-prueba',
      tipo: 'Bearer',
      rol: 'PADRE',
      nombres: 'Ana Rojas',
      correo: 'padre@kioscopay.pe',
    });

    await respuesta;
    expect(servicio.autenticado()).toBe(true);
    expect(servicio.token()).toBe('jwt-de-prueba');
    expect(servicio.rol()).toBe('PADRE');
    expect(servicio.nombres()).toBe('Ana Rojas');
    expect(localStorage.getItem('kioscopay.sesion')).toContain('jwt-de-prueba');
  });

  it('cierra la sesión y limpia el almacenamiento', () => {
    servicio.guardarSesion({
      token: 'jwt',
      tipo: 'Bearer',
      rol: 'CAJERO',
      nombres: 'Carlos',
      correo: 'cajero@kioscopay.pe',
    });
    expect(servicio.autenticado()).toBe(true);

    servicio.cerrarSesion();
    expect(servicio.autenticado()).toBe(false);
    expect(servicio.rol()).toBeNull();
    expect(localStorage.getItem('kioscopay.sesion')).toBeNull();
  });

  it('registra un padre sin adjuntar token', async () => {
    const respuesta = firstValueFrom(
      servicio.registrar({
        nombres: 'Ana',
        apellidos: 'Rojas',
        dni: '12345678',
        correo: 'ana@kioscopay.pe',
        password: 'secreto123',
      }),
    );

    const peticion = http.expectOne(`${environment.apiUrl}/auth/registro`);
    expect(peticion.request.headers.has('Authorization')).toBe(false);
    peticion.flush({ idUsuario: 1, nombres: 'Ana', apellidos: 'Rojas', correo: 'ana@kioscopay.pe', rol: 'PADRE' });

    await respuesta;
    expect(servicio.autenticado()).toBe(false);
  });
});
