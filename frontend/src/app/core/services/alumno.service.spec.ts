import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { environment } from '../../../environments/environment';
import { AlumnoService } from './alumno.service';

describe('AlumnoService', () => {
  let servicio: AlumnoService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    servicio = TestBed.inject(AlumnoService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('lee los hijos desde _embedded sin depender de la clave', async () => {
    const respuesta = firstValueFrom(servicio.listar());

    const peticion = http.expectOne(`${environment.apiUrl}/alumnos`);
    peticion.flush({
      _embedded: {
        alumnoResponseList: [
          { idAlumno: 1, codigoAlumno: 'AL-2026-0001', nombres: 'Luis', apellidos: 'Rojas' },
          { idAlumno: 2, codigoAlumno: 'AL-2026-0002', nombres: 'Ana', apellidos: 'Rojas' },
        ],
      },
      _links: { self: { href: 'http://localhost/api/alumnos' } },
    });

    const hijos = await respuesta;
    expect(hijos).toHaveLength(2);
    expect(hijos[0].codigoAlumno).toBe('AL-2026-0001');
  });

  it('registra un hijo con POST', async () => {
    const respuesta = firstValueFrom(
      servicio.registrar({ nombres: 'Luis', apellidos: 'Rojas', grado: '3°', seccion: 'A' }),
    );

    const peticion = http.expectOne(`${environment.apiUrl}/alumnos`);
    expect(peticion.request.method).toBe('POST');
    expect(peticion.request.body).toEqual({
      nombres: 'Luis',
      apellidos: 'Rojas',
      grado: '3°',
      seccion: 'A',
    });
    peticion.flush({ idAlumno: 3, codigoAlumno: 'AL-2026-0003', nombres: 'Luis', apellidos: 'Rojas' });

    await respuesta;
  });
});
