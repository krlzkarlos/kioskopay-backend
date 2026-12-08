import { ChangeDetectionStrategy, Component, output, input, HostListener } from '@angular/core';
import { IconComponent } from '../icon/icon.component';

@Component({
  selector: 'app-modal',
  imports: [IconComponent],
  template: `
    <div class="overlay" (click)="alFondo($event)">
      <section
        class="modal"
        [class.modal-lg]="ancho() === 'lg'"
        role="dialog"
        aria-modal="true"
        [attr.aria-label]="titulo()"
      >
        <header class="modal-head">
          <div>
            <h2 class="modal-title">{{ titulo() }}</h2>
            @if (subtitulo()) {
              <p class="modal-sub">{{ subtitulo() }}</p>
            }
          </div>
          <button type="button" class="icon-btn" aria-label="Cerrar" (click)="cerrar.emit()">
            <app-icon name="close" />
          </button>
        </header>
        <div class="modal-body">
          <ng-content />
        </div>
        <footer class="modal-foot">
          <ng-content select="[modal-footer]" />
        </footer>
      </section>
    </div>
  `,
  styles: `
    .modal-foot:empty {
      display: none;
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ModalComponent {
  readonly titulo = input.required<string>();
  readonly subtitulo = input<string>('');
  readonly ancho = input<'sm' | 'lg'>('sm');
  readonly cerrar = output<void>();

  protected alFondo(evento: MouseEvent): void {
    if (evento.target === evento.currentTarget) {
      this.cerrar.emit();
    }
  }

  @HostListener('document:keydown.escape')
  protected alPresionarEscape(): void {
    this.cerrar.emit();
  }
}
