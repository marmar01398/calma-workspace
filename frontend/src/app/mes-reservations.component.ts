import { Component, OnInit, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

const TYPES: Record<string, string> = {
  REVISION_PERSONNELLE: 'révision personnelle',
  TACHE_PERSONNELLE: 'tâche personnelle',
  REUNION: 'réunion',
  FORMATION_GROUPE: 'formation de groupe',
};

@Component({
  selector: 'app-mes-reservations',
  standalone: true,
  template: `
    <h2>Mes réservations</h2>
    <h3>À venir</h3>
    @for (r of avenir; track r.id) { <p class="salle">{{ ligne(r) }}</p> }
    @empty { <p>Aucune réservation à venir.</p> }
    <h3>Passées</h3>
    @for (r of passees; track r.id) { <p class="salle">{{ ligne(r) }}</p> }
    @empty { <p>Aucune réservation passée.</p> }`,
})
export class MesReservationsComponent implements OnInit {
  private http = inject(HttpClient);
  avenir: any[] = [];
  passees: any[] = [];

  ngOnInit() {
    this.http.get<any[]>('/api/reservations/mes').subscribe((rs) => {
      const maintenant = new Date();
      const fini = (r: any) => new Date(`${r.jour}T${r.fin}`) < maintenant;
      this.avenir = rs.filter((r) => !fini(r)).reverse();
      this.passees = rs.filter(fini);
    });
  }

  ligne(r: any) {
    return `${r.jour}, ${r.debut.slice(0, 5)} à ${r.fin.slice(0, 5)}, ${r.salle} (${TYPES[r.type]}, ${r.nbParticipants} personne(s))`;
  }
}
