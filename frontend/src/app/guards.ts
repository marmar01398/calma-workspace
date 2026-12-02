import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Session } from './session.service';

/** Page privée : connexion obligatoire, et rôles autorisés si on en donne. */
export const acces = (...roles: string[]): CanActivateFn => () => {
  const session = inject(Session);
  const router = inject(Router);
  if (!session.token) return router.createUrlTree(['/connexion']);
  return roles.length === 0 || roles.includes(session.role!) ? true : router.createUrlTree(['/accueil']);
};
