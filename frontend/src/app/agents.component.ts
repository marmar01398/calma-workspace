import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-agents',
  standalone: true,
  imports: [FormsModule],
  template: `
    <h2>Créer un compte agent</h2>
    <form (ngSubmit)="creer()">
      <label>Nom <input name="nom" [(ngModel)]="f.nom" required></label>
      <label>Email <input name="email" type="email" [(ngModel)]="f.email" required></label>
      <label>Mot de passe provisoire (8 caractères minimum)
        <input name="mdp" type="password" minlength="8" [(ngModel)]="f.motDePasse" required></label>
      <label>Rôle
        <select name="role" [(ngModel)]="f.role">
          <option value="AGENT_SUIVI">Agent de suivi</option>
          <option value="AGENT_PAIEMENT">Agent de paiement</option>
        </select>
      </label>
      <button>Créer le compte</button>
    </form>
    @if (message) { <p class="ok">{{ message }}</p> }
    @if (erreur) { <p class="erreur">{{ erreur }}</p> }`,
})
export class AgentsComponent {
  private http = inject(HttpClient);
  f = { nom: '', email: '', motDePasse: '', role: 'AGENT_SUIVI' };
  message = '';
  erreur = '';

  creer() {
    this.message = this.erreur = '';
    this.http.post<any>('/api/agents', this.f).subscribe({
      next: (a) => {
        this.message = `Compte créé pour ${a.nom}. Communiquez-lui son email et son mot de passe provisoire.`;
        this.f = { nom: '', email: '', motDePasse: '', role: 'AGENT_SUIVI' };
      },
      error: (e) => (this.erreur = e.error?.message ?? 'Erreur inattendue'),
    });
  }
}
