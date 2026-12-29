import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { TimetableSlot } from './timetable.model';
import { TeacherView } from './timetable.model';

export interface CreateTimetablePayload {
  classId: string;
  dayDate: string;
  startTime: string;
  endTime: string;
  subjectId: string;
  subjectLabel: string;
  teacherId?: string | null;
  roomId?: string | null;
  period?: string | null;
  status?: string;
}

export interface UpdateTimetablePayload {
  classId: string;
  dayDate: string;
  startTime: string;
  endTime: string;
  subjectId: string;
  subjectLabel: string;
  teacherId?: string | null;
  roomId?: string | null;
  period?: string | null;
}

export interface MoveTimetablePayload {
  newDayDate: string;
  newStartTime: string;
  newEndTime: string;
  newRoomId?: string | null;
  newPeriod?: string | null;
  movedNote?: string | null;
}

export interface DuplicateWeekPayload {
  sourceWeekStart: string;
  targetStart: string;
  targetEnd: string;
  excludedWeekStarts: string; // dates séparées par des virgules, ex: "2026-12-21,2026-12-28"
}

export interface TimetableSlotView {
  id: string;
  startTime: string;
  endTime: string;
  subjectLabel: string;
  teacherId?: string | null;
  roomId: string;
  status: string;
  movedNote?: string | null;
}

@Injectable({ providedIn: 'root' })
export class TimetableApi {
  private readonly http = inject(HttpClient);

  /* --- Lecture élève/parent (déjà existant) --- */
  getDay(learnerId: string, date: string): Observable<TimetableSlot[]> {
    return this.http.get<TimetableSlot[]>('/bff/home/timetable', { params: { learnerId, date } });
  }

  /* --- Lecture admin par classe --- */
  getClassSchedule(classId: string, from: string, to: string): Observable<TimetableSlotView[]> {
    return this.http.get<TimetableSlotView[]>(`/api/school-classes/${classId}/timetable`, {
      params: new HttpParams({ fromObject: { from, to } })
    });
  }

  /* --- CRUD créneaux --- */
  createSlot(classId: string, payload: CreateTimetablePayload): Observable<{ id: string }> {
    return this.http.post<{ id: string }>(`/api/school-classes/${classId}/timetable`, payload);
  }

  updateSlot(id: string, payload: UpdateTimetablePayload): Observable<void> {
    return this.http.put<void>(`/api/timetables/${id}`, payload);
  }

  deleteSlot(id: string): Observable<void> {
    return this.http.delete<void>(`/api/timetables/${id}`);
  }

  cancelSlot(id: string): Observable<void> {
    return this.http.post<void>(`/api/timetables/${id}/cancel`, {});
  }

  reactivateSlot(id: string): Observable<void> {
    return this.http.post<void>(`/api/timetables/${id}/reactivate`, {});
  }

  moveSlot(id: string, payload: MoveTimetablePayload): Observable<void> {
    return this.http.post<void>(`/api/timetables/${id}/move`, payload);
  }

  /* --- Duplication de semaine --- */
  duplicatePreview(classId: string, payload: DuplicateWeekPayload): Observable<any> {
    return this.http.post(`/api/school-classes/${classId}/timetable/duplicate/preview`, {
      ...payload,
      excludedWeekStarts: payload.excludedWeekStarts.split(',').map(s => s.trim()).filter(Boolean)
    });
  }

  duplicateExecute(classId: string, payload: DuplicateWeekPayload): Observable<any> {
    return this.http.post(`/api/school-classes/${classId}/timetable/duplicate`, {
      ...payload,
      excludedWeekStarts: payload.excludedWeekStarts.split(',').map(s => s.trim()).filter(Boolean)
    });
  }

  /* --- Référentiels pour le formulaire admin --- */
  listTeachers(): Observable<TeacherView[]> {
    return this.http.get<TeacherView[]>('/api/teaching/teachers');
  }
}
