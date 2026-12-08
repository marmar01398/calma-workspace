import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { message } from './ui';

@Component({
  selector: 'app-profil',
  standalone: true,
  imports: [FormsModule],
  template: `
    <header class="entete"><h1>Mon profil</h1><p class="doux">Choisissez le profil qui vous correspond le mieux.</p></header>
    <form class="carte formulaire" style="max-width: 26rem" (ngSubmit)="enregistrer()">
      <label class="champ"><span>Profil</span>
        <select name="profil" [(ngModel)]="profil">
          @for (p of profils; track p.v) { <option [value]="p.v">{{ p.l }}</option> }
        </select>
      </label>
      @if (ok) { <p class="alerte ok" role="status">Profil mis à jour.</p> }
      @if (erreur) { <p class="alerte erreur" role="alert">{{ erreur }}</p> }
      <button class="bouton">Enregistrer</button>
    </form>`,
})
export class ProfilComponent {
  private http = inject(HttpClient);
  profils = [
    { v: 'ETUDIANT', l: 'Étudiant' },
    { v: 'ELEVE_SECONDAIRE', l: 'Élève du secondaire' },
    { v: 'DEVELOPPEUR', l: 'Développeur' },
    { v: 'ENTREPRENEUR', l: 'Entrepreneur' },
  ];
  profil = 'ETUDIANT';
  ok = false;
  erreur = '';

  enregistrer() {
    this.ok = false;
    this.erreur = '';
    this.http.put('/api/auth/profil', { profil: this.profil }).subscribe({
      next: () => (this.ok = true),
      error: (e) => (this.erreur = message(e)),
    });
  }
}
