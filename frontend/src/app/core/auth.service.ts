import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { catchError, finalize, firstValueFrom, of, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { LoginRequest, RegisterRequest, User } from './model';


@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);
  private readonly base = `${environment.apiUrl}/auth`;

  // the logged-in user, or null
  private readonly _user = signal<User | null>(null);

  readonly user = this._user.asReadonly();
  readonly isLoggedIn = computed(() => this._user() !== null);
  readonly isAdmin = computed(() => this._user()?.role === 'ADMIN');

  login(request: LoginRequest) {
    return this.http
      .post<User>(`${this.base}/login`, request, { withCredentials: true })
      .pipe(tap(user => this._user.set(user)));
  }

  register(request: RegisterRequest) {
    return this.http
      .post<User>(`${this.base}/register`, request, { withCredentials: true })
      .pipe(tap(user => this._user.set(user)));
  }

  logout() {
    this.http
      .post<void>(`${this.base}/logout`, {}, { withCredentials: true })
      .pipe(finalize(() => this.clearSession()))
      .subscribe({ error: () => {} });
  }

  // runs once when the app starts: "am I still logged in?"
  loadCurrentUser(): Promise<void> {
    return firstValueFrom(
      this.http.get<User>(`${this.base}/me`, { withCredentials: true }).pipe(
        tap(user => this._user.set(user)),
        catchError(() => {
          this._user.set(null);
          return of(null);
        })
      )
    ).then(() => undefined);
  }

  clearSession() {
    this._user.set(null);
    this.router.navigate(['/login']);
  }
}