import { Component, inject } from '@angular/core';
import { AuthService } from '../../core/auth.service';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { CartService } from '../../features/cart/cart.service';

@Component({
  imports: [RouterLink,RouterLinkActive],
  selector: 'app-navbar',
  styleUrl: './navbar.css',
  templateUrl: './navbar.html',
})
export class Navbar {
    auth = inject(AuthService);
    cart = inject(CartService);

}
