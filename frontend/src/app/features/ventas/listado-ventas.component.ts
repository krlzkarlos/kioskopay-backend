import { ChangeDetectionStrategy, Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { Venta } from '../../core/models/api.models';
import { VentaService } from '../../core/services/venta.service';
import { extraerError } from '../../core/utils/error';
import { fecha as formatearFecha, hoyIso, soles } from '../../core/utils/format';
import { EmptyStateComponent } from '../../shared/empty-state/empty-state.component';
import { IconComponent } from '../../shared/icon/icon.component';

@Component({
  selector: 'app-listado-ventas',
  imports: [ReactiveFormsModule, IconComponent, EmptyStateComponent],
  templateUrl: './listado-ventas.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ListadoVentasComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly ventaService = inject(VentaService);

  protected readonly ventas = signal<Venta[]>([]);
  protected readonly cargando = signal(false);
  protected readonly anulandoId = signal<number | null>(null);
  protected readonly expandidas = signal<Record<number, boolean>>({});
  protected readonly error = signal<string | null>(null);
  protected readonly mensajeOk = signal<string | null>(null);

  protected readonly soles = soles;
  protected readonly fecha = formatearFecha;
  protected readonly hoy = hoyIso;
  protected readonly hoyTexto = hoyIso();

  protected readonly form = this.fb.nonNullable.group({
    fecha: [hoyIso()],
  });

  protected readonly totalPagado = computed(() =>
    this.ventas()
      .filter((v) => v.estado === 'PAGADA')
      .reduce((acc, v) => acc + Number(v.total), 0),
  );

  protected readonly cantidadPagadas = computed(
    () => this.ventas().filter((v) => v.estado === 'PAGADA').length,
  );

  protected readonly cantidadAnuladas = computed(
    () => this.ventas().filter((v) => v.estado !== 'PAGADA').length,
  );

  ngOnInit(): void {
    this.consultar();
  }

  protected consultar(): void {
    this.error.set(null);
    this.mensajeOk.set(null);
    this.cargando.set(true);
    const fechaSeleccionada = this.form.controls.fecha.value || null;
    this.ventaService.listar(fechaSeleccionada).subscribe({
      next: (lista) => {
        this.ventas.set(lista);
        this.cargando.set(false);
      },
      error: (err: unknown) => {
        this.error.set(extraerError(err).mensaje);
        this.ventas.set([]);
        this.cargando.set(false);
      },
    });
  }

  protected verTodas(): void {
    this.form.controls.fecha.setValue('');
    this.consultar();
  }

  protected irAHoy(): void {
    this.form.controls.fecha.setValue(hoyIso());
    this.consultar();
  }

  protected alternarDetalle(idVenta: number): void {
    this.expandidas.update((actual) => ({ ...actual, [idVenta]: !actual[idVenta] }));
  }

  protected estaExpandida(idVenta: number): boolean {
    return !!this.expandidas()[idVenta];
  }

  protected totalItems(venta: Venta): number {
    return venta.detalles?.reduce((acc, d) => acc + d.cantidad, 0) ?? 0;
  }

  protected anular(venta: Venta): void {
    if (!confirm(`¿Seguro que deseas anular la venta #${venta.idVenta} por ${soles(venta.total)}?`)) {
      return;
    }
    this.error.set(null);
    this.mensajeOk.set(null);
    this.anulandoId.set(venta.idVenta);
    this.ventaService.anular(venta.idVenta).subscribe({
      next: (actualizada) => {
        this.ventas.update((lista) =>
          lista.map((item) => (item.idVenta === actualizada.idVenta ? actualizada : item)),
        );
        this.anulandoId.set(null);
        this.mensajeOk.set(`Venta #${venta.idVenta} anulada y saldo reembolsado al alumno.`);
      },
      error: (err: unknown) => {
        this.error.set(extraerError(err).mensaje);
        this.anulandoId.set(null);
      },
    });
  }

  protected exportar(): void {
    window.print();
  }
}