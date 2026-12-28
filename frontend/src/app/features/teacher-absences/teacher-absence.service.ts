import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface TeacherAbsenceView {
  id: string;
  teacherId: string;
  startDate: string;
  endDate: string;
  reason: string;
  status: string;
}

@Injectable({ providedIn: 'root' })
export class TeacherAbsenceService {
  private readonly http = inject(HttpClient);
  listAll(): Observable<TeacherAbsenceView[]> { return this.http.get<TeacherAbsenceView[]>('/bff/api/teacher-absences'); }
  declare(payload: { teacherId: string; startDate: string; endDate: string; reason: string }): Observable<unknown> {
    return this.http.post('/bff/api/teacher-absences', payload);
  }
  updateStatus(id: string, status: string): Observable<unknown> {
    return this.http.patch(`/bff/api/teacher-absences/${id}/status?status=${encodeURIComponent(status)}`, {});
  }
  remove(id: string): Observable<unknown> { return this.http.delete(`/bff/api/teacher-absences/${id}`); }
}
