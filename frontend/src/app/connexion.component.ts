import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { Router, RouterLink } from '@angular/router';
import { Session } from './session.service';

@Component({
  selector: 'app-connexion',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <h2>Connexion</h2>
    <form (ngSubmit)="envoyer()">
      <label>Email <input name="email" type="email" [(ngModel)]="email" required></label>
      <label>Mot de passe <input name="mdp" type="password" [(ngModel)]="motDePasse" required></label>
      <button>Se connecter</button>
    </form>
    @if (erreur) { <p class="erreur">{{ erreur }}</p> }
    <p>Pas encore de compte ? <a routerLink="/inscription">Créer un compte</a></p>`,
})
export class ConnexionComponent {
  private http = inject(HttpClient);
  private router = inject(Router);
  private session = inject(Session);
  email = '';
  motDePasse = '';
  erreur = '';

  envoyer() {
    this.erreur = '';
    this.http.post<any>('/api/auth/connexion', { email: this.email, motDePasse: this.motDePasse }).subscribe({
      next: (s) => {
        this.session.ouvrir(s);
        this.router.navigate([s.role === 'GERANT' ? '/salles' : s.role === 'CLIENT' ? '/recherche' : '/accueil']);
      },
      error: (e) => (this.erreur = e.error?.message ?? 'Erreur inattendue'),
    });
  }
}
