import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export interface ClassView {
  id: string;
  codeClasse: string;
  niveauOrdre: number;
  actif: boolean;
  anneeScolaire: string;
}

@Injectable({ providedIn: 'root' })
export class ClassService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/bff/api/1/school-classes';

  getClasses(): Promise<ClassView[]> {
    return (this.http.get<ClassView[]>(this.apiUrl).toPromise() ?? Promise.resolve([])) as Promise<ClassView[]>;
  }
}
