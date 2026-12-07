import { Routes } from '@angular/router';
import { ConnexionComponent } from './connexion.component';
import { InscriptionComponent } from './inscription.component';
import { AccueilComponent } from './accueil.component';
import { acces } from './guards';

export const routes: Routes = [
  { path: 'connexion', component: ConnexionComponent },
  { path: 'inscription', component: InscriptionComponent },
  { path: 'accueil', component: AccueilComponent, canActivate: [acces()] },
  { path: '', pathMatch: 'full', redirectTo: 'accueil' },
  { path: '**', redirectTo: 'accueil' },
];
