import { Component, inject } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';
import { Session } from './session.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink],
  template: `
    <header>
      <a routerLink="/" class="logo">Calma WorkSpace</a>
      <nav>
        @if (!s.token) { <a routerLink="/connexion">Connexion</a> <a routerLink="/inscription">Inscription</a> }
        @if (s.role === 'GERANT') { <a routerLink="/salles">Salles</a> <a routerLink="/agents">Agents</a> }
        @if (s.role === 'CLIENT') { <a routerLink="/recherche">Trouver une salle</a> <a routerLink="/mes-reservations">Mes réservations</a> }
      </nav>
      @if (s.token) { <span>{{ s.nom }}</span> <button (click)="s.fermer()">Se déconnecter</button> }
    </header>
    <main><router-outlet /></main>`,
})
export class AppComponent {
  s = inject(Session);
}
