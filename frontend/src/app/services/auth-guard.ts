import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { map } from 'rxjs';
import { AuthService, RolUsuario } from './auth';

export const authGuard: CanActivateFn = (route, state) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const allowedRoles = route.data['roles'] as RolUsuario[] | undefined;

  return auth.validateSession().pipe(
    map((usuario) => {
      if (!usuario) {
        return router.createUrlTree(['/login'], {
          queryParams: { returnUrl: state.url },
        });
      }
      if (allowedRoles && !allowedRoles.includes(usuario.rol)) {
        return router.parseUrl(auth.defaultRoute());
      }
      return true;
    }),
  );
};

export const guestGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  return auth.validateSession().pipe(
    map((usuario) => usuario ? router.parseUrl(auth.defaultRoute()) : true),
  );
};
