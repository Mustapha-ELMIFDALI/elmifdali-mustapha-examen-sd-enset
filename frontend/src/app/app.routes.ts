import { Routes } from '@angular/router';
import { Beneficiaries } from './pages/beneficiaries';
import { Transfers } from './pages/transfers';
import { Assistant } from './pages/assistant';

export const routes: Routes = [
  { path: '', redirectTo: 'beneficiaires', pathMatch: 'full' },
  { path: 'beneficiaires', component: Beneficiaries },
  { path: 'virements', component: Transfers },
  { path: 'assistant', component: Assistant }
];
