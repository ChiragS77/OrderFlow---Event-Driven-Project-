import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, catchError, throwError } from 'rxjs';
import { environment } from '../../environments/environment';
import { AuthService } from './auth.service';

type Params = Record<string, string | number | boolean>;

@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);
  private auth = inject(AuthService);
  private readonly base = environment.apiUrl;

  get<T>(path: string, params?: Params): Observable<T> {
    return this.handle(this.http.get<T>(`${this.base}${path}`, { params, withCredentials: true }));
  }

  post<T>(path: string, body: unknown = {}): Observable<T> {
    return this.handle(this.http.post<T>(`${this.base}${path}`, body, { withCredentials: true }));
  }

  put<T>(path: string, body: unknown): Observable<T> {
    return this.handle(this.http.put<T>(`${this.base}${path}`, body, { withCredentials: true }));
  }

  delete<T>(path: string): Observable<T> {
    return this.handle(this.http.delete<T>(`${this.base}${path}`, { withCredentials: true }));
  }

  // one place for "session expired": a 401 while logged in sends you to the login page
  private handle<T>(request: Observable<T>): Observable<T> {
    return request.pipe(
      catchError((err: HttpErrorResponse) => {
        if (err.status === 401 && this.auth.isLoggedIn()) {
          this.auth.clearSession();
        }
        return throwError(() => err);
      })
    );
  }
}