import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
import { extraerError } from '../../../core/utils/error';
import { rutaInicio } from '../../../core/utils/format';
import { FieldErrorComponent } from '../../../shared/field-error/field-error.component';
import { IconComponent } from '../../../shared/icon/icon.component';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule, RouterLink, IconComponent, FieldErrorComponent],
  templateUrl: './login.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class LoginComponent {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly form = this.fb.nonNullable.group({
    correo: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required]],
  });

  protected readonly enviando = signal(false);
  protected readonly errorGeneral = signal<string | null>(null);
  protected readonly verPassword = signal(false);

  protected get correo() {
    return this.form.controls.correo;
  }

  protected get password() {
    return this.form.controls.password;
  }

  protected alternarPassword(): void {
    this.verPassword.update((valor) => !valor);
  }

  protected enviar(): void {
    this.errorGeneral.set(null);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.enviando.set(true);
    const { correo, password } = this.form.getRawValue();

    this.auth.login({ correo, password }).subscribe({
      next: (sesion) => {
        this.enviando.set(false);
        void this.router.navigate([rutaInicio(sesion.rol)]);
      },
      error: (error: unknown) => {
        const detalle = extraerError(error);
        this.errorGeneral.set(
          detalle.estado === 401
            ? 'Correo o contraseña incorrectos. Verifica tus datos e inténtalo de nuevo.'
            : detalle.mensaje,
        );
        this.enviando.set(false);
      },
    });
  }
}
