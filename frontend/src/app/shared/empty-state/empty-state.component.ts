import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { IconComponent } from '../icon/icon.component';

@Component({
  selector: 'app-empty-state',
  imports: [IconComponent],
  template: `
    <div class="empty">
      <span class="empty-icon">
        <app-icon [name]="icono()" [size]="26" />
      </span>
      <p class="empty-title">{{ titulo() }}</p>
      <p class="empty-text">{{ texto() }}</p>
      <ng-content />
    </div>
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class EmptyStateComponent {
  readonly icono = input<string>('box');
  readonly titulo = input.required<string>();
  readonly texto = input<string>('');
}
