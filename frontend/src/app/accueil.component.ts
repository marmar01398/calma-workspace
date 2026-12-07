import { Component, OnInit, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { Session } from './session.service';
import { aujourdhui, dateLongue } from './ui';

const ACTIONS = [
  { roles: ['CLIENT'], chemin: '/recherche', titre: 'Trouver une salle', texte: 'Cherchez une salle libre selon la date, l\'horaire et le nombre de personnes.' },
  { roles: ['CLIENT'], chemin: '/mes-reservations', titre: 'Mes réservations', texte: 'Retrouvez vos réservations à venir et passées.' },
  { roles: ['CLIENT'], chemin: '/profil', titre: 'Mon profil', texte: 'Changez votre profil (étudiant, développeur...).' },
  { roles: ['GERANT'], chemin: '/salles', titre: 'Salles', texte: 'Ajoutez, modifiez ou supprimez les salles du centre.' },
  { roles: ['GERANT'], chemin: '/parametres', titre: 'Tarifs et règles', texte: 'Fixez les prix, la durée maximale et le temps entre deux réservations.' },
  { roles: ['GERANT'], chemin: '/agents', titre: 'Agents', texte: 'Créez les comptes des agents de suivi et de paiement.' },
  { roles: ['GERANT', 'AGENT_SUIVI'], chemin: '/planning', titre: 'Planning du jour', texte: 'Préparez l\'accueil des clients.' },
  { roles: ['GERANT', 'AGENT_PAIEMENT'], chemin: '/paiements', titre: 'Paiements', texte: 'Enregistrez un paiement et remettez le reçu.' },
];

@Component({
  selector: 'app-accueil',
  standalone: true,
  imports: [RouterLink],
  template: `
    <header class="entete">
      <p class="surtitre">{{ dateLongue(auj) }}</p>
      <h1>Bonjour {{ session.nom }}</h1>
    </header>
    @if (info) { <p class="alerte ok">{{ info }}</p> }
    <div class="grille espace">
      @for (a of actions; track a.chemin) {
        <a class="carte action" [routerLink]="a.chemin"><h3>{{ a.titre }}</h3><p>{{ a.texte }}</p></a>
      }
    </div>`,
})
export class AccueilComponent implements OnInit {
  private http = inject(HttpClient);
  session = inject(Session);
  auj = aujourdhui();
  dateLongue = dateLongue;
  info = '';
  actions = ACTIONS.filter((a) => a.roles.includes(this.session.role ?? ''));

  ngOnInit() {
    if (this.session.role === 'AGENT_SUIVI') {
      this.http.get<any[]>('/api/planning').subscribe((l) => (this.info = `${l.length} réservation(s) aujourd'hui.`));
    } else if (this.session.role === 'AGENT_PAIEMENT') {
      this.http.get<any[]>('/api/paiements/a-payer').subscribe((l) => (this.info = `${l.length} réservation(s) à encaisser.`));
    }
  }
}
