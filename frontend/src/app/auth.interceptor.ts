import { HttpInterceptorFn, HttpResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, tap, throwError } from 'rxjs';
import { Session } from './session.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const session = inject(Session);
  const requete = session.token
    ? req.clone({ setHeaders: { Authorization: `Bearer ${session.token}` } })
    : req;
  return next(requete).pipe(
    tap((e) => {
      if (e instanceof HttpResponse && e.headers.has('X-New-Token')) {
        session.renouveler(e.headers.get('X-New-Token')!);
      }
    }),
    catchError((err) => {
      if (err.status === 401 && !req.url.includes('/connexion')) session.fermer();
      return throwError(() => err);
    }),
  );
};
