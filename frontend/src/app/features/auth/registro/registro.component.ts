import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, ValidatorFn, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
import { ToastService } from '../../../core/services/toast.service';
import { extraerError } from '../../../core/utils/error';
import { rutaInicio } from '../../../core/utils/format';
import { FieldErrorComponent } from '../../../shared/field-error/field-error.component';
import { IconComponent } from '../../../shared/icon/icon.component';

const clavesIguales: ValidatorFn = (grupo: AbstractControl): ValidationErrors | null => {
  const password = grupo.get('password')?.value;
  const confirmar = grupo.get('confirmar')?.value;
  return password && confirmar && password !== confirmar ? { coincide: true } : null;
};

@Component({
  selector: 'app-registro',
  imports: [ReactiveFormsModule, RouterLink, IconComponent, FieldErrorComponent],
  templateUrl: './registro.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class RegistroComponent {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly toast = inject(ToastService);

  protected readonly form = this.fb.nonNullable.group(
    {
      nombres: ['', [Validators.required, Validators.maxLength(80)]],
      apellidos: ['', [Validators.required, Validators.maxLength(80)]],
      dni: ['', [Validators.required, Validators.pattern(/^\d{8}$/)]],
      correo: ['', [Validators.required, Validators.email, Validators.maxLength(100)]],
      password: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(100)]],
      confirmar: ['', [Validators.required]],
    },
    { validators: clavesIguales },
  );

  protected readonly enviando = signal(false);
  protected readonly errorGeneral = signal<string | null>(null);
  protected readonly erroresCampo = signal<Record<string, string>>({});
  protected readonly verPassword = signal(false);
  protected readonly intentado = signal(false);

  protected get nombres() {
    return this.form.controls.nombres;
  }
  protected get apellidos() {
    return this.form.controls.apellidos;
  }
  protected get dni() {
    return this.form.controls.dni;
  }
  protected get correo() {
    return this.form.controls.correo;
  }
  protected get password() {
    return this.form.controls.password;
  }
  protected get confirmar() {
    return this.form.controls.confirmar;
  }

  protected errorDe(campo: string): string | null {
    return this.erroresCampo()[campo] ?? null;
  }

  protected alternarPassword(): void {
    this.verPassword.update((valor) => !valor);
  }

  protected enviar(): void {
    this.errorGeneral.set(null);
    this.erroresCampo.set({});
    this.intentado.set(true);

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const { nombres, apellidos, dni, correo, password } = this.form.getRawValue();
    this.enviando.set(true);

    this.auth.registrar({ nombres, apellidos, dni, correo, password }).subscribe({
      next: () => {
        this.toast.success('Tu cuenta fue creada. Iniciando sesión…', 'Bienvenido a KioscoPay');
        this.auth.login({ correo, password }).subscribe({
          next: (sesion) => {
            this.enviando.set(false);
            void this.router.navigate([rutaInicio(sesion.rol)]);
          },
          error: () => {
            this.enviando.set(false);
            void this.router.navigate(['/login']);
          },
        });
      },
      error: (error: unknown) => {
        const detalle = extraerError(error);
        this.erroresCampo.set(detalle.detalles);
        this.errorGeneral.set(
          Object.keys(detalle.detalles).length
            ? null
            : detalle.estado === 409
              ? detalle.mensaje
              : detalle.mensaje,
        );
        this.enviando.set(false);
      },
    });
  }
}
