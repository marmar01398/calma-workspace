import { Component, inject } from '@angular/core';
import { Session } from './session.service';

const LIBELLES: Record<string, string> = {
  CLIENT: 'client',
  GERANT: 'gérant',
  AGENT_SUIVI: 'agent de suivi',
  AGENT_PAIEMENT: 'agent de paiement',
};

@Component({
  selector: 'app-accueil',
  standalone: true,
  template: `<h2>Bienvenue {{ session.nom }}</h2><p>Vous êtes connecté en tant que {{ libelle }}.</p>`,
})
export class AccueilComponent {
  session = inject(Session);
  libelle = LIBELLES[this.session.role ?? ''];
}
