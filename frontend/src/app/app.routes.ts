import { Routes } from '@angular/router';
import { ConnexionComponent } from './connexion.component';
import { InscriptionComponent } from './inscription.component';
import { AccueilComponent } from './accueil.component';
import { acces } from './guards';
import { RechercheComponent } from './recherche.component';
import { ReservationComponent } from './reservation.component';
import { MesReservationsComponent } from './mes-reservations.component';
import { ProfilComponent } from './profil.component';
import { ParametresComponent } from './parametres.component';
import { SallesComponent } from './salles.component';
import { AgentsComponent } from './agents.component';
import { PlanningComponent } from './planning.component';
import { PaiementsComponent } from './paiements.component';

export const routes: Routes = [
  { path: 'connexion', component: ConnexionComponent },
  { path: 'inscription', component: InscriptionComponent },
  { path: 'accueil', component: AccueilComponent, canActivate: [acces()] },
  { path: 'recherche', component: RechercheComponent, canActivate: [acces('CLIENT')] },
  { path: 'reserver', component: ReservationComponent, canActivate: [acces('CLIENT')] },
  { path: 'mes-reservations', component: MesReservationsComponent, canActivate: [acces('CLIENT')] },
  { path: 'profil', component: ProfilComponent, canActivate: [acces('CLIENT')] },
  { path: 'parametres', component: ParametresComponent, canActivate: [acces('GERANT')] },
  { path: 'salles', component: SallesComponent, canActivate: [acces('GERANT')] },
  { path: 'agents', component: AgentsComponent, canActivate: [acces('GERANT')] },
  { path: 'planning', component: PlanningComponent, canActivate: [acces('AGENT_SUIVI', 'GERANT')] },
  { path: 'paiements', component: PaiementsComponent, canActivate: [acces('AGENT_PAIEMENT', 'GERANT')] },
  { path: '', pathMatch: 'full', redirectTo: 'accueil' },
  { path: '**', redirectTo: 'accueil' },
];
