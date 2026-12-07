import { Routes } from '@angular/router';
import { ConnexionComponent } from './connexion.component';
import { InscriptionComponent } from './inscription.component';
import { AccueilComponent } from './accueil.component';
import { acces } from './guards';
import { RechercheComponent } from './recherche.component';
import { ReservationComponent } from './reservation.component';
import { MesReservationsComponent } from './mes-reservations.component';
import { ProfilComponent } from './profil.component';

export const routes: Routes = [
  { path: 'connexion', component: ConnexionComponent },
  { path: 'inscription', component: InscriptionComponent },
  { path: 'accueil', component: AccueilComponent, canActivate: [acces()] },
  { path: 'recherche', component: RechercheComponent, canActivate: [acces('CLIENT')] },
  { path: 'reserver', component: ReservationComponent, canActivate: [acces('CLIENT')] },
  { path: 'mes-reservations', component: MesReservationsComponent, canActivate: [acces('CLIENT')] },
  { path: 'profil', component: ProfilComponent, canActivate: [acces('CLIENT')] },
  { path: '', pathMatch: 'full', redirectTo: 'accueil' },
  { path: '**', redirectTo: 'accueil' },
];
