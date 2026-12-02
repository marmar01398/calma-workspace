import { Injectable, inject } from '@angular/core';
import { Router } from '@angular/router';

const INACTIVITE_MS = 15 * 60 * 1000;

@Injectable({ providedIn: 'root' })
export class Session {
  private router = inject(Router);
  private minuteur: any;

  get token() { return sessionStorage.getItem('token'); }
  get role() { return sessionStorage.getItem('role'); }
  get nom() { return sessionStorage.getItem('nom'); }

  ouvrir(s: { token: string; role: string; nom: string }) {
    sessionStorage.setItem('token', s.token);
    sessionStorage.setItem('role', s.role);
    sessionStorage.setItem('nom', s.nom);
    this.armer();
  }

  renouveler(token: string) {
    sessionStorage.setItem('token', token);
    this.armer();
  }

  fermer() {
    clearTimeout(this.minuteur);
    sessionStorage.clear();
    this.router.navigate(['/connexion']);
  }

  /** La session se ferme après 15 minutes sans requête. */
  private armer() {
    clearTimeout(this.minuteur);
    this.minuteur = setTimeout(() => this.fermer(), INACTIVITE_MS);
  }
}
