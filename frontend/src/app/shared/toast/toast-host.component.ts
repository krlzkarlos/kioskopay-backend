import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { ToastService, ToastTipo } from '../../core/services/toast.service';
import { IconComponent } from '../icon/icon.component';

const ICONOS: Record<ToastTipo, string> = {
  success: 'check',
  error: 'alert',
  warning: 'alert',
  info: 'info',
};

@Component({
  selector: 'app-toast-host',
  imports: [IconComponent],
  template: `
    <div class="toast-stack" aria-live="polite" aria-atomic="false">
      @for (toast of servicio.toasts(); track toast.id) {
        <div class="toast" [class]="'toast toast-' + toast.tipo" role="status">
          <span class="toast-icon">
            <app-icon [name]="icono(toast.tipo)" [size]="15" />
          </span>
          <div class="toast-msg">
            <strong style="display: block; margin-bottom: 1px">{{ toast.titulo }}</strong>
            {{ toast.mensaje }}
          </div>
          <button type="button" class="toast-close" aria-label="Cerrar aviso" (click)="servicio.cerrar(toast.id)">
            <app-icon name="close" [size]="14" />
          </button>
        </div>
      }
    </div>
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ToastHostComponent {
  protected readonly servicio = inject(ToastService);

  protected icono(tipo: ToastTipo): string {
    return ICONOS[tipo];
  }
}
