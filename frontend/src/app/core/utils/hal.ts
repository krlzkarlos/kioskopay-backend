import { HalCollection } from '../models/api.models';

/** Spring HATEOAS puede cambiar el nombre de la clave dentro de _embedded. */
export function halList<T>(respuesta: HalCollection<T> | T[] | null | undefined): T[] {
  if (!respuesta) {
    return [];
  }
  if (Array.isArray(respuesta)) {
    return respuesta;
  }
  const embedded = respuesta['_embedded'];
  if (!embedded) {
    return [];
  }
  const primeraLista = Object.values(embedded).find((valor): valor is T[] => Array.isArray(valor));
  return primeraLista ?? [];
}

/** Extrae el id de un enlace HATEOAS terminado en /recurso/{id}. */
export function idDesdeHref(href: string | undefined | null): number | null {
  if (!href) {
    return null;
  }
  const limpio = href.split('?')[0].replace(/\/+$/, '');
  const ultimo = limpio.substring(limpio.lastIndexOf('/') + 1);
  const id = Number(ultimo);
  return Number.isFinite(id) ? id : null;
}
