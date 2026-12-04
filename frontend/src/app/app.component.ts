import { CommonModule } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterOutlet } from '@angular/router';
import { filter } from 'rxjs';
import { ApiService } from './api.service';
import { AuthService } from './auth.service';
import { ClinicInfo } from './models';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink],
  template: `
    <header class="topbar" *ngIf="showPublicChrome()">
      <a class="brand" routerLink="/" aria-label="DepuraDent, inicio"><span class="brand-mark">✳</span><span>DepuraDent<span class="brand-dot">.</span></span></a>
      <nav class="nav-links"><a routerLink="/" fragment="servicios">Servicios</a><a routerLink="/" fragment="equipo">Nuestro equipo</a><a href="#contacto">Contacto</a></nav>
      <div class="nav-actions"><a class="login-link" routerLink="/cuenta">{{ auth.user() ? 'Mi cuenta' : 'Iniciar sesión' }}</a><a class="button button-dark nav-cta" routerLink="/cuenta">{{ auth.user() ? 'Bienvenido' : 'Agenda tu cita' }} <span>↗</span></a></div>
    </header>
    <router-outlet />
    <footer id="contacto" class="footer" *ngIf="showPublicChrome()">
      <div class="footer-main"><a class="brand" routerLink="/"><span class="brand-mark">✳</span><span>DepuraDent<span class="brand-dot">.</span></span></a><p>Odontología cercana para<br>sonreír sea lo más fácil del día.</p></div>
      <div><span class="footer-label">ENCUÉNTRANOS</span><p>{{ clinic()?.address ?? 'Consulta nuestra ubicación' }}</p></div>
      <div><span class="footer-label">ESCRÍBENOS</span><p>{{ clinic()?.phone ?? '' }}<br>{{ clinic()?.email ?? '' }}</p></div>
      <div><span class="footer-label">HORARIO</span><p>{{ clinic()?.hours ?? '' }}</p></div>
      <div class="footer-bottom">© 2026 {{ clinic()?.name ?? 'Clínica Dental Lima' }} <span>Hecho con cuidado, para ti. <b>♥</b></span></div>
    </footer>
  `
})
export class AppComponent implements OnInit {
  readonly auth = inject(AuthService);
  readonly clinic = signal<ClinicInfo | null>(null);
  private readonly router = inject(Router);
  private readonly api = inject(ApiService);
  private readonly currentPath = signal(this.router.url);
  readonly showPublicChrome = computed(() => !(this.auth.user()?.role === 'ADMINISTRADOR' && this.currentPath().startsWith('/cuenta')));

  ngOnInit(): void {
    this.router.events.pipe(filter((event): event is NavigationEnd => event instanceof NavigationEnd))
      .subscribe(event => this.currentPath.set(event.urlAfterRedirects));
    this.api.clinic().subscribe({ next: value => this.clinic.set(value) });
  }
}
