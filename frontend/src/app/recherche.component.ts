import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { aujourdhui, message } from './ui';

@Component({
  selector: 'app-recherche',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <header class="entete">
      <h1>Trouver une salle</h1>
      <p class="doux">
        Le centre est ouvert de 8 h à 20 h.
        @if (dureeMax) { Une réservation dure {{ dureeMax / 60 }} h au maximum. }
      </p>
    </header>
    <form class="carte rangee" (ngSubmit)="chercher()">
      <label class="champ"><span>Date</span><input name="jour" type="date" [min]="auj" [(ngModel)]="jour" required></label>
      <label class="champ"><span>Début</span><input name="debut" type="time" [(ngModel)]="debut" required></label>
      <label class="champ"><span>Fin</span><input name="fin" type="time" [(ngModel)]="fin" required></label>
      <label class="champ"><span>Personnes</span><input name="nb" type="number" min="1" [(ngModel)]="nb" required></label>
      <button class="bouton">Rechercher</button>
    </form>
    @if (erreur) { <p class="alerte erreur espace" role="alert">{{ erreur }}</p> }
    @if (resultats) {
      <h2 class="espace">{{ resultats.length }} salle(s) disponible(s)</h2>
      @if (resultats.length === 0) {
        <p class="vide">Aucune salle ne correspond à ce créneau. Essayez un autre horaire, une autre date ou moins de personnes.</p>
      }
      <div class="grille">
        @for (s of resultats; track s.id) {
          <article class="carte salle-carte">
            <h3>{{ s.nom }}</h3>
            <div class="meta"><span class="badge">{{ s.type?.nom }}</span><span class="badge">{{ s.capacite }} places</span></div>
            @if (s.equipements) { <p class="doux">{{ s.equipements }}</p> }
            <a class="bouton" [routerLink]="['/reserver']"
               [queryParams]="{ salleId: s.id, nom: s.nom, jour: critere.jour, debut: critere.debut, fin: critere.fin, nb: critere.nb }">Choisir cette salle</a>
          </article>
        }
      </div>
    }`,
})
export class RechercheComponent implements OnInit {
  private http = inject(HttpClient);
  auj = aujourdhui();
  jour = aujourdhui();
  debut = '09:00';
  fin = '11:00';
  nb = 1;
  dureeMax = 0;
  critere: any = {};
  resultats: any[] | null = null;
  erreur = '';

  ngOnInit() {
    this.http.get<any>('/api/regles').subscribe((r) => (this.dureeMax = r.dureeMaxMinutes));
  }

  chercher() {
    this.erreur = '';
    this.resultats = null;
    const params = { jour: this.jour, debut: this.debut, fin: this.fin, nb: this.nb };
    this.critere = params;
    this.http.get<any[]>('/api/disponibilites', { params }).subscribe({
      next: (r) => (this.resultats = r),
      error: (e) => (this.erreur = message(e)),
    });
  }
}
