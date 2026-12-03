import { Injectable, signal } from '@angular/core';
import { AuthResponse, Patient } from './models';

@Injectable({ providedIn: 'root' })
export class AuthService {
  readonly user = signal<Patient | null>(this.readUser());
  token(): string | null { return localStorage.getItem('clinica_token'); }
  save(response: AuthResponse): void {
    localStorage.setItem('clinica_token', response.token);
    localStorage.setItem('clinica_user', JSON.stringify(response.user));
    this.user.set(response.user);
  }
  logout(): void { localStorage.removeItem('clinica_token'); localStorage.removeItem('clinica_user'); this.user.set(null); }
  private readUser(): Patient | null {
    try { const value = localStorage.getItem('clinica_user'); return value ? JSON.parse(value) as Patient : null; }
    catch { return null; }
  }
}
