import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface EstablishmentView {
  id: string;
  code: string;
  nom: string;
}

@Injectable({ providedIn: 'root' })
export class EstablishmentService {
  private readonly http = inject(HttpClient);

  list(): Observable<EstablishmentView[]> {
    return this.http.get<EstablishmentView[]>('/bff/home/establishments');
  }
}
