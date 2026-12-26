import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface AbsenceView {
  id: string;
  enrollmentId: string;
  status: string;
  date: string;
}

export interface CreateAbsencePayload {
  enrollmentId: string;
  learnerId: string;
  status: string;
  date: string;
}

@Injectable({ providedIn: 'root' })
export class AbsenceService {
  private readonly http = inject(HttpClient);

  getAbsences(): Observable<AbsenceView[]> {
    return this.http.get<AbsenceView[]>('/api/attendance');
  }

  getAbsencesForLearner(learnerId: string): Observable<AbsenceView[]> {
    return this.http.get<AbsenceView[]>(`/bff/home/absences?learnerId=${encodeURIComponent(learnerId)}`);
  }

  createAbsence(payload: CreateAbsencePayload): Observable<unknown> {
    return this.http.post('/api/attendance', payload);
  }
}
