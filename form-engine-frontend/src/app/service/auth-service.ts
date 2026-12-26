import { Injectable } from '@angular/core';
import { JwtData, JwtUtil } from '../util/jwt-util';
import { CommonConstant } from '../constant/common-contant';

@Injectable({
  providedIn: 'root',
})
export class AuthService {

  getJwt(): string | null {
    return localStorage.getItem('jwt');
  }

  getJwtData(): JwtData | null {
    const jwtToken = localStorage.getItem('jwt');

    return jwtToken === null ? null : JwtUtil.decodeJwt(jwtToken);
  }

  isLoggedIn(): boolean {
    return localStorage.getItem('jwt') !== null;
  }

  isJwtExpired(): boolean {
    const jwtToken = localStorage.getItem('jwt');

    if (jwtToken === null) {
      return false;
    }

    const jwtData = JwtUtil.decodeJwt(jwtToken);

    const currTime = Date.now();
    const jwtExpTime = (jwtData.exp ?? 0) * 1000;

    return jwtExpTime < currTime;
  }

  saveJwt(jwt: string): void {
    localStorage.setItem('jwt', jwt);
  }

  loginGoogle(redirectUrl: string) {
    const returnUrl = encodeURIComponent(`${window.location.origin}/auth-success`);

    const url = `${CommonConstant.SERVER_URL}api/v1/auth/oauth2/login/google?returnUrl=${returnUrl}&redirectUrl=${encodeURIComponent(redirectUrl)}`;

    location.assign(url)
  }
}
