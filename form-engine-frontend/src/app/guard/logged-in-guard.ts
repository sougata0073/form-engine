import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../service/auth-service';
import { inject } from '@angular/core';

export const loggedInGuard: CanActivateFn = (route, state) => {
  const authService = inject(AuthService);

  if (authService.isJwtExpired()) {
    authService.loginGoogle(window.location.href);
    return false;
  }

  if (authService.isLoggedIn()) {
    return true;
  }

  authService.loginGoogle(window.location.href);
  return false;
};
