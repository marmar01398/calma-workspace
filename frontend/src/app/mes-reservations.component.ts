import { Component, OnInit, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { NgTemplateOutlet } from '@angular/common';
import { RouterLink } from '@angular/router';
import { TYPES, dateLongue, dt, heure, message } from './ui';

@Component({
  selector: 'app-mes-reservations',
  standalone: true,
  imports: [RouterLink, NgTemplateOutlet],
  template: `
    <header class="entete"><h1>Mes réservations</h1></header>
    @if (erreur) { <p class="alerte erreur" role="alert">{{ erreur }}</p> }
    <h2>À venir</h2>
    @for (r of avenir; track r.id) { <ng-container [ngTemplateOutlet]="carte" [ngTemplateOutletContext]="{ r: r }" /> }
    @empty {
      <p class="vide">Aucune réservation à venir. <a routerLink="/recherche">Trouver une salle</a></p>
    }
    <h2 class="espace">Passées</h2>
    @for (r of passees; track r.id) { <ng-container [ngTemplateOutlet]="carte" [ngTemplateOutletContext]="{ r: r }" /> }
    @empty { <p class="vide">Aucune réservation passée.</p> }

    <ng-template #carte let-r="r">
      <article class="carte creneau">
        <div class="heure"><strong>{{ heure(r.debut) }}</strong><small>{{ heure(r.fin) }}</small></div>
        <div>
          <h3>{{ r.salle }}</h3>
          <p class="doux">{{ dateLongue(r.jour) }}, {{ types[r.type] }}, {{ r.nbParticipants }} personne(s)</p>
        </div>
        <span class="badge ok">{{ dt(r.prix) }}</span>
      </article>
    </ng-template>`,
})
export class MesReservationsComponent implements OnInit {
  private http = inject(HttpClient);
  avenir: any[] = [];
  passees: any[] = [];
  erreur = '';
  types = TYPES;
  dateLongue = dateLongue;
  heure = heure;
  dt = dt;

  ngOnInit() {
    this.http.get<any[]>('/api/reservations/mes').subscribe({
      next: (rs) => {
        const maintenant = new Date();
        const fini = (r: any) => new Date(`${r.jour}T${r.fin}`) < maintenant;
        this.avenir = rs.filter((r) => !fini(r)).reverse();
        this.passees = rs.filter(fini);
      },
      error: (e) => (this.erreur = message(e)),
    });
  }
}
