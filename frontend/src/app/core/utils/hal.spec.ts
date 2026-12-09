import { describe, expect, it } from 'vitest';
import { halList, idDesdeHref } from './hal';

describe('utilidades HAL', () => {
  it('extrae la lista sin depender del nombre de la clave de _embedded', () => {
    const respuesta = {
      _embedded: { alumnoResponseList: [{ idAlumno: 1 }, { idAlumno: 2 }] },
    };
    expect(halList<{ idAlumno: number }>(respuesta)).toHaveLength(2);
  });

  it('devuelve un arreglo vacío cuando no hay _embedded', () => {
    expect(halList(null)).toEqual([]);
    expect(halList({})).toEqual([]);
    expect(halList({ _embedded: { otraClave: [{ id: 1 }] } })).toHaveLength(1);
  });

  it('acepta arreglos simples', () => {
    expect(halList([1, 2, 3])).toEqual([1, 2, 3]);
  });

  it('obtiene el id desde un enlace HATEOAS', () => {
    expect(idDesdeHref('http://localhost:8080/api/ventas/15')).toBe(15);
    expect(idDesdeHref('http://localhost:8080/api/ventas/15/')).toBe(15);
    expect(idDesdeHref('http://localhost:8080/api/ventas/15?x=1')).toBe(15);
    expect(idDesdeHref(null)).toBeNull();
    expect(idDesdeHref('http://localhost:8080/api/ventas')).toBeNull();
  });
});
