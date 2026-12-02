import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-recherche',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <h2>Trouver une salle</h2>
    <form (ngSubmit)="chercher()">
      <label>Date <input name="jour" type="date" [(ngModel)]="jour" required></label>
      <label>Début <input name="debut" type="time" [(ngModel)]="debut" required></label>
      <label>Fin <input name="fin" type="time" [(ngModel)]="fin" required></label>
      <label>Nombre de personnes <input name="nb" type="number" min="1" [(ngModel)]="nb" required></label>
      <button>Rechercher</button>
    </form>
    @if (erreur) { <p class="erreur">{{ erreur }}</p> }
    @if (resultats) {
      @for (s of resultats; track s.id) {
        <article class="salle">
          <strong>{{ s.nom }}</strong>, {{ s.type?.nom }}, {{ s.capacite }} places
          @if (s.equipements) { <div>{{ s.equipements }}</div> }
          <a [routerLink]="['/reserver']"
             [queryParams]="{ salleId: s.id, nom: s.nom, jour: critere.jour, debut: critere.debut, fin: critere.fin, nb: critere.nb }">Réserver cette salle</a>
        </article>
      } @empty {
        <p>Aucune salle ne correspond à ce créneau. Essayez un autre horaire ou moins de personnes.</p>
      }
    }`,
})
export class RechercheComponent {
  private http = inject(HttpClient);
  jour = '';
  debut = '09:00';
  fin = '11:00';
  nb = 1;
  resultats: any[] | null = null;
  erreur = '';
  critere: any = {};

  chercher() {
    this.erreur = '';
    this.resultats = null;
    const params = { jour: this.jour, debut: this.debut, fin: this.fin, nb: this.nb };
    this.critere = params;
    this.http.get<any[]>('/api/disponibilites', { params }).subscribe({
      next: (r) => (this.resultats = r),
      error: (e) => (this.erreur = e.error?.message ?? 'Erreur inattendue'),
    });
  }
}
