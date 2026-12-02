import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-salles',
  standalone: true,
  imports: [FormsModule],
  template: `
    <h2>Salles</h2>
    <form (ngSubmit)="enregistrer()">
      <label>Nom <input name="nom" [(ngModel)]="f.nom" required></label>
      <label>Capacité <input name="cap" type="number" min="1" [(ngModel)]="f.capacite" required></label>
      <label>Type
        <select name="type" [(ngModel)]="f.typeId" required>
          @for (t of types; track t.id) { <option [ngValue]="t.id">{{ t.nom }}</option> }
        </select>
      </label>
      <label>Équipements <input name="eq" [(ngModel)]="f.equipements"></label>
      <button>{{ edition ? 'Enregistrer les modifications' : 'Ajouter la salle' }}</button>
      @if (edition) { <button type="button" (click)="annuler()">Annuler</button> }
    </form>
    @if (erreur) { <p class="erreur">{{ erreur }}</p> }
    <table>
      <tr><th>Nom</th><th>Type</th><th>Capacité</th><th>Équipements</th><th></th></tr>
      @for (s of salles; track s.id) {
        <tr>
          <td>{{ s.nom }}</td><td>{{ s.type?.nom }}</td><td>{{ s.capacite }}</td><td>{{ s.equipements }}</td>
          <td><button (click)="modifier(s)">Modifier</button> <button (click)="supprimer(s)">Supprimer</button></td>
        </tr>
      }
    </table>`,
})
export class SallesComponent implements OnInit {
  private http = inject(HttpClient);
  salles: any[] = [];
  types: any[] = [];
  f: any = this.vide();
  edition: number | null = null;
  erreur = '';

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
      error: (e) => (this.erreur = e.error?.message ?? 'Erreur inattendue'),
    });
  }

  modifier(s: any) {
    this.edition = s.id;
    this.f = { nom: s.nom, capacite: s.capacite, typeId: s.type?.id, equipements: s.equipements ?? '' };
  }

  supprimer(s: any) {
    this.erreur = '';
    this.http.delete(`/api/salles/${s.id}`).subscribe({
      next: () => this.charger(),
      error: (e) => (this.erreur = e.error?.message ?? 'Erreur inattendue'),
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
