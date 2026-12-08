import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { dt, message } from './ui';

@Component({
  selector: 'app-salles',
  standalone: true,
  imports: [FormsModule],
  template: `
    <header class="entete"><h1>Salles</h1><p class="doux">Les salles proposées aux clients.</p></header>
    <form class="carte formulaire" (ngSubmit)="enregistrer()">
      <h2>{{ edition ? 'Modifier la salle' : 'Ajouter une salle' }}</h2>
      <div class="rangee">
        <label class="champ"><span>Nom</span><input name="nom" [(ngModel)]="f.nom" required></label>
        <label class="champ"><span>Capacité</span><input name="cap" type="number" min="1" [(ngModel)]="f.capacite" required></label>
        <label class="champ"><span>Type</span>
          <select name="type" [(ngModel)]="f.typeId" required>
            @for (t of types; track t.id) { <option [ngValue]="t.id">{{ t.nom }}</option> }
          </select>
        </label>
        <label class="champ"><span>Équipements</span><input name="eq" [(ngModel)]="f.equipements"></label>
      </div>
      @if (erreur) { <p class="alerte erreur" role="alert">{{ erreur }}</p> }
      <div class="meta">
        <button class="bouton">{{ edition ? 'Enregistrer les modifications' : 'Ajouter la salle' }}</button>
        @if (edition) { <button type="button" class="bouton secondaire" (click)="annuler()">Annuler</button> }
      </div>
    </form>
    <h2 class="espace">{{ salles.length }} salle(s)</h2>
    <div class="grille">
      @for (s of salles; track s.id) {
        <article class="carte salle-carte">
          <h3>{{ s.nom }}</h3>
          <div class="meta"><span class="badge">{{ s.type?.nom }}</span><span class="badge">{{ s.capacite }} places</span></div>
          <p class="doux">{{ dt(s.type?.tarifHeure) }} par heure, {{ dt(s.type?.tarifJour) }} par jour</p>
          @if (s.equipements) { <p class="doux">{{ s.equipements }}</p> }
          <div class="meta">
            <button class="bouton petit secondaire" (click)="modifier(s)">Modifier</button>
            <button class="bouton petit danger" (click)="supprimer(s)">Supprimer</button>
          </div>
        </article>
      } @empty { <p class="vide">Aucune salle pour le moment.</p> }
    </div>`,
})
export class SallesComponent implements OnInit {
  private http = inject(HttpClient);
  salles: any[] = [];
  types: any[] = [];
  f: any = this.vide();
  edition: number | null = null;
  erreur = '';
  dt = dt;

  ngOnInit() {
    this.http.get<any[]>('/api/salles/types').subscribe((t) => (this.types = t));
    this.charger();
  }

  charger() {
    this.http.get<any[]>('/api/salles').subscribe((s) => (this.salles = s));
  }

  enregistrer() {
    this.erreur = '';
    const requete = this.edition
      ? this.http.put(`/api/salles/${this.edition}`, this.f)
      : this.http.post('/api/salles', this.f);
    requete.subscribe({
      next: () => { this.annuler(); this.charger(); },
      error: (e) => (this.erreur = message(e)),
    });
  }

  modifier(s: any) {
    this.edition = s.id;
    this.f = { nom: s.nom, capacite: s.capacite, typeId: s.type?.id, equipements: s.equipements ?? '' };
  }

  supprimer(s: any) {
    if (!confirm(`Supprimer la salle « ${s.nom} » ?`)) return;
    this.erreur = '';
    this.http.delete(`/api/salles/${s.id}`).subscribe({
      next: () => this.charger(),
      error: (e) => (this.erreur = message(e)),
    });
  }

  annuler() {
    this.edition = null;
    this.f = this.vide();
  }

  private vide() {
    return { nom: '', capacite: 1, typeId: null, equipements: '' };
  }
}
