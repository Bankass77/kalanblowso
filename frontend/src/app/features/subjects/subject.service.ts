import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export interface SubjectView {
  id: string;
  code: string;
  libelle: string;
  obligatoire: boolean;
  actif: boolean;
  etablissementId: string;
}

export interface CoefficientView {
  id: string;
  programLevelId: string;
  subjectId: string;
  coefficient: number;
}

@Injectable({ providedIn: 'root' })
export class SubjectService {
  private readonly http = inject(HttpClient);

  getSubjects(etablissementId: string) {
    return this.http.get<SubjectView[]>(`/api/subjects?etablissementId=${encodeURIComponent(etablissementId)}`);
  }

  createSubject(body: any) {
    return this.http.post('/api/subjects', body);
  }

  updateSubject(id: string, body: any) {
    return this.http.put(`/api/subjects/${id}`, body);
  }

  deleteSubject(id: string) {
    return this.http.delete(`/api/subjects/${id}`);
  }

  getCoefficients(programId: string, levelId: string) {
    return this.http.get<CoefficientView[]>(`/api/programs/${programId}/levels/${levelId}/coefficients`);
  }

  createCoefficient(programId: string, levelId: string, body: any) {
    return this.http.post(`/api/programs/${programId}/levels/${levelId}/coefficients`, body);
  }

  deleteCoefficient(programId: string, levelId: string, subjectId: string) {
    return this.http.delete(`/api/programs/${programId}/levels/${levelId}/coefficients/${subjectId}`);
  }
}
