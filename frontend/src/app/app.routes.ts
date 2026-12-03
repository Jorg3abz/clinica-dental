import { Routes } from '@angular/router';
import { HomeComponent } from './home.component';
import { AuthPageComponent } from './auth-page.component';

export const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'cuenta', component: AuthPageComponent },
  { path: '**', redirectTo: '' }
];
