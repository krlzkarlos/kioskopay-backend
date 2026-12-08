import { ChangeDetectionStrategy, Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { debounceTime, distinctUntilChanged } from 'rxjs/operators';
import { Categoria, PageInfo, Producto } from '../../../core/models/api.models';
import { CategoriaService } from '../../../core/services/categoria.service';
import { ProductoService } from '../../../core/services/producto.service';
import { ToastService } from '../../../core/services/toast.service';
import { extraerError } from '../../../core/utils/error';
import { soles } from '../../../core/utils/format';
import { ConfirmService } from '../../../shared/confirm/confirm.service';
import { EmptyStateComponent } from '../../../shared/empty-state/empty-state.component';
import { FieldErrorComponent } from '../../../shared/field-error/field-error.component';
import { IconComponent } from '../../../shared/icon/icon.component';
import { ModalComponent } from '../../../shared/modal/modal.component';
import { PaginatorComponent } from '../../../shared/paginator/paginator.component';

@Component({
  selector: 'app-productos',
  imports: [
    ReactiveFormsModule,
    IconComponent,
    EmptyStateComponent,
    ModalComponent,
    FieldErrorComponent,
    PaginatorComponent,
  ],
  templateUrl: './productos.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProductosComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly productoService = inject(ProductoService);
  private readonly categoriaService = inject(CategoriaService);
  private readonly toast = inject(ToastService);
  private readonly confirm = inject(ConfirmService);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly productos = signal<Producto[]>([]);
  protected readonly categorias = signal<Categoria[]>([]);
  protected readonly pagina = signal<PageInfo | null>(null);
  protected readonly cargando = signal(false);
  protected readonly enviando = signal(false);
  protected readonly modalAbierto = signal(false);
  protected readonly editando = signal<Producto | null>(null);
  protected readonly erroresCampo = signal<Record<string, string>>({});
  protected readonly errorGeneral = signal<string | null>(null);
  protected readonly soles = soles;

  protected readonly busqueda = new FormControl('', { nonNullable: true });

  protected readonly form = this.fb.nonNullable.group({
    idCategoria: [0, [Validators.required, Validators.min(1)]],
    nombre: ['', [Validators.required, Validators.maxLength(80)]],
    precio: [0, [Validators.required, Validators.min(0.01)]],
    stock: [0, [Validators.required, Validators.min(0)]],
    octogonos: [0, [Validators.required, Validators.min(0), Validators.max(4)]],
  });

  private pageActual = 0;

  protected get idCategoria() {
    return this.form.controls.idCategoria;
  }
  protected get nombre() {
    return this.form.controls.nombre;
  }
  protected get precio() {
    return this.form.controls.precio;
  }
  protected get stock() {
    return this.form.controls.stock;
  }
  protected get octogonos() {
    return this.form.controls.octogonos;
  }

  ngOnInit(): void {
    this.cargarCategorias();
    this.cargar(0);

    this.busqueda.valueChanges
      .pipe(debounceTime(320), distinctUntilChanged(), takeUntilDestroyed(this.destroyRef))
      .subscribe(() => this.cargar(0));
  }

  protected cargar(page: number): void {
    this.pageActual = page;
    this.cargando.set(true);
    this.productoService.buscar(this.busqueda.value, page, 10).subscribe({
      next: (respuesta) => {
        this.productos.set(respuesta.content ?? []);
        this.pagina.set(respuesta.page ?? null);
        this.cargando.set(false);
      },
      error: () => {
        this.productos.set([]);
        this.pagina.set(null);
        this.cargando.set(false);
      },
    });
  }

  protected abrirNuevo(): void {
    this.editando.set(null);
    this.form.reset({ idCategoria: 0, nombre: '', precio: 0, stock: 0, octogonos: 0 });
    this.erroresCampo.set({});
    this.errorGeneral.set(null);
    this.modalAbierto.set(true);
  }

  protected abrirEditar(producto: Producto): void {
    this.editando.set(producto);
    this.form.reset({
      idCategoria: producto.idCategoria,
      nombre: producto.nombre,
      precio: Number(producto.precio),
      stock: producto.stock,
      octogonos: producto.octogonos,
    });
    this.erroresCampo.set({});
    this.errorGeneral.set(null);
    this.modalAbierto.set(true);
  }

  protected cerrarModal(): void {
    if (!this.enviando()) {
      this.modalAbierto.set(false);
    }
  }

  protected errorDe(campo: string): string | null {
    return this.erroresCampo()[campo] ?? null;
  }

  protected guardar(): void {
    this.errorGeneral.set(null);
    this.erroresCampo.set({});
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      if (this.form.controls.idCategoria.invalid) {
        this.errorGeneral.set('Selecciona una categoría para el producto.');
      }
      return;
    }

    const request = this.form.getRawValue();
    const producto = this.editando();
    this.enviando.set(true);

    const peticion = producto
      ? this.productoService.actualizar(producto.idProducto, request)
      : this.productoService.crear(request);

    peticion.subscribe({
      next: (guardado) => {
        this.enviando.set(false);
        this.modalAbierto.set(false);
        this.toast.success(
          producto ? `«${guardado.nombre}» fue actualizado.` : `«${guardado.nombre}» fue agregado al catálogo.`,
          producto ? 'Producto actualizado' : 'Producto creado',
        );
        this.cargar(producto ? this.pageActual : 0);
      },
      error: (error: unknown) => {
        const detalle = extraerError(error);
        this.erroresCampo.set(detalle.detalles);
        if (!Object.keys(detalle.detalles).length) {
          this.errorGeneral.set(detalle.mensaje);
        }
        this.enviando.set(false);
      },
    });
  }

  protected async desactivar(producto: Producto): Promise<void> {
    const confirmado = await this.confirm.confirmar({
      titulo: 'Desactivar producto',
      mensaje: `«${producto.nombre}» dejará de estar disponible en el punto de venta. Las ventas anteriores no se modifican.`,
      confirmar: 'Desactivar',
      peligro: true,
    });
    if (!confirmado) {
      return;
    }
    this.productoService.desactivar(producto.idProducto).subscribe({
      next: () => {
        this.toast.success(`«${producto.nombre}» fue desactivado.`);
        if (this.productos().length === 1 && this.pageActual > 0) {
          this.cargar(this.pageActual - 1);
        } else {
          this.cargar(this.pageActual);
        }
      },
      error: (error: unknown) => {
        this.toast.error(extraerError(error).mensaje, 'No se pudo desactivar');
      },
    });
  }

  protected claseStock(stock: number): string {
    if (stock <= 0) {
      return 'badge badge-danger';
    }
    if (stock < 5) {
      return 'badge badge-warning';
    }
    return 'badge badge-neutral';
  }

  private cargarCategorias(): void {
    this.categoriaService.listar().subscribe({
      next: (categorias) => this.categorias.set(categorias.filter((categoria) => categoria.activo)),
      error: () => this.categorias.set([]),
    });
  }
}
