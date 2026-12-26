import { Component, inject, input, OnInit } from '@angular/core';
import { AuthService } from '../../service/auth-service';

@Component({
  selector: 'app-social-auth-success',
  imports: [],
  templateUrl: './auth-success.html',
  styleUrl: './auth-success.scss',
})
export class SocialAuthSuccess implements OnInit {
  jwt = input.required<string>();
  redirectUrl = input.required<string>();

  private authService = inject(AuthService);

  ngOnInit() {
    this.authService.saveJwt(this.jwt());

    if (this.authService.isLoggedIn()) {
      location.assign(this.redirectUrl());
    }
  }
}
