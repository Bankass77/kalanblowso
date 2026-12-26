import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export interface UserView {
  id: string;
  login: string;
  actif: boolean;
}

@Injectable({ providedIn: 'root' })
export class UserService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api/1/users';

  getUsers(): Promise<UserView[]> {
    return (this.http.get<UserView[]>(this.apiUrl).toPromise() ?? Promise.resolve([])) as Promise<UserView[]>;
  }
}
