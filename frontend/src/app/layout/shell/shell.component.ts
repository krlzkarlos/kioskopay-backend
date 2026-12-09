import { ChangeDetectionStrategy, Component, computed, inject, OnInit, signal } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { toSignal } from '@angular/core/rxjs-interop';
import { filter, map } from 'rxjs/operators';
import { Rol } from '../../core/models/api.models';
import { AuthService } from '../../core/services/auth.service';
import { HijoActivoService } from '../../core/services/hijo-activo.service';
import { descripcionRol, iniciales } from '../../core/utils/format';
import { IconComponent } from '../../shared/icon/icon.component';

interface ItemNav {
  etiqueta: string;
  ruta: string;
  icono: string;
}

interface GrupoNav {
  titulo: string;
  items: ItemNav[];
}

const MENUS: Record<Rol, GrupoNav[]> = {
  PADRE: [
    {
      titulo: 'Principal',
      items: [
        { etiqueta: 'Inicio', ruta: '/padre/inicio', icono: 'home' },
        { etiqueta: 'Mis hijos', ruta: '/padre/mis-hijos', icono: 'users' },
      ],
    },
    {
      titulo: 'Billetera',
      items: [
        { etiqueta: 'Recargar saldo', ruta: '/padre/recargar', icono: 'wallet' },
        { etiqueta: 'Límites y restricciones', ruta: '/padre/limites', icono: 'shield' },
        { etiqueta: 'Consumos', ruta: '/padre/consumos', icono: 'chart' },
      ],
    },
  ],
  CAJERO: [
    {
      titulo: 'Operación',
      items: [
        { etiqueta: 'Punto de venta', ruta: '/cajero/punto-venta', icono: 'cart' },
        { etiqueta: 'Listado de ventas', ruta: '/ventas', icono: 'receipt' },
      ],
    },
    {
      titulo: 'Catálogo',
      items: [
        { etiqueta: 'Productos', ruta: '/catalogo/productos', icono: 'box' },
        { etiqueta: 'Categorías', ruta: '/catalogo/categorias', icono: 'tags' },
      ],
    },
  ],
  ADMIN: [
    {
      titulo: 'Análisis',
      items: [
        { etiqueta: 'Ventas del día', ruta: '/admin/ventas-dia', icono: 'chart' },
        { etiqueta: 'Listado de ventas', ruta: '/ventas', icono: 'receipt' },
      ],
    },
    {
      titulo: 'Catálogo',
      items: [
        { etiqueta: 'Productos', ruta: '/catalogo/productos', icono: 'box' },
        { etiqueta: 'Categorías', ruta: '/catalogo/categorias', icono: 'tags' },
      ],
    },
  ],
};

@Component({
  selector: 'app-shell',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, IconComponent],
  templateUrl: './shell.component.html',
  styleUrl: './shell.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ShellComponent implements OnInit {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  protected readonly hijosStore = inject(HijoActivoService);

  protected readonly menuAbierto = signal(false);

  private readonly url = toSignal(
    this.router.events.pipe(
      filter((evento): evento is NavigationEnd => evento instanceof NavigationEnd),
      map((evento) => evento.urlAfterRedirects),
    ),
    { initialValue: this.router.url },
  );

  protected readonly rol = this.auth.rol;
  protected readonly nombres = this.auth.nombres;
  protected readonly esPadre = computed(() => this.rol() === 'PADRE');
  protected readonly rolDescripcion = computed(() => descripcionRol(this.rol()));
  protected readonly inicialesUsuario = computed(() => iniciales(this.nombres()));

  protected readonly grupos = computed<GrupoNav[]>(() => {
    const rol = this.rol();
    return rol ? MENUS[rol] : [];
  });

  private readonly items = computed<ItemNav[]>(() => this.grupos().flatMap((grupo) => grupo.items));

  protected readonly tituloActual = computed(() => {
    const ruta = this.url().split('?')[0];
    return this.items().find((item) => ruta.startsWith(item.ruta))?.etiqueta ?? 'KioscoPay';
  });

  protected readonly hijos = this.hijosStore.hijos;
  protected readonly hijoActivo = this.hijosStore.hijoActivo;
  protected readonly inicialesHijo = computed(() => {
    const hijo = this.hijoActivo();
    return hijo ? iniciales(hijo.nombres, hijo.apellidos) : '';
  });

  ngOnInit(): void {
    if (this.esPadre()) {
      this.hijosStore.cargar();
    }
  }

  protected alternarMenu(): void {
    this.menuAbierto.update((abierto) => !abierto);
  }

  protected cerrarMenu(): void {
    this.menuAbierto.set(false);
  }

  protected cambiarHijo(evento: Event): void {
    const valor = Number((evento.target as HTMLSelectElement).value);
    if (Number.isFinite(valor) && valor > 0) {
      this.hijosStore.seleccionar(valor);
    }
  }

  protected salir(): void {
    this.auth.cerrarSesion();
    void this.router.navigate(['/login']);
  }
}
