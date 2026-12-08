import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { message } from './ui';

@Component({
  selector: 'app-parametres',
  standalone: true,
  imports: [FormsModule],
  template: `
    <header class="entete">
      <h1>Tarifs et règles</h1>
      <p class="doux">Les changements s'appliquent aux nouvelles réservations. Les réservations déjà confirmées ne changent pas.</p>
    </header>
    @if (erreur) { <p class="alerte erreur" role="alert">{{ erreur }}</p> }
    @if (ok) { <p class="alerte ok" role="status">{{ ok }}</p> }
    <form class="carte formulaire" (ngSubmit)="enregistrerRegles()">
      <h2>Règles de réservation</h2>
      <div class="rangee">
        <label class="champ"><span>Durée maximale (minutes)</span>
          <input name="max" type="number" min="1" [(ngModel)]="regles.dureeMaxMinutes" required></label>
        <label class="champ"><span>Temps entre deux réservations (minutes)</span>
          <input name="bat" type="number" min="1" [(ngModel)]="regles.battementMinutes" required></label>
        <button class="bouton">Enregistrer les règles</button>
      </div>
    </form>
    <h2 class="espace">Tarifs par type de salle</h2>
    <div class="tableau">
      <table>
        <tr><th>Type</th><th>Prix par heure (DT)</th><th>Prix par jour (DT)</th><th></th></tr>
        @for (t of types; track t.id) {
          <tr>
            <td><strong>{{ t.nom }}</strong></td>
            <td><input type="number" min="0.001" step="any" [(ngModel)]="t.tarifHeure" [attr.aria-label]="'Prix par heure, ' + t.nom"></td>
            <td><input type="number" min="0.001" step="any" [(ngModel)]="t.tarifJour" [attr.aria-label]="'Prix par jour, ' + t.nom"></td>
            <td><button class="bouton petit" type="button" (click)="enregistrerTarifs(t)">Enregistrer</button></td>
          </tr>
        }
      </table>
    </div>`,
})
export class ParametresComponent implements OnInit {
  private http = inject(HttpClient);
  regles: any = { dureeMaxMinutes: 240, battementMinutes: 15 };
  types: any[] = [];
  ok = '';
  erreur = '';

  ngOnInit() {
    this.http.get<any>('/api/regles').subscribe((r) => (this.regles = r));
    this.http.get<any[]>('/api/salles/types').subscribe((t) => (this.types = t));
  }

  enregistrerRegles() {
    this.reinitialiser();
    this.http.put('/api/regles', this.regles).subscribe({
      next: () => (this.ok = 'Règles enregistrées.'),
      error: (e) => (this.erreur = message(e)),
    });
  }

  enregistrerTarifs(t: any) {
    this.reinitialiser();
    this.http.put(`/api/salles/types/${t.id}/tarifs`, { tarifHeure: t.tarifHeure, tarifJour: t.tarifJour }).subscribe({
      next: () => (this.ok = `Tarifs du type « ${t.nom} » enregistrés.`),
      error: (e) => (this.erreur = message(e)),
    });
  }

  private reinitialiser() {
    this.ok = this.erreur = '';
  }
}
