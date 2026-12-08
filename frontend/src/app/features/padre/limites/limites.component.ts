import { ChangeDetectionStrategy, Component, computed, effect, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Billetera, Categoria, Producto, Restriccion, TipoRestriccion } from '../../../core/models/api.models';
import { BilleteraService } from '../../../core/services/billetera.service';
import { CategoriaService } from '../../../core/services/categoria.service';
import { HijoActivoService } from '../../../core/services/hijo-activo.service';
import { ProductoService } from '../../../core/services/producto.service';
import { RestriccionService } from '../../../core/services/restriccion.service';
import { ToastService } from '../../../core/services/toast.service';
import { ConfirmService } from '../../../shared/confirm/confirm.service';
import { extraerError } from '../../../core/utils/error';
import { iniciales, soles } from '../../../core/utils/format';
import { EmptyStateComponent } from '../../../shared/empty-state/empty-state.component';
import { FieldErrorComponent } from '../../../shared/field-error/field-error.component';
import { IconComponent } from '../../../shared/icon/icon.component';

@Component({
  selector: 'app-limites',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    IconComponent,
    EmptyStateComponent,
    FieldErrorComponent,
  ],
  templateUrl: './limites.component.html',
  styles: `
    .limites-grid {
      display: grid;
      grid-template-columns: 380px minmax(0, 1fr);
      gap: 20px;
      align-items: start;
    }
    @media (max-width: 1080px) {
      .limites-grid {
        grid-template-columns: 1fr;
      }
    }
    .limite-valor {
      display: flex;
      align-items: baseline;
      gap: 8px;
      margin: 4px 0 2px;
    }
    .limite-valor strong {
      font-size: 2.1rem;
      font-weight: 800;
      letter-spacing: -0.03em;
      font-variant-numeric: tabular-nums;
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class LimitesComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly billeteraService = inject(BilleteraService);
  private readonly restriccionService = inject(RestriccionService);
  private readonly productoService = inject(ProductoService);
  private readonly categoriaService = inject(CategoriaService);
  private readonly toast = inject(ToastService);
  private readonly confirm = inject(ConfirmService);
  protected readonly hijosStore = inject(HijoActivoService);

  protected readonly hijoActivo = this.hijosStore.hijoActivo;
  protected readonly hijos = this.hijosStore.hijos;

  protected readonly billetera = signal<Billetera | null>(null);
  protected readonly restricciones = signal<Restriccion[]>([]);
  protected readonly productos = signal<Producto[]>([]);
  protected readonly categorias = signal<Categoria[]>([]);
  protected readonly tipo = signal<TipoRestriccion>('PRODUCTO');
  protected readonly productoId = signal<number | null>(null);
  protected readonly categoriaId = signal<number | null>(null);
  protected readonly guardandoLimite = signal(false);
  protected readonly guardandoRestriccion = signal(false);
  protected readonly errorLimite = signal<string | null>(null);
  protected readonly errorRestriccion = signal<string | null>(null);

  protected readonly soles = soles;
  protected readonly iniciales = iniciales;

  protected readonly form = this.fb.nonNullable.group({
    limiteDiario: [10, [Validators.required, Validators.min(1), Validators.max(50)]],
  });

  protected readonly limiteActual = computed(
    () => this.billetera()?.limiteDiario ?? this.hijoActivo()?.limiteDiario ?? 0,
  );

  protected readonly productosDisponibles = computed(() =>
    this.productos().filter((producto) => producto.activo),
  );

  protected readonly categoriasDisponibles = computed(() =>
    this.categorias().filter((categoria) => categoria.activo),
  );

  constructor() {
    effect(() => {
      const hijo = this.hijoActivo();
      if (!hijo) {
        this.billetera.set(null);
        this.restricciones.set([]);
        return;
      }
      if (hijo.idBilletera) {
        this.cargarBilletera(hijo.idBilletera);
      }
      this.cargarRestricciones(hijo.idAlumno);
    });
  }

  ngOnInit(): void {
    this.productoService.listarTodos().subscribe({
      next: (respuesta) => this.productos.set(respuesta.content ?? []),
      error: () => this.productos.set([]),
    });
    this.categoriaService.listar().subscribe({
      next: (categorias) => this.categorias.set(categorias),
      error: () => this.categorias.set([]),
    });
  }

  protected get limiteDiario() {
    return this.form.controls.limiteDiario;
  }

  protected elegirTipo(tipo: TipoRestriccion): void {
    this.tipo.set(tipo);
    this.productoId.set(null);
    this.categoriaId.set(null);
    this.errorRestriccion.set(null);
  }

  protected cambiarProducto(evento: Event): void {
    const valor = Number((evento.target as HTMLSelectElement).value);
    this.productoId.set(Number.isFinite(valor) && valor > 0 ? valor : null);
  }

  protected cambiarCategoria(evento: Event): void {
    const valor = Number((evento.target as HTMLSelectElement).value);
    this.categoriaId.set(Number.isFinite(valor) && valor > 0 ? valor : null);
  }

  protected guardarLimite(): void {
    this.errorLimite.set(null);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const hijo = this.hijoActivo();
    const idBilletera = this.billetera()?.idBilletera ?? hijo?.idBilletera;
    if (!idBilletera) {
      this.errorLimite.set('El hijo seleccionado no tiene billetera.');
      return;
    }
    this.guardandoLimite.set(true);
    this.billeteraService.actualizarLimite(idBilletera, this.form.controls.limiteDiario.value).subscribe({
      next: (billetera) => {
        this.guardandoLimite.set(false);
        this.billetera.set(billetera);
        this.toast.success(`Límite diario actualizado a ${soles(billetera.limiteDiario)}.`, 'Límite guardado');
        this.hijosStore.cargar();
      },
      error: (error: unknown) => {
        this.errorLimite.set(extraerError(error).mensaje);
        this.guardandoLimite.set(false);
      },
    });
  }

  protected agregarRestriccion(): void {
    this.errorRestriccion.set(null);
    const hijo = this.hijoActivo();
    if (!hijo) {
      return;
    }
    const esProducto = this.tipo() === 'PRODUCTO';
    const id = esProducto ? this.productoId() : this.categoriaId();
    if (!id) {
      this.errorRestriccion.set(esProducto ? 'Selecciona un producto.' : 'Selecciona una categoría.');
      return;
    }

    this.guardandoRestriccion.set(true);
    const request = esProducto ? { idProducto: id } : { idCategoria: id };
    this.restriccionService.crear(hijo.idAlumno, request).subscribe({
      next: (restriccion) => {
        this.guardandoRestriccion.set(false);
        this.restricciones.update((actuales) => [...actuales, restriccion]);
        this.productoId.set(null);
        this.categoriaId.set(null);
        this.toast.success(`Se bloqueó «${restriccion.nombre}» para ${hijo.nombres}.`, 'Restricción agregada');
      },
      error: (error: unknown) => {
        this.errorRestriccion.set(extraerError(error).mensaje);
        this.guardandoRestriccion.set(false);
      },
    });
  }

  protected async quitarRestriccion(restriccion: Restriccion): Promise<void> {
    const hijo = this.hijoActivo();
    if (!hijo) {
      return;
    }
    const confirmado = await this.confirm.confirmar({
      titulo: 'Quitar restricción',
      mensaje: `«${restriccion.nombre}» volverá a estar disponible para ${hijo.nombres}. ¿Deseas continuar?`,
      confirmar: 'Quitar restricción',
      peligro: true,
    });
    if (!confirmado) {
      return;
    }
    this.restriccionService.eliminar(hijo.idAlumno, restriccion.idRestriccion).subscribe({
      next: () => {
        this.restricciones.update((actuales) =>
          actuales.filter((item) => item.idRestriccion !== restriccion.idRestriccion),
        );
        this.toast.success(`Se quitó el bloqueo de «${restriccion.nombre}».`);
      },
      error: () => {
        // El interceptor global muestra el mensaje del backend.
      },
    });
  }

  private cargarBilletera(idBilletera: number): void {
    this.billeteraService.obtener(idBilletera).subscribe({
      next: (billetera) => {
        this.billetera.set(billetera);
        this.form.controls.limiteDiario.setValue(Number(billetera.limiteDiario));
      },
      error: () => this.billetera.set(null),
    });
  }

  private cargarRestricciones(idAlumno: number): void {
    this.restriccionService.listar(idAlumno).subscribe({
      next: (restricciones) => this.restricciones.set(restricciones),
      error: () => this.restricciones.set([]),
    });
  }
}
