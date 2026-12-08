import { ChangeDetectionStrategy, Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Categoria } from '../../../core/models/api.models';
import { CategoriaService } from '../../../core/services/categoria.service';
import { ToastService } from '../../../core/services/toast.service';
import { extraerError } from '../../../core/utils/error';
import { ConfirmService } from '../../../shared/confirm/confirm.service';
import { EmptyStateComponent } from '../../../shared/empty-state/empty-state.component';
import { FieldErrorComponent } from '../../../shared/field-error/field-error.component';
import { IconComponent } from '../../../shared/icon/icon.component';
import { ModalComponent } from '../../../shared/modal/modal.component';

@Component({
  selector: 'app-categorias',
  imports: [ReactiveFormsModule, IconComponent, EmptyStateComponent, ModalComponent, FieldErrorComponent],
  templateUrl: './categorias.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CategoriasComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly categoriaService = inject(CategoriaService);
  private readonly toast = inject(ToastService);
  private readonly confirm = inject(ConfirmService);

  protected readonly categorias = signal<Categoria[]>([]);
  protected readonly cargando = signal(false);
  protected readonly enviando = signal(false);
  protected readonly modalAbierto = signal(false);
  protected readonly editando = signal<Categoria | null>(null);
  protected readonly errorGeneral = signal<string | null>(null);
  protected readonly erroresCampo = signal<Record<string, string>>({});

  protected readonly form = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(50)]],
  });

  protected get nombre() {
    return this.form.controls.nombre;
  }

  ngOnInit(): void {
    this.cargar();
  }

  protected cargar(): void {
    this.cargando.set(true);
    this.categoriaService.listar().subscribe({
      next: (categorias) => {
        this.categorias.set(categorias);
        this.cargando.set(false);
      },
      error: () => {
        this.categorias.set([]);
        this.cargando.set(false);
      },
    });
  }

  protected abrirNueva(): void {
    this.editando.set(null);
    this.form.reset({ nombre: '' });
    this.erroresCampo.set({});
    this.errorGeneral.set(null);
    this.modalAbierto.set(true);
  }

  protected abrirEditar(categoria: Categoria): void {
    this.editando.set(categoria);
    this.form.reset({ nombre: categoria.nombre });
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
      return;
    }
    const categoria = this.editando();
    const request = this.form.getRawValue();
    this.enviando.set(true);

    const peticion = categoria
      ? this.categoriaService.actualizar(categoria.idCategoria, request)
      : this.categoriaService.crear(request);

    peticion.subscribe({
      next: (guardada) => {
        this.enviando.set(false);
        this.modalAbierto.set(false);
        this.toast.success(
          categoria ? `La categoría «${guardada.nombre}» fue actualizada.` : `La categoría «${guardada.nombre}» fue creada.`,
          categoria ? 'Categoría actualizada' : 'Categoría creada',
        );
        this.cargar();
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

  protected async desactivar(categoria: Categoria): Promise<void> {
    const confirmado = await this.confirm.confirmar({
      titulo: 'Desactivar categoría',
      mensaje: `La categoría «${categoria.nombre}» dejará de estar disponible. Si tiene productos asociados, el sistema no permitirá desactivarla.`,
      confirmar: 'Desactivar',
      peligro: true,
    });
    if (!confirmado) {
      return;
    }
    this.categoriaService.desactivar(categoria.idCategoria).subscribe({
      next: () => {
        this.toast.success(`La categoría «${categoria.nombre}» fue desactivada.`);
        this.cargar();
      },
      error: () => {
        // El interceptor global muestra el mensaje del backend.
      },
    });
  }
}
