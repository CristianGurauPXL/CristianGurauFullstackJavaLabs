import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';

import { AuthService } from '../services/auth.service';

/**
 * Adds the logged-in user and role to every outgoing request.
 * A request is immutable, so it is cloned with the extra headers.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const user = inject(AuthService).user();

  if (!user) {
    return next(req);
  }

  return next(
    req.clone({
      setHeaders: {
        'X-USER': user.username,
        'X-ROLE': user.role
      }
    })
  );
};
