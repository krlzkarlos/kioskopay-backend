import { ChangeDetectionStrategy, Component, computed, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { debounceTime, distinctUntilChanged } from 'rxjs/operators';
import { Categoria, ItemCarrito, Producto, Venta } from '../../../core/models/api.models';
import { CategoriaService } from '../../../core/services/categoria.service';
import { ProductoService } from '../../../core/services/producto.service';
import { ToastService } from '../../../core/services/toast.service';
import { VentaService } from '../../../core/services/venta.service';
import { extraerError } from '../../../core/utils/error';
import { fechaHora, soles } from '../../../core/utils/format';
import { ConfirmService } from '../../../shared/confirm/confirm.service';
import { EmptyStateComponent } from '../../../shared/empty-state/empty-state.component';
import { FieldErrorComponent } from '../../../shared/field-error/field-error.component';
import { IconComponent } from '../../../shared/icon/icon.component';
import { ModalComponent } from '../../../shared/modal/modal.component';

@Component({
  selector: 'app-punto-venta',
  imports: [
    ReactiveFormsModule,
    IconComponent,
    EmptyStateComponent,
    ModalComponent,
    FieldErrorComponent,
  ],
  templateUrl: './punto-venta.component.html',
  styles: `
    .cart-alumno {
      padding: 14px 18px;
      border-bottom: 1px solid var(--border);
      background: var(--surface-soft);
    }
    .receipt-estado {
      display: flex;
      align-items: center;
      gap: 8px;
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PuntoVentaComponent implements OnInit {
  private readonly productoService = inject(ProductoService);
  private readonly categoriaService = inject(CategoriaService);
  private readonly ventaService = inject(VentaService);
  private readonly toast = inject(ToastService);
  private readonly confirm = inject(ConfirmService);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly productos = signal<Producto[]>([]);
  protected readonly categorias = signal<Categoria[]>([]);
  protected readonly carrito = signal<ItemCarrito[]>([]);
  protected readonly cargando = signal(false);
  protected readonly enviando = signal(false);
  protected readonly errorVenta = signal<string | null>(null);
  protected readonly filtroCategoria = signal<number | null>(null);
  protected readonly venta = signal<Venta | null>(null);
  protected readonly reciboAbierto = signal(false);

  protected readonly soles = soles;
  protected readonly fechaHora = fechaHora;

  protected readonly busqueda = new FormControl('', { nonNullable: true });

  protected readonly codigoAlumno = new FormControl('', {
    nonNullable: true,
    validators: [Validators.required],
  });

  protected readonly productosFiltrados = computed(() => {
    const categoria = this.filtroCategoria();
    const productos = this.productos();
    return categoria ? productos.filter((producto) => producto.idCategoria === categoria) : productos;
  });

  protected readonly total = computed(() =>
    this.carrito().reduce((suma, item) => suma + Number(item.producto.precio) * item.cantidad, 0),
  );

  protected readonly cantidadItems = computed(() =>
    this.carrito().reduce((suma, item) => suma + item.cantidad, 0),
  );

  protected readonly puedeCobrar = computed(
    () => this.carrito().length > 0 && this.codigoAlumno.value.trim().length > 0 && !this.enviando(),
  );

  protected readonly puedeAnular = computed(() => Boolean(this.venta()?._links?.['anular']));

  ngOnInit(): void {
    this.cargarProductos();
    this.cargarCategorias();

    this.busqueda.valueChanges
      .pipe(debounceTime(320), distinctUntilChanged(), takeUntilDestroyed(this.destroyRef))
      .subscribe(() => this.cargarProductos());
  }

  protected cargarProductos(): void {
    this.cargando.set(true);
    this.productoService.buscar(this.busqueda.value, 0, 200).subscribe({
      next: (respuesta) => {
        this.productos.set(respuesta.content ?? []);
        this.cargando.set(false);
      },
      error: () => {
        this.productos.set([]);
        this.cargando.set(false);
      },
    });
  }

  protected filtrarCategoria(idCategoria: number | null): void {
    this.filtroCategoria.set(idCategoria);
  }

  protected agregar(producto: Producto): void {
    if (producto.stock <= 0) {
      this.toast.warning(`«${producto.nombre}» no tiene stock disponible.`);
      return;
    }
    this.errorVenta.set(null);
    this.carrito.update((items) => {
      const existente = items.find((item) => item.producto.idProducto === producto.idProducto);
      if (!existente) {
        return [...items, { producto, cantidad: 1 }];
      }
      if (existente.cantidad >= producto.stock) {
        this.toast.warning(`Solo hay ${producto.stock} unidades de «${producto.nombre}».`);
        return items;
      }
      return items.map((item) =>
        item.producto.idProducto === producto.idProducto ? { ...item, cantidad: item.cantidad + 1 } : item,
      );
    });
  }

  protected cambiarCantidad(idProducto: number, delta: number): void {
    this.carrito.update((items) =>
      items
        .map((item) => {
          if (item.producto.idProducto !== idProducto) {
            return item;
          }
          const nueva = Math.min(item.cantidad + delta, item.producto.stock);
          return { ...item, cantidad: nueva };
        })
        .filter((item) => item.cantidad > 0),
    );
  }

  protected quitar(idProducto: number): void {
    this.carrito.update((items) => items.filter((item) => item.producto.idProducto !== idProducto));
  }

  protected limpiar(): void {
    this.carrito.set([]);
    this.errorVenta.set(null);
  }

  protected cobrar(): void {
    this.errorVenta.set(null);
    if (this.codigoAlumno.invalid) {
      this.codigoAlumno.markAsTouched();
      return;
    }
    if (!this.carrito().length) {
      this.errorVenta.set('Agrega al menos un producto a la venta.');
      return;
    }

    this.enviando.set(true);
    this.ventaService
      .registrar({
        codigoAlumno: this.codigoAlumno.value.trim().toUpperCase(),
        items: this.carrito().map((item) => ({
          idProducto: item.producto.idProducto,
          cantidad: item.cantidad,
        })),
      })
      .subscribe({
        next: (venta) => {
          this.enviando.set(false);
          this.venta.set(venta);
          this.reciboAbierto.set(true);
          this.carrito.set([]);
          this.codigoAlumno.setValue('');
          this.cargarProductos();
        },
        error: (error: unknown) => {
          this.errorVenta.set(extraerError(error).mensaje);
          this.enviando.set(false);
        },
      });
  }

  protected cerrarRecibo(): void {
    this.reciboAbierto.set(false);
    this.venta.set(null);
  }

  protected async anular(): Promise<void> {
    const venta = this.venta();
    if (!venta) {
      return;
    }
    const confirmado = await this.confirm.confirmar({
      titulo: 'Anular venta',
      mensaje: `Se anulará la venta #${venta.idVenta} por ${soles(venta.total)}. El saldo volverá a la billetera del alumno.`,
      confirmar: 'Anular venta',
      peligro: true,
    });
    if (!confirmado) {
      return;
    }

    this.ventaService.anular(venta.idVenta).subscribe({
      next: (anulada) => {
        this.venta.set(anulada);
        this.toast.success(`La venta #${anulada.idVenta} fue anulada.`, 'Venta anulada');
        this.cargarProductos();
      },
      error: (error: unknown) => {
        this.toast.error(extraerError(error).mensaje, 'No se pudo anular');
      },
    });
  }

  protected subtotal(item: ItemCarrito): number {
    return Number(item.producto.precio) * item.cantidad;
  }

  private cargarCategorias(): void {
    this.categoriaService.listar().subscribe({
      next: (categorias) => this.categorias.set(categorias.filter((categoria) => categoria.activo)),
      error: () => this.categorias.set([]),
    });
  }
}
