import { Component, inject, OnInit } from '@angular/core';
import { CommonConstant } from '../../constant/common-contant';
import { AuthService } from '../../service/auth-service';

@Component({
  selector: 'app-login',
  imports: [],
  templateUrl: './login.html',
  styleUrl: './login.scss',
})
export class Login implements OnInit {

  private authService = inject(AuthService)

  ngOnInit(): void {
    this.authService.loginGoogle(window.location.href)
  }
}
