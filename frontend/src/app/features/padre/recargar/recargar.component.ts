import { ChangeDetectionStrategy, Component, computed, effect, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Billetera, Movimiento, PageInfo } from '../../../core/models/api.models';
import { BilleteraService } from '../../../core/services/billetera.service';
import { HijoActivoService } from '../../../core/services/hijo-activo.service';
import { ToastService } from '../../../core/services/toast.service';
import { extraerError } from '../../../core/utils/error';
import { fechaHora, iniciales, soles } from '../../../core/utils/format';
import { EmptyStateComponent } from '../../../shared/empty-state/empty-state.component';
import { FieldErrorComponent } from '../../../shared/field-error/field-error.component';
import { IconComponent } from '../../../shared/icon/icon.component';
import { PaginatorComponent } from '../../../shared/paginator/paginator.component';

@Component({
  selector: 'app-recargar',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    IconComponent,
    EmptyStateComponent,
    PaginatorComponent,
    FieldErrorComponent,
  ],
  templateUrl: './recargar.component.html',
  styles: `
    .recarga-grid {
      display: grid;
      grid-template-columns: 370px minmax(0, 1fr);
      gap: 20px;
      align-items: start;
    }
    @media (max-width: 1080px) {
      .recarga-grid {
        grid-template-columns: 1fr;
      }
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class RecargarComponent {
  private readonly fb = inject(FormBuilder);
  private readonly billeteraService = inject(BilleteraService);
  private readonly toast = inject(ToastService);
  protected readonly hijosStore = inject(HijoActivoService);

  protected readonly hijoActivo = this.hijosStore.hijoActivo;
  protected readonly hijos = this.hijosStore.hijos;
  protected readonly cargandoHijos = this.hijosStore.cargando;

  protected readonly billetera = signal<Billetera | null>(null);
  protected readonly movimientos = signal<Movimiento[]>([]);
  protected readonly pagina = signal<PageInfo | null>(null);
  protected readonly cargandoBilletera = signal(false);
  protected readonly cargandoMovimientos = signal(false);
  protected readonly enviando = signal(false);
  protected readonly errorRecarga = signal<string | null>(null);

  protected readonly soles = soles;
  protected readonly iniciales = iniciales;
  protected readonly fechaHora = fechaHora;

  protected readonly form = this.fb.nonNullable.group({
    monto: [20, [Validators.required, Validators.min(5), Validators.max(300)]],
    medioPago: ['Efectivo', [Validators.required]],
  });

  private paginaActual = 0;

  constructor() {
    effect(() => {
      const hijo = this.hijoActivo();
      if (hijo?.idBilletera) {
        this.cargarBilletera(hijo.idBilletera);
        this.paginaActual = 0;
        this.cargarMovimientos(hijo.idBilletera, 0);
      } else {
        this.billetera.set(null);
        this.movimientos.set([]);
        this.pagina.set(null);
      }
    });
  }

  protected get monto() {
    return this.form.controls.monto;
  }

  protected get medioPago() {
    return this.form.controls.medioPago;
  }

  protected readonly mediosPago = ['Efectivo', 'Yape', 'Plin', 'Tarjeta', 'Transferencia'];

  protected readonly montosRapidos = [10, 20, 50, 100];

  protected elegirMonto(monto: number): void {
    this.monto.setValue(monto);
    this.monto.markAsTouched();
  }

  protected recargar(): void {
    this.errorRecarga.set(null);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const hijo = this.hijoActivo();
    const billetera = this.billetera();
    const idBilletera = billetera?.idBilletera ?? hijo?.idBilletera;
    if (!idBilletera) {
      this.errorRecarga.set('El hijo seleccionado todavía no tiene una billetera.');
      return;
    }

    this.enviando.set(true);
    this.billeteraService.recargar(idBilletera, this.form.getRawValue()).subscribe({
      next: (actualizada) => {
        this.enviando.set(false);
        this.billetera.set(actualizada);
        this.toast.success(
          `Se recargaron ${soles(this.form.controls.monto.value)} a ${actualizada.alumno}.`,
          'Recarga exitosa',
        );
        this.paginaActual = 0;
        this.cargarMovimientos(idBilletera, 0);
        this.hijosStore.cargar();
      },
      error: (error: unknown) => {
        const detalle = extraerError(error);
        this.errorRecarga.set(detalle.mensaje);
        this.enviando.set(false);
      },
    });
  }

  protected cambiarPagina(numero: number): void {
    const idBilletera = this.billetera()?.idBilletera ?? this.hijoActivo()?.idBilletera;
    if (!idBilletera) {
      return;
    }
    this.paginaActual = numero;
    this.cargarMovimientos(idBilletera, numero);
  }

  private cargarBilletera(idBilletera: number): void {
    this.cargandoBilletera.set(true);
    this.billeteraService.obtener(idBilletera).subscribe({
      next: (billetera) => {
        this.billetera.set(billetera);
        this.cargandoBilletera.set(false);
      },
      error: () => {
        this.billetera.set(null);
        this.cargandoBilletera.set(false);
      },
    });
  }

  private cargarMovimientos(idBilletera: number, page: number): void {
    this.cargandoMovimientos.set(true);
    this.billeteraService.movimientos(idBilletera, page, 10).subscribe({
      next: (respuesta) => {
        this.movimientos.set(respuesta.content ?? []);
        this.pagina.set(respuesta.page ?? null);
        this.cargandoMovimientos.set(false);
      },
      error: () => {
        this.movimientos.set([]);
        this.pagina.set(null);
        this.cargandoMovimientos.set(false);
      },
    });
  }

  protected signoMovimiento(tipo: string): string {
    return tipo === 'CONSUMO' ? '−' : '+';
  }

  protected claseMovimiento(tipo: string): string {
    return tipo === 'CONSUMO' ? 'out' : 'in';
  }

  protected claseBadgeMovimiento(tipo: string): string {
    switch (tipo) {
      case 'RECARGA':
        return 'badge-success';
      case 'CONSUMO':
        return 'badge-danger';
      default:
        return 'badge-info';
    }
  }

  protected saldoActual = computed(() => this.billetera()?.saldo ?? this.hijoActivo()?.saldo ?? 0);
}
