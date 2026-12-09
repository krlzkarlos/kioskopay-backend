# KioscoPay · Frontend

Aplicación web para el kiosco escolar **KioscoPay** (billetera prepago con control parental), desarrollada en **Angular 22 + TypeScript** con un sistema de diseño propio en **SCSS** (sin Angular Material), siguiendo los mockups y el trabajo parcial de IS303.

## Requisitos

- Node.js 20.19+ / 22.12+ / 24+ (probado con Node 26)
- Backend KioscoPay en ejecución (por defecto `http://192.168.1.6:8080`)

## Configuración del API

La URL del backend se define en:

- `src/environments/environment.ts` → desarrollo (`http://192.168.1.6:8080/api`)
- `src/environments/environment.prod.ts` → producción (se usa con `ng build` por los `fileReplacements` de `angular.json`)

## Ejecutar en desarrollo

```bash
npm install
npm start          # ng serve en http://localhost:4200
```

## Pruebas y compilación

```bash
npm test -- --watch=false   # Vitest (28 pruebas)
npm run build               # build de producción
```

## Roles y pantallas

| Rol | Rutas | Pantallas |
| --- | --- | --- |
| PADRE | `/padre/...` | Inicio, Mis hijos, Recargar saldo, Límites y restricciones, Consumos |
| CAJERO | `/cajero/punto-venta`, `/catalogo/...` | Punto de venta (cobro y anulación), Productos, Categorías |
| ADMIN | `/admin/ventas-dia`, `/catalogo/...` | Ventas del día, Productos, Categorías |

- Login: `/login` · Registro de padres: `/registro`
- Las rutas están protegidas por `authGuard` y `roleGuard`; cada rol es redirigido a su inicio.
- El token JWT se adjunta automáticamente con `authInterceptor` (cabecera `Authorization: Bearer`).
- Los errores del backend (`{mensaje, detalles}`) se muestran en formularios y notificaciones globales (409, 422, 500, etc.).
- En el punto de venta, el botón **Anular venta** solo aparece si el backend expone el enlace HATEOAS `anular` (venta `PAGADA` del mismo día).

## Estructura

```
src/app/
  core/        modelos, servicios de API, interceptores, guards y utilidades
  layout/      shell con sidebar, topbar y selector de hijo
  shared/      iconos SVG, modal, confirmaciones, paginador, toasts, etc.
  features/    auth, padre, cajero, catalogo, admin
src/styles.scss  sistema de diseño global (botones, formularios, tablas, tarjetas, POS, impresión)
```

## Notas

- La exportación de reportes usa impresión del navegador (`window.print()`), con estilos `@media print`.
- Las recargas se consideran rechazadas cuando el medio de pago contiene «RECHAZ» (comportamiento del backend para pruebas).
- Los listados de productos usan paginación del backend; los hijos, billeteras y restricciones usan HAL (`_embedded`).
