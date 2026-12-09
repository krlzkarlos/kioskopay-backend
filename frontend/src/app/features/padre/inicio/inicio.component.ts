import { ChangeDetectionStrategy, Component, computed, inject, OnInit } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
import { HijoActivoService } from '../../../core/services/hijo-activo.service';
import { iniciales, soles } from '../../../core/utils/format';
import { EmptyStateComponent } from '../../../shared/empty-state/empty-state.component';
import { IconComponent } from '../../../shared/icon/icon.component';

@Component({
  selector: 'app-padre-inicio',
  imports: [RouterLink, IconComponent, EmptyStateComponent],
  templateUrl: './inicio.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PadreInicioComponent implements OnInit {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  protected readonly hijosStore = inject(HijoActivoService);

  protected readonly nombres = this.auth.nombres;
  protected readonly hijos = this.hijosStore.hijos;
  protected readonly cargando = this.hijosStore.cargando;

  protected readonly saldoTotal = computed(() =>
    this.hijos().reduce((total, hijo) => total + Number(hijo.saldo ?? 0), 0),
  );

  protected readonly limitePromedio = computed(() => {
    const conLimite = this.hijos().filter((hijo) => hijo.limiteDiario !== null);
    if (!conLimite.length) {
      return 0;
    }
    return conLimite.reduce((total, hijo) => total + Number(hijo.limiteDiario ?? 0), 0) / conLimite.length;
  });

  protected readonly hijosConBilletera = computed(
    () => this.hijos().filter((hijo) => hijo.idBilletera !== null).length,
  );

  protected readonly soles = soles;
  protected readonly iniciales = iniciales;

  ngOnInit(): void {
    if (!this.hijos().length) {
      this.hijosStore.cargar();
    }
  }

  protected irA(idAlumno: number, ruta: string): void {
    this.hijosStore.seleccionar(idAlumno);
    void this.router.navigate([ruta]);
  }
}
