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
