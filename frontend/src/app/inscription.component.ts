import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-inscription',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <h2>Créer un compte</h2>
    <form (ngSubmit)="envoyer()">
      <label>Nom <input name="nom" [(ngModel)]="f.nom" required></label>
      <label>Email <input name="email" type="email" [(ngModel)]="f.email" required></label>
      <label>Mot de passe (8 caractères minimum)
        <input name="mdp" type="password" minlength="8" [(ngModel)]="f.motDePasse" required></label>
      <label>Profil
        <select name="profil" [(ngModel)]="f.profil">
          @for (p of profils; track p.v) { <option [value]="p.v">{{ p.l }}</option> }
        </select>
      </label>
      <button>Créer mon compte</button>
    </form>
    @if (message) { <p class="ok">{{ message }}</p> }
    @if (erreur) { <p class="erreur">{{ erreur }}</p> }
    <p>Déjà inscrit ? <a routerLink="/connexion">Se connecter</a></p>`,
})
export class InscriptionComponent {
  private http = inject(HttpClient);
  profils = [
    { v: 'ETUDIANT', l: 'Étudiant' },
    { v: 'ELEVE_SECONDAIRE', l: 'Élève du secondaire' },
    { v: 'DEVELOPPEUR', l: 'Développeur' },
    { v: 'ENTREPRENEUR', l: 'Entrepreneur' },
  ];
  f = { nom: '', email: '', motDePasse: '', profil: 'ETUDIANT' };
  message = '';
  erreur = '';

  envoyer() {
    this.message = this.erreur = '';
    this.http.post('/api/auth/inscription', this.f).subscribe({
      next: () => (this.message = 'Compte créé. Vous pouvez maintenant vous connecter.'),
      error: (e) => (this.erreur = e.error?.message ?? 'Erreur inattendue'),
    });
  }
}
