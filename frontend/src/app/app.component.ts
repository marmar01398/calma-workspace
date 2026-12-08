import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { Session } from './session.service';
import { ROLES } from './ui';

const TOUS = ['CLIENT', 'GERANT', 'AGENT_SUIVI', 'AGENT_PAIEMENT'];

/** Menu de la barre latérale : chaque rôle ne voit que ses pages. */
const LIENS = [
  { roles: TOUS, chemin: '/accueil', libelle: 'Accueil' },
  { roles: ['CLIENT'], chemin: '/recherche', libelle: 'Trouver une salle' },
  { roles: ['CLIENT'], chemin: '/mes-reservations', libelle: 'Mes réservations' },
  { roles: ['CLIENT'], chemin: '/profil', libelle: 'Mon profil' },
  { roles: ['GERANT'], chemin: '/salles', libelle: 'Salles' },
  { roles: ['GERANT'], chemin: '/parametres', libelle: 'Tarifs et règles' },
  { roles: ['GERANT'], chemin: '/agents', libelle: 'Agents' },
  { roles: ['GERANT', 'AGENT_SUIVI'], chemin: '/planning', libelle: 'Planning du jour' },
  { roles: ['GERANT', 'AGENT_PAIEMENT'], chemin: '/paiements', libelle: 'Paiements' },
];

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <div class="app" [class.auth]="!s.token">
      @if (s.token) {
        <aside class="barre">
          <a class="marque" routerLink="/accueil">Calma<span>WorkSpace</span></a>
          <nav aria-label="Navigation principale">
            @for (l of liens; track l.chemin) {
              <a [routerLink]="l.chemin" routerLinkActive="actif">{{ l.libelle }}</a>
            }
          </nav>
          <div class="profil">
            <strong>{{ s.nom }}</strong>
            <small>{{ roles[s.role ?? ''] }}</small>
            <button class="lien" (click)="s.fermer()">Se déconnecter</button>
          </div>
        </aside>
      }
      <main><router-outlet /></main>
    </div>`,
})
export class AppComponent {
  s = inject(Session);
  roles = ROLES;

  get liens() {
    return LIENS.filter((l) => l.roles.includes(this.s.role ?? ''));
  }
}
