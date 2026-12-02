import { Routes } from '@angular/router';
import { InscriptionComponent } from './inscription.component';
import { ConnexionComponent } from './connexion.component';
import { AccueilComponent } from './accueil.component';
import { acces } from './guards';
import { AgentsComponent } from './agents.component';
import { SallesComponent } from './salles.component';
import { RechercheComponent } from './recherche.component';

export const routes: Routes = [
  { path: 'inscription', component: InscriptionComponent },
  { path: 'connexion', component: ConnexionComponent },
  { path: 'accueil', component: AccueilComponent, canActivate: [acces()] },
  { path: 'agents', component: AgentsComponent, canActivate: [acces('GERANT')] },
  { path: 'salles', component: SallesComponent, canActivate: [acces('GERANT')] },
  { path: 'recherche', component: RechercheComponent, canActivate: [acces('CLIENT')] },
  { path: '', pathMatch: 'full', redirectTo: 'accueil' },
];
