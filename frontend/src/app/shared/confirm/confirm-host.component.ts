import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { IconComponent } from '../icon/icon.component';
import { ConfirmService } from './confirm.service';

@Component({
  selector: 'app-confirm-host',
  imports: [IconComponent],
  template: `
    @if (confirm.estado(); as estado) {
      <div class="overlay" (click)="alFondo($event)">
        <section class="modal" role="alertdialog" aria-modal="true" aria-label="Confirmación">
          <header class="modal-head">
            <div class="row" style="align-items: flex-start">
              <span
                class="stat-icon"
                [style.background]="estado.peligro ? 'var(--danger-soft)' : 'var(--warning-soft)'"
                [style.color]="estado.peligro ? 'var(--danger)' : 'var(--warning)'"
              >
                <app-icon [name]="estado.peligro ? 'alert' : 'info'" [size]="22" />
              </span>
              <div>
                <h2 class="modal-title">{{ estado.titulo }}</h2>
                <p class="modal-sub">Esta acción requiere tu confirmación</p>
              </div>
            </div>
          </header>
          <div class="modal-body">
            <p style="font-size: 0.9rem; color: var(--ink-soft); line-height: 1.55">
              {{ estado.mensaje }}
            </p>
          </div>
          <footer class="modal-foot">
            <button type="button" class="btn btn-outline" (click)="responder(false)">
              {{ estado.cancelar ?? 'Cancelar' }}
            </button>
            <button
              type="button"
              class="btn"
              [class.btn-danger]="estado.peligro"
              [class.btn-primary]="!estado.peligro"
              (click)="responder(true)"
            >
              {{ estado.confirmar ?? 'Confirmar' }}
            </button>
          </footer>
        </section>
      </div>
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ConfirmHostComponent {
  protected readonly confirm = inject(ConfirmService);

  protected responder(valor: boolean): void {
    this.confirm.responder(valor);
  }

  protected alFondo(evento: MouseEvent): void {
    if (evento.target === evento.currentTarget) {
      this.responder(false);
    }
  }
}
