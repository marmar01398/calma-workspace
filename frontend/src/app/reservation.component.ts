import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { ActivatedRoute, RouterLink } from '@angular/router';

@Component({
  selector: 'app-reservation',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <h2>Réserver {{ nom }}</h2>
    <p>Le {{ jour }}, de {{ debut }} à {{ fin }}</p>
    <form (ngSubmit)="reserver()">
      <label>Type de réservation
        <select name="type" [(ngModel)]="type">
          @for (t of types; track t.v) { <option [value]="t.v">{{ t.l }}</option> }
        </select>
      </label>
      <button>Confirmer la réservation</button>
    </form>
    @if (message) { <p class="ok">{{ message }} <a routerLink="/mes-reservations">Voir mes réservations</a></p> }
    @if (erreur) { <p class="erreur">{{ erreur }}</p> }`,
})
export class ReservationComponent {
  private http = inject(HttpClient);
  private q = inject(ActivatedRoute).snapshot.queryParams;
  salleId = this.q['salleId'];
  nom = this.q['nom'];
  jour = this.q['jour'];
  debut = this.q['debut'];
  fin = this.q['fin'];
  types = [
    { v: 'REVISION_PERSONNELLE', l: 'Révision personnelle' },
    { v: 'TACHE_PERSONNELLE', l: 'Tâche personnelle' },
  ];
  type = 'REVISION_PERSONNELLE';
  message = '';
  erreur = '';

  reserver() {
    this.message = this.erreur = '';
    const f = { salleId: Number(this.salleId), jour: this.jour, debut: this.debut, fin: this.fin, type: this.type };
    this.http.post('/api/reservations', f).subscribe({
      next: () => (this.message = 'Réservation confirmée.'),
      error: (e) => (this.erreur = e.error?.message ?? 'Erreur inattendue'),
    });
  }
}
