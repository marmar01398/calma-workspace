import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { TYPES, aujourdhui, dateLongue, dt, heure, message } from './ui';

@Component({
  selector: 'app-paiements',
  standalone: true,
  imports: [FormsModule],
  template: `
    <header class="entete no-print">
      <h1>Paiements</h1>
      <p class="doux">Réservations confirmées qui n'ont pas encore été payées.</p>
    </header>
    @if (recu) {
      <section class="carte recu" aria-label="Reçu de paiement">
        <h2>Reçu n° {{ recu.numero }}</h2>
        <dl>
          <dt>Client</dt><dd>{{ recu.client }}</dd>
          <dt>Salle</dt><dd>{{ recu.salle }}</dd>
          <dt>Réservation</dt><dd>{{ dateLongue(recu.jour) }}, de {{ heure(recu.debut) }} à {{ heure(recu.fin) }}</dd>
          <dt>Montant payé</dt><dd><strong>{{ dt(recu.montant) }}</strong></dd>
          <dt>Date du paiement</dt><dd>{{ dateLongue(recu.datePaiement) }}</dd>
        </dl>
        <div class="meta no-print">
          <button class="bouton" (click)="imprimer()">Imprimer le reçu</button>
          <button class="bouton secondaire" (click)="recu = null">Fermer</button>
        </div>
      </section>
    }
    @if (choix) {
      <form class="carte formulaire no-print" style="margin-bottom: 1.5rem" (ngSubmit)="enregistrer()">
        <h2>Encaisser la réservation de {{ choix.client }}</h2>
        <p class="doux">{{ choix.salle }}, {{ dateLongue(choix.jour) }}, de {{ heure(choix.debut) }} à {{ heure(choix.fin) }}</p>
        <div class="rangee">
          <label class="champ"><span>Montant (DT)</span>
            <input name="montant" type="number" min="0.001" step="any" [(ngModel)]="montant" required></label>
          <label class="champ"><span>Date du paiement</span>
            <input name="date" type="date" [(ngModel)]="date" required></label>
        </div>
        @if (erreur) { <p class="alerte erreur" role="alert">{{ erreur }}</p> }
        <div class="meta">
          <button class="bouton" [disabled]="envoi">Enregistrer le paiement</button>
          <button type="button" class="bouton secondaire" (click)="choix = null">Annuler</button>
        </div>
      </form>
    }
    <div class="tableau no-print">
      @if (liste.length === 0) {
        <p class="vide">Aucune réservation à encaisser.</p>
      } @else {
        <table>
          <tr><th>Client</th><th>Salle</th><th>Réservation</th><th>Prix</th><th></th></tr>
          @for (r of liste; track r.id) {
            <tr>
              <td>{{ r.client }}</td>
              <td>{{ r.salle }}<br><small class="doux">{{ types[r.type] }}</small></td>
              <td>{{ dateLongue(r.jour) }}<br><small class="doux">{{ heure(r.debut) }} à {{ heure(r.fin) }}</small></td>
              <td>{{ dt(r.prix) }}</td>
              <td><button class="bouton petit" (click)="encaisser(r)">Encaisser</button></td>
            </tr>
          }
        </table>
      }
    </div>`,
})
export class PaiementsComponent implements OnInit {
  private http = inject(HttpClient);
  liste: any[] = [];
  choix: any = null;
  recu: any = null;
  montant: number | null = null;
  date = aujourdhui();
  envoi = false;
  erreur = '';
  types = TYPES;
  dateLongue = dateLongue;
  heure = heure;
  dt = dt;

  ngOnInit() {
    this.charger();
  }

  charger() {
    this.http.get<any[]>('/api/paiements/a-payer').subscribe({
      next: (l) => (this.liste = l),
      error: (e) => (this.erreur = message(e)),
    });
  }

  encaisser(r: any) {
    this.choix = r;
    this.montant = r.prix;
    this.date = aujourdhui();
    this.erreur = '';
  }

  enregistrer() {
    this.erreur = '';
    this.envoi = true;
    this.http.post<any>('/api/paiements', { reservationId: this.choix.id, montant: this.montant, datePaiement: this.date }).subscribe({
      next: (r) => {
        this.recu = r;
        this.choix = null;
        this.envoi = false;
        this.charger();
      },
      error: (e) => {
        this.erreur = message(e);
        this.envoi = false;
      },
    });
  }

  imprimer() {
    window.print();
  }
}
