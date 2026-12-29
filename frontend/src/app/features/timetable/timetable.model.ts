export interface TimetableSlot {
  id: string;
  startTime: string;
  endTime: string;
  subjectLabel: string;
  teacherId?: string | null;
  roomId: string;
  status: 'PLANNED' | 'CANCELLED' | 'MOVED' | string;
  movedNote?: string | null;
}

export interface TeacherView {
  id: string;
  nom: string;
  prenoms: string;
  email: string;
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
