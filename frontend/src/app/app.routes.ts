import { Routes } from '@angular/router';
import { InscriptionComponent } from './inscription.component';
import { ConnexionComponent } from './connexion.component';
import { AccueilComponent } from './accueil.component';
import { acces } from './guards';

export const routes: Routes = [
  { path: 'inscription', component: InscriptionComponent },
  { path: 'connexion', component: ConnexionComponent },
  { path: 'accueil', component: AccueilComponent, canActivate: [acces()] },
  { path: '', pathMatch: 'full', redirectTo: 'accueil' },
];
