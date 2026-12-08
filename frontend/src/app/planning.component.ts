import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { TYPES, aujourdhui, dateLongue, heure, message } from './ui';

@Component({
  selector: 'app-planning',
  standalone: true,
  imports: [FormsModule],
  template: `
    <header class="entete">
      <h1>Planning du jour</h1>
      <p class="doux">{{ dateLongue(jour) }}</p>
    </header>
    <div class="carte rangee" style="margin-bottom: 1.5rem">
      <label class="champ"><span>Jour</span>
        <input name="jour" type="date" [(ngModel)]="jour" (ngModelChange)="charger()"></label>
    </div>
    @if (erreur) { <p class="alerte erreur" role="alert">{{ erreur }}</p> }
    @for (r of liste; track r.id) {
      <article class="carte creneau">
        <div class="heure"><strong>{{ heure(r.debut) }}</strong><small>{{ heure(r.fin) }}</small></div>
        <div>
          <h3>{{ r.client }}</h3>
          <p class="doux">{{ r.salle }}, {{ types[r.type] }}, {{ r.nbParticipants }} personne(s)</p>
        </div>
        <span class="badge" [class.ok]="r.paye" [class.attente]="!r.paye">{{ r.paye ? 'Payé' : 'À payer' }}</span>
      </article>
    } @empty {
      <p class="vide">Aucune réservation ce jour-là.</p>
    }`,
})
export class PlanningComponent implements OnInit {
  private http = inject(HttpClient);
  jour = aujourdhui();
  liste: any[] = [];
  erreur = '';
  types = TYPES;
  dateLongue = dateLongue;
  heure = heure;

  ngOnInit() {
    this.charger();
  }

  charger() {
    if (!this.jour) return;
    this.erreur = '';
    this.http.get<any[]>('/api/planning', { params: { jour: this.jour } }).subscribe({
      next: (l) => (this.liste = l),
      error: (e) => (this.erreur = message(e)),
    });
  }
}
