import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { message } from './ui';

@Component({
  selector: 'app-inscription',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <section class="auth-carte">
      <p class="marque">Calma<span>WorkSpace</span></p>
      <div>
        <h1>Créer un compte</h1>
        <p class="doux">Réservez une salle pour réviser, travailler ou vous réunir.</p>
      </div>
      @if (cree) {
        <p class="alerte ok" role="status">Compte créé. Vous pouvez maintenant vous connecter.</p>
        <a class="bouton" routerLink="/connexion">Se connecter</a>
      } @else {
        <form class="formulaire" (ngSubmit)="envoyer()">
          <label class="champ"><span>Nom</span><input name="nom" autocomplete="name" [(ngModel)]="f.nom" required></label>
          <label class="champ"><span>Email</span>
            <input name="email" type="email" autocomplete="email" [(ngModel)]="f.email" required></label>
          <label class="champ"><span>Mot de passe (8 caractères minimum)</span>
            <input name="mdp" type="password" minlength="8" autocomplete="new-password" [(ngModel)]="f.motDePasse" required></label>
          <label class="champ"><span>Profil</span>
            <select name="profil" [(ngModel)]="f.profil">
              @for (p of profils; track p.v) { <option [value]="p.v">{{ p.l }}</option> }
            </select>
          </label>
          @if (erreur) { <p class="alerte erreur" role="alert">{{ erreur }}</p> }
          <button class="bouton" [disabled]="envoi">Créer mon compte</button>
        </form>
        <p class="doux">Déjà inscrit ? <a routerLink="/connexion">Se connecter</a></p>
      }
    </section>`,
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
  cree = false;
  erreur = '';
  envoi = false;

  envoyer() {
    this.erreur = '';
    this.envoi = true;
    this.http.post('/api/auth/inscription', this.f).subscribe({
      next: () => (this.cree = true),
      error: (e) => {
        this.erreur = message(e);
        this.envoi = false;
      },
    });
  }
}
