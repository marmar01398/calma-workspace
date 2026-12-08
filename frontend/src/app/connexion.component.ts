import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { Router, RouterLink } from '@angular/router';
import { Session } from './session.service';
import { message } from './ui';

@Component({
  selector: 'app-connexion',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <section class="auth-carte">
      <p class="marque">Calma<span>WorkSpace</span></p>
      <div>
        <h1>Connexion</h1>
        <p class="doux">Accédez à votre espace de réservation.</p>
      </div>
      <form class="formulaire" (ngSubmit)="envoyer()">
        <label class="champ"><span>Email</span>
          <input name="email" type="email" autocomplete="username" [(ngModel)]="email" required></label>
        <label class="champ"><span>Mot de passe</span>
          <input name="mdp" type="password" autocomplete="current-password" [(ngModel)]="motDePasse" required></label>
        @if (erreur) { <p class="alerte erreur" role="alert">{{ erreur }}</p> }
        <button class="bouton" [disabled]="envoi">Se connecter</button>
      </form>
      <p class="doux">Pas encore de compte ? <a routerLink="/inscription">Créer un compte</a></p>
    </section>`,
})
export class ConnexionComponent {
  private http = inject(HttpClient);
  private router = inject(Router);
  private session = inject(Session);
  email = '';
  motDePasse = '';
  erreur = '';
  envoi = false;

  envoyer() {
    this.erreur = '';
    this.envoi = true;
    this.http.post<any>('/api/auth/connexion', { email: this.email, motDePasse: this.motDePasse }).subscribe({
      next: (s) => {
        this.session.ouvrir(s);
        this.router.navigate(['/accueil']);
      },
      error: (e) => {
        this.erreur = message(e);
        this.envoi = false;
      },
    });
  }
}
