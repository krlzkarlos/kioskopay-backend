import { ChangeDetectionStrategy, Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ReporteVentasDia } from '../../../core/models/api.models';
import { ReporteService } from '../../../core/services/reporte.service';
import { extraerError } from '../../../core/utils/error';
import { fecha as formatearFecha, hoyIso, soles } from '../../../core/utils/format';
import { EmptyStateComponent } from '../../../shared/empty-state/empty-state.component';
import { IconComponent } from '../../../shared/icon/icon.component';

@Component({
  selector: 'app-ventas-dia',
  imports: [ReactiveFormsModule, IconComponent, EmptyStateComponent],
  templateUrl: './ventas-dia.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class VentasDiaComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly reporteService = inject(ReporteService);

  protected readonly reporte = signal<ReporteVentasDia | null>(null);
  protected readonly cargando = signal(false);
  protected readonly error = signal<string | null>(null);

  protected readonly soles = soles;
  protected readonly fecha = formatearFecha;
  protected readonly hoy = hoyIso;
  protected readonly hoyTexto = hoyIso();

  protected readonly form = this.fb.nonNullable.group({
    fecha: [hoyIso()],
  });

  protected readonly ticketPromedio = computed(() => {
    const reporte = this.reporte();
    if (!reporte || !reporte.numeroVentas) {
      return 0;
    }
    return Number(reporte.totalVendido) / reporte.numeroVentas;
  });

  ngOnInit(): void {
    this.consultar();
  }

  protected consultar(): void {
    this.error.set(null);
    this.cargando.set(true);
    const fecha = this.form.controls.fecha.value || null;
    this.reporteService.ventasDelDia(fecha).subscribe({
      next: (reporte) => {
        this.reporte.set(reporte);
        this.cargando.set(false);
      },
      error: (err: unknown) => {
        this.error.set(extraerError(err).mensaje);
        this.reporte.set(null);
        this.cargando.set(false);
      },
    });
  }

  protected irAHoy(): void {
    this.form.controls.fecha.setValue(hoyIso());
    this.consultar();
  }

  protected exportar(): void {
    window.print();
  }
}
