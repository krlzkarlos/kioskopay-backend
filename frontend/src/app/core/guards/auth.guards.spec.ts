import { provideHttpClient } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, Router, RouterStateSnapshot, provideRouter } from '@angular/router';
import { beforeEach, describe, expect, it } from 'vitest';
import { authGuard, guestGuard, roleGuard } from './auth.guards';

const RUTA = {} as ActivatedRouteSnapshot;
const ESTADO = {} as RouterStateSnapshot;

const SESION_PADRE = {
  token: 'jwt',
  tipo: 'Bearer',
  rol: 'PADRE',
  nombres: 'Ana',
  correo: 'ana@kioscopay.pe',
};

const SESION_CAJERO = {
  ...SESION_PADRE,
  rol: 'CAJERO',
  correo: 'cajero@kioscopay.pe',
};

describe('guards de autenticación y roles', () => {
  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideRouter([{ path: 'login', children: [] }, { path: 'padre/inicio', children: [] }]), provideHttpClient()],
    });
  });

  it('authGuard permite el acceso con sesión', () => {
    localStorage.setItem('kioscopay.sesion', JSON.stringify(SESION_PADRE));
    const resultado = TestBed.runInInjectionContext(() => authGuard(RUTA, ESTADO));
    expect(resultado).toBe(true);
  });

  it('authGuard redirige al login sin sesión', () => {
    const resultado = TestBed.runInInjectionContext(() => authGuard(RUTA, ESTADO));
    const router = TestBed.inject(Router);
    expect(resultado).toBeInstanceOf(Object);
    expect(router.serializeUrl(resultado as never)).toContain('/login');
  });

  it('roleGuard permite el rol correcto', () => {
    localStorage.setItem('kioscopay.sesion', JSON.stringify(SESION_PADRE));
    const resultado = TestBed.runInInjectionContext(() => roleGuard('PADRE')(RUTA, ESTADO));
    expect(resultado).toBe(true);
  });

  it('roleGuard redirige al inicio del rol cuando no tiene permiso', () => {
    localStorage.setItem('kioscopay.sesion', JSON.stringify(SESION_CAJERO));
    const router = TestBed.inject(Router);
    const resultado = TestBed.runInInjectionContext(() => roleGuard('PADRE')(RUTA, ESTADO));
    expect(router.serializeUrl(resultado as never)).toContain('/cajero/punto-venta');
  });

  it('guestGuard deja pasar al login sin sesión', () => {
    const resultado = TestBed.runInInjectionContext(() => guestGuard(RUTA, ESTADO));
    expect(resultado).toBe(true);
  });

  it('guestGuard expulsa al usuario autenticado hacia el inicio de su rol', () => {
    localStorage.setItem('kioscopay.sesion', JSON.stringify(SESION_PADRE));
    const router = TestBed.inject(Router);
    const resultado = TestBed.runInInjectionContext(() => guestGuard(RUTA, ESTADO));
    expect(router.serializeUrl(resultado as never)).toContain('/padre/inicio');
  });
});
