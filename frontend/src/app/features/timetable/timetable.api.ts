import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { TimetableSlot } from './timetable.model';

@Injectable({ providedIn: 'root' })
export class TimetableApi {
  private readonly http = inject(HttpClient);

  getDay(learnerId: string, date: string): Observable<TimetableSlot[]> {
    return this.http.get<TimetableSlot[]>('/bff/home/timetable', { params: { learnerId, date } });
  }
}
