import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface UserView {
  id: string;
  login: string;
  actif: boolean;
}

export interface CreateUserPayload {
  login: string;
  passwordHash: string;
  actorId: string;
  reason: string;
  operation: string;
}

export interface UpdateUserPayload {
  login?: string;
  actif?: boolean;
}

@Injectable({ providedIn: 'root' })
export class UserService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/bff/api/1/users';

  getUsers(): Observable<UserView[]> {
    return this.http.get<UserView[]>(this.apiUrl);
  }

  createUser(payload: CreateUserPayload): Observable<unknown> {
    return this.http.post(this.apiUrl, payload);
  }

  updateUser(id: string, payload: UpdateUserPayload): Observable<unknown> {
    return this.http.put(`${this.apiUrl}/${id}`, payload);
  }

  deleteUser(id: string): Observable<unknown> {
    return this.http.delete(`${this.apiUrl}/${id}`);
  }
}
