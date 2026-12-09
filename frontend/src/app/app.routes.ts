import { Routes } from '@angular/router';
import { authGuard, guestGuard, roleGuard } from './core/guards/auth.guards';
import { ShellComponent } from './layout/shell/shell.component';

export const routes: Routes = [
  {
    path: 'login',
    canActivate: [guestGuard],
    loadComponent: () => import('./features/auth/login/login.component').then((m) => m.LoginComponent),
  },
  {
    path: 'registro',
    canActivate: [guestGuard],
    loadComponent: () => import('./features/auth/registro/registro.component').then((m) => m.RegistroComponent),
  },
  {
    path: '',
    canActivate: [authGuard],
    component: ShellComponent,
    children: [
      {
        path: 'padre/inicio',
        canActivate: [roleGuard('PADRE')],
        loadComponent: () => import('./features/padre/inicio/inicio.component').then((m) => m.PadreInicioComponent),
      },
      {
        path: 'padre/mis-hijos',
        canActivate: [roleGuard('PADRE')],
        loadComponent: () =>
          import('./features/padre/mis-hijos/mis-hijos.component').then((m) => m.MisHijosComponent),
      },
      {
        path: 'padre/recargar',
        canActivate: [roleGuard('PADRE')],
        loadComponent: () => import('./features/padre/recargar/recargar.component').then((m) => m.RecargarComponent),
      },
      {
        path: 'padre/limites',
        canActivate: [roleGuard('PADRE')],
        loadComponent: () => import('./features/padre/limites/limites.component').then((m) => m.LimitesComponent),
      },
      {
        path: 'padre/consumos',
        canActivate: [roleGuard('PADRE')],
        loadComponent: () => import('./features/padre/consumos/consumos.component').then((m) => m.ConsumosComponent),
      },
      {
        path: 'cajero/punto-venta',
        canActivate: [roleGuard('CAJERO')],
        loadComponent: () =>
          import('./features/cajero/punto-venta/punto-venta.component').then((m) => m.PuntoVentaComponent),
      },
      {
        path: 'catalogo/productos',
        canActivate: [roleGuard('CAJERO', 'ADMIN')],
        loadComponent: () =>
          import('./features/catalogo/productos/productos.component').then((m) => m.ProductosComponent),
      },
      {
        path: 'catalogo/categorias',
        canActivate: [roleGuard('CAJERO', 'ADMIN')],
        loadComponent: () =>
          import('./features/catalogo/categorias/categorias.component').then((m) => m.CategoriasComponent),
      },
      {
        path: 'admin/ventas-dia',
        canActivate: [roleGuard('ADMIN')],
        loadComponent: () =>
          import('./features/admin/ventas-dia/ventas-dia.component').then((m) => m.VentasDiaComponent),
      },
      {
        path: 'ventas',
        canActivate: [roleGuard('CAJERO', 'ADMIN')],
        loadComponent: () =>
          import('./features/ventas/listado-ventas.component').then((m) => m.ListadoVentasComponent),
      },
      { path: '', pathMatch: 'full', redirectTo: '/login' },
    ],
  },
  { path: '**', redirectTo: 'login' },
];
