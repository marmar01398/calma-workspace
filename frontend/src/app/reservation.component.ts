import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { TYPES, dateLongue, dt, heure, message } from './ui';

@Component({
  selector: 'app-reservation',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <header class="entete">
      <h1>Réserver {{ nom }}</h1>
      <p class="doux">{{ dateLongue(jour) }}, de {{ heure(debut) }} à {{ heure(fin) }}</p>
    </header>
    @if (confirme) {
      <section class="carte formulaire">
        <p class="alerte ok" role="status">Réservation confirmée. Montant à régler sur place : {{ dt(prix?.montant) }}.</p>
        <div class="meta">
          <a class="bouton" routerLink="/mes-reservations">Voir mes réservations</a>
          <a class="bouton secondaire" routerLink="/recherche">Nouvelle recherche</a>
        </div>
      </section>
    } @else {
      <div class="deux">
        <form class="carte formulaire" (ngSubmit)="reserver()">
          <label class="champ"><span>Type de réservation</span>
            <select name="type" [(ngModel)]="type">
              @for (t of types; track t.v) { <option [value]="t.v">{{ t.l }}</option> }
            </select>
          </label>
          @if (groupe) {
            <label class="champ"><span>Nombre de participants</span>
              <input name="nb" type="number" min="2" [(ngModel)]="nbParticipants" required></label>
          }
          @if (erreur) { <p class="alerte erreur" role="alert">{{ erreur }}</p> }
          <div class="meta">
            <button class="bouton" [disabled]="envoi || !prix">Confirmer la réservation</button>
            <a class="bouton secondaire" routerLink="/recherche">Annuler</a>
          </div>
        </form>
        <aside class="carte resume">
          <h2>Récapitulatif</h2>
          @if (prix) {
            <dl>
              <dt>Salle</dt><dd>{{ nom }}</dd>
              <dt>Heures facturées</dt><dd>{{ prix.heures }} h</dd>
              <dt>Tarif appliqué</dt><dd>{{ prix.tarif === 'JOUR' ? 'Journalier' : 'À l\\'heure' }}</dd>
            </dl>
            <p class="total">{{ dt(prix.montant) }}</p>
          } @else if (!erreur) {
            <p class="doux">Calcul du prix en cours...</p>
          }
        </aside>
      </div>
    }`,
})
export class ReservationComponent implements OnInit {
  private http = inject(HttpClient);
  private router = inject(Router);
  private q = inject(ActivatedRoute).snapshot.queryParams;
  salleId = this.q['salleId'];
  nom = this.q['nom'];
  jour = this.q['jour'];
  debut = this.q['debut'];
  fin = this.q['fin'];
  types = Object.entries(TYPES).map(([v, l]) => ({ v, l }));
  type = 'REVISION_PERSONNELLE';
  nbParticipants = Math.max(2, Number(this.q['nb'] ?? 2));
  prix: any = null;
  confirme = false;
  envoi = false;
  erreur = '';
  dateLongue = dateLongue;
  heure = heure;
  dt = dt;

  get groupe() {
    return this.type === 'REUNION' || this.type === 'FORMATION_GROUPE';
  }

  ngOnInit() {
    if (!this.salleId) {
      this.router.navigate(['/recherche']);
      return;
    }
    const params = { salleId: this.salleId, jour: this.jour, debut: this.debut, fin: this.fin };
    this.http.get<any>('/api/reservations/prix', { params }).subscribe({
      next: (p) => (this.prix = p),
      error: (e) => (this.erreur = message(e)),
    });
  }

  reserver() {
    this.erreur = '';
    this.envoi = true;
    const f = {
      salleId: Number(this.salleId), jour: this.jour, debut: this.debut, fin: this.fin, type: this.type,
      nbParticipants: this.groupe ? Number(this.nbParticipants) : null,
    };
    this.http.post('/api/reservations', f).subscribe({
      next: () => (this.confirme = true),
      error: (e) => {
        this.erreur = message(e);
        this.envoi = false;
      },
    });
  }
}
