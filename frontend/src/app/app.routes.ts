import { Routes } from '@angular/router';
import { InscriptionComponent } from './inscription.component';

export const routes: Routes = [
  { path: 'inscription', component: InscriptionComponent },
  { path: '', pathMatch: 'full', redirectTo: 'inscription' },
];
