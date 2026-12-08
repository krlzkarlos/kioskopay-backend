import { ChangeDetectionStrategy, Component, computed, input, output } from '@angular/core';
import { PageInfo } from '../../core/models/api.models';
import { IconComponent } from '../icon/icon.component';

@Component({
  selector: 'app-paginator',
  imports: [IconComponent],
  template: `
    @if (page(); as info) {
      <div class="pagination">
        <span class="pagination-info">{{ resumen() }}</span>
        <div class="pagination-controls">
          <button
            type="button"
            class="icon-btn bordered"
            aria-label="Página anterior"
            [disabled]="info.number <= 0"
            (click)="ir(info.number - 1)"
          >
            <app-icon name="chevronLeft" [size]="16" />
          </button>
          <span class="page-pill">Página {{ info.number + 1 }} de {{ info.totalPages || 1 }}</span>
          <button
            type="button"
            class="icon-btn bordered"
            aria-label="Página siguiente"
            [disabled]="info.number >= info.totalPages - 1"
            (click)="ir(info.number + 1)"
          >
            <app-icon name="chevronRight" [size]="16" />
          </button>
        </div>
      </div>
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PaginatorComponent {
  readonly page = input<PageInfo | null>(null);
  readonly sustantivo = input('registros');
  readonly pagina = output<number>();

  protected readonly resumen = computed(() => {
    const info = this.page();
    if (!info || info.totalElements === 0) {
      return 'Sin resultados';
    }
    const desde = info.number * info.size + 1;
    const hasta = Math.min(info.number * info.size + info.size, info.totalElements);
    return `Mostrando ${desde}–${hasta} de ${info.totalElements} ${this.sustantivo()}`;
  });

  protected ir(numero: number): void {
    const info = this.page();
    if (!info || numero < 0 || numero >= info.totalPages || numero === info.number) {
      return;
    }
    this.pagina.emit(numero);
  }
}
