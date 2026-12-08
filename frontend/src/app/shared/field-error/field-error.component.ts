import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';
import { AbstractControl } from '@angular/forms';

@Component({
  selector: 'app-field-error',
  template: `
    @if (mensaje(); as texto) {
      <span class="field-error" role="alert">{{ texto }}</span>
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FieldErrorComponent {
  readonly control = input<AbstractControl | null>(null);
  readonly servidor = input<string | null>(null);
  readonly etiquetaPatron = input<string>('El formato no es válido.');

  protected readonly mensaje = computed(() => {
    const servidor = this.servidor();
    if (servidor) {
      return servidor;
    }
    const control = this.control();
    if (!control || control.valid || !(control.touched || control.dirty)) {
      return null;
    }
    const errores = control.errors;
    if (!errores) {
      return null;
    }
    if (errores['required']) {
      return 'Este campo es obligatorio.';
    }
    if (errores['email']) {
      return 'Ingresa un correo válido.';
    }
    if (errores['pattern']) {
      return this.etiquetaPatron();
    }
    if (errores['minlength']) {
      return `Debe tener al menos ${errores['minlength'].requiredLength} caracteres.`;
    }
    if (errores['maxlength']) {
      return `No debe superar los ${errores['maxlength'].requiredLength} caracteres.`;
    }
    if (errores['min']) {
      return `El valor mínimo es ${errores['min'].min}.`;
    }
    if (errores['max']) {
      return `El valor máximo es ${errores['max'].max}.`;
    }
    if (errores['coincide']) {
      return 'Las contraseñas no coinciden.';
    }
    if (errores['rango']) {
      return errores['rango'];
    }
    return 'Valor inválido.';
  });
}
