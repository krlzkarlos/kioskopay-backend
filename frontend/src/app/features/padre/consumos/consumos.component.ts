import { ChangeDetectionStrategy, Component, computed, effect, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ReporteConsumo } from '../../../core/models/api.models';
import { HijoActivoService } from '../../../core/services/hijo-activo.service';
import { ReporteService } from '../../../core/services/reporte.service';
import { extraerError } from '../../../core/utils/error';
import { fecha, fechaHora, hoyIso, primerDiaDelMesIso, porcentaje, soles } from '../../../core/utils/format';
import { EmptyStateComponent } from '../../../shared/empty-state/empty-state.component';
import { FieldErrorComponent } from '../../../shared/field-error/field-error.component';
import { IconComponent } from '../../../shared/icon/icon.component';

@Component({
  selector: 'app-consumos',
  imports: [ReactiveFormsModule, RouterLink, IconComponent, EmptyStateComponent, FieldErrorComponent],
  templateUrl: './consumos.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ConsumosComponent {
  private readonly fb = inject(FormBuilder);
  private readonly reporteService = inject(ReporteService);
  protected readonly hijosStore = inject(HijoActivoService);

  protected readonly hijoActivo = this.hijosStore.hijoActivo;
  protected readonly hijos = this.hijosStore.hijos;

  protected readonly reporte = signal<ReporteConsumo | null>(null);
  protected readonly cargando = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly expandidas = signal<Set<number>>(new Set());

  protected readonly soles = soles;
  protected readonly fecha = fecha;
  protected readonly fechaHora = fechaHora;
  protected readonly porcentaje = porcentaje;
  protected readonly hoy = hoyIso;

  protected readonly form = this.fb.nonNullable.group({
    desde: [primerDiaDelMesIso(), [Validators.required]],
    hasta: [hoyIso(), [Validators.required]],
  });

  protected readonly compras = computed(() => this.reporte()?.compras ?? []);

  constructor() {
    effect(() => {
      const hijo = this.hijoActivo();
      if (hijo) {
        this.generar();
      } else {
        this.reporte.set(null);
      }
    });
  }

  protected get desde() {
    return this.form.controls.desde;
  }

  protected get hasta() {
    return this.form.controls.hasta;
  }

  protected generar(): void {
    this.error.set(null);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const hijo = this.hijoActivo();
    if (!hijo) {
      return;
    }
    const { desde, hasta } = this.form.getRawValue();
    if (desde > hasta) {
      this.error.set('La fecha inicial no puede ser posterior a la fecha final.');
      return;
    }

    this.cargando.set(true);
    this.reporteService.consumos(hijo.idAlumno, desde, hasta).subscribe({
      next: (reporte) => {
        this.reporte.set(reporte);
        this.expandidas.set(new Set());
        this.cargando.set(false);
      },
      error: (err: unknown) => {
        this.error.set(extraerError(err).mensaje);
        this.reporte.set(null);
        this.cargando.set(false);
      },
    });
  }

  protected alternarDetalle(idVenta: number): void {
    this.expandidas.update((actuales) => {
      const copia = new Set(actuales);
      if (copia.has(idVenta)) {
        copia.delete(idVenta);
      } else {
        copia.add(idVenta);
      }
      return copia;
    });
  }

  protected estaExpandida(idVenta: number): boolean {
    return this.expandidas().has(idVenta);
  }

  protected exportar(): void {
    window.print();
  }

  protected totalItems(compra: { detalles: { cantidad: number }[] }): number {
    return compra.detalles.reduce((total, detalle) => total + detalle.cantidad, 0);
  }
}
