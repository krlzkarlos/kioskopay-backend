import { HttpContextToken } from '@angular/common/http';

/** Evita que el interceptor global muestre un toast cuando la vista maneja el error. */
export const SILENT_ERROR = new HttpContextToken<boolean>(() => false);
