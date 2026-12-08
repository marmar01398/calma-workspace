import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { message } from './ui';

@Component({
  selector: 'app-agents',
  standalone: true,
  imports: [FormsModule],
  template: `
    <header class="entete"><h1>Agents</h1><p class="doux">Créez le compte d'un agent de suivi ou de paiement.</p></header>
    <form class="carte formulaire" style="max-width: 30rem" (ngSubmit)="creer()">
      <label class="champ"><span>Nom</span><input name="nom" [(ngModel)]="f.nom" required></label>
      <label class="champ"><span>Email</span><input name="email" type="email" [(ngModel)]="f.email" required></label>
      <label class="champ"><span>Mot de passe provisoire (8 caractères minimum)</span>
        <input name="mdp" type="password" minlength="8" [(ngModel)]="f.motDePasse" required></label>
      <label class="champ"><span>Rôle</span>
        <select name="role" [(ngModel)]="f.role">
          <option value="AGENT_SUIVI">Agent de suivi (accueil et planning)</option>
          <option value="AGENT_PAIEMENT">Agent de paiement (encaissement)</option>
        </select>
      </label>
      @if (ok) { <p class="alerte ok" role="status">{{ ok }}</p> }
      @if (erreur) { <p class="alerte erreur" role="alert">{{ erreur }}</p> }
      <button class="bouton">Créer le compte</button>
    </form>`,
})
export class AgentsComponent {
  private http = inject(HttpClient);
  f = { nom: '', email: '', motDePasse: '', role: 'AGENT_SUIVI' };
  ok = '';
  erreur = '';

  creer() {
    this.ok = this.erreur = '';
    this.http.post<any>('/api/agents', this.f).subscribe({
      next: (a) => {
        this.ok = `Compte créé pour ${a.nom}. Communiquez-lui son email et son mot de passe provisoire.`;
        this.f = { nom: '', email: '', motDePasse: '', role: 'AGENT_SUIVI' };
      },
      error: (e) => (this.erreur = message(e)),
    });
  }
}
