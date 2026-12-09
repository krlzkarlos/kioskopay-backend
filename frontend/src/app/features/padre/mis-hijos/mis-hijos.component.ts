import { ChangeDetectionStrategy, Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AlumnoService } from '../../../core/services/alumno.service';
import { HijoActivoService } from '../../../core/services/hijo-activo.service';
import { ToastService } from '../../../core/services/toast.service';
import { extraerError } from '../../../core/utils/error';
import { iniciales, soles } from '../../../core/utils/format';
import { EmptyStateComponent } from '../../../shared/empty-state/empty-state.component';
import { FieldErrorComponent } from '../../../shared/field-error/field-error.component';
import { IconComponent } from '../../../shared/icon/icon.component';
import { ModalComponent } from '../../../shared/modal/modal.component';

@Component({
  selector: 'app-mis-hijos',
  imports: [
    ReactiveFormsModule,
    IconComponent,
    EmptyStateComponent,
    ModalComponent,
    FieldErrorComponent,
  ],
  templateUrl: './mis-hijos.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class MisHijosComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly alumnoService = inject(AlumnoService);
  private readonly toast = inject(ToastService);
  private readonly router = inject(Router);
  protected readonly hijosStore = inject(HijoActivoService);

  protected readonly hijos = this.hijosStore.hijos;
  protected readonly cargando = this.hijosStore.cargando;
  protected readonly soles = soles;
  protected readonly iniciales = iniciales;

  protected readonly modalAbierto = signal(false);
  protected readonly enviando = signal(false);
  protected readonly errorGeneral = signal<string | null>(null);
  protected readonly erroresCampo = signal<Record<string, string>>({});
  protected readonly copiado = signal<number | null>(null);

  protected readonly form = this.fb.nonNullable.group({
    nombres: ['', [Validators.required, Validators.maxLength(80)]],
    apellidos: ['', [Validators.required, Validators.maxLength(80)]],
    grado: ['', [Validators.required, Validators.maxLength(20)]],
    seccion: ['', [Validators.required, Validators.pattern(/^[A-Za-z]$/)]],
  });

  protected get nombres() {
    return this.form.controls.nombres;
  }
  protected get apellidos() {
    return this.form.controls.apellidos;
  }
  protected get grado() {
    return this.form.controls.grado;
  }
  protected get seccion() {
    return this.form.controls.seccion;
  }

  ngOnInit(): void {
    this.hijosStore.cargar();
  }

  protected errorDe(campo: string): string | null {
    return this.erroresCampo()[campo] ?? null;
  }

  protected abrirModal(): void {
    this.form.reset({ nombres: '', apellidos: '', grado: '', seccion: '' });
    this.erroresCampo.set({});
    this.errorGeneral.set(null);
    this.modalAbierto.set(true);
  }

  protected cerrarModal(): void {
    if (!this.enviando()) {
      this.modalAbierto.set(false);
    }
  }

  protected guardar(): void {
    this.errorGeneral.set(null);
    this.erroresCampo.set({});
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.enviando.set(true);
    this.alumnoService.registrar(this.form.getRawValue()).subscribe({
      next: (hijo) => {
        this.enviando.set(false);
        this.modalAbierto.set(false);
        this.toast.success(`${hijo.nombres} fue registrado con la billetera ${hijo.codigoAlumno}.`, 'Hijo registrado');
        this.hijosStore.seleccionar(hijo.idAlumno);
        this.hijosStore.cargar();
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

  protected irA(idAlumno: number, ruta: string): void {
    this.hijosStore.seleccionar(idAlumno);
    void this.router.navigate([ruta]);
  }

  protected async copiarCodigo(hijo: { idAlumno: number; codigoAlumno: string }): Promise<void> {
    try {
      await navigator.clipboard.writeText(hijo.codigoAlumno);
      this.copiado.set(hijo.idAlumno);
      this.toast.info(`Código ${hijo.codigoAlumno} copiado al portapapeles.`);
      setTimeout(() => this.copiado.set(null), 2000);
    } catch {
      this.toast.warning('No se pudo copiar el código. Anótalo manualmente.');
    }
  }
}
