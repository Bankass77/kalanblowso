import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { SelectModule } from 'primeng/select';
import { InputTextModule } from 'primeng/inputtext';
import { DialogModule } from 'primeng/dialog';
import { TagModule } from 'primeng/tag';
import { TimetableCardComponent } from './timetable-card';
import { DashboardCardComponent } from '../../shared/dashboard-card.component';
import { TimetableApi, CreateTimetablePayload, UpdateTimetablePayload, MoveTimetablePayload, DuplicateWeekPayload, TimetableSlotView } from './timetable.api';
import { TeacherView } from './timetable.model';
import { Observable } from 'rxjs';
import { ClassService, ClassView } from '../classes/class.service';
import { SubjectService, SubjectView } from '../subjects/subject.service';
import { RoleService } from '../../core/role.service';
import { LearnerContextService } from '../../core/learner-context.service';

@Component({
  selector: 'app-timetable-page',
  standalone: true,
  imports: [CommonModule, FormsModule, ButtonModule, SelectModule, InputTextModule, DialogModule, TagModule, TimetableCardComponent],
  templateUrl: './timetable.page.html',
  styleUrl: './timetable.page.scss'
})
export class TimetablePage {
  private readonly api = inject(TimetableApi);
  private readonly classService = inject(ClassService);
  private readonly subjectService = inject(SubjectService);
  private readonly roleService = inject(RoleService);
  readonly learnerContext = inject(LearnerContextService);

  get isAdmin() { return this.roleService.currentRole === 'ADMIN'; }
  get isLearner() { return this.roleService.currentRole === 'ELEVE' || this.roleService.currentRole === 'PARENT'; }

  /* ---------- Etat admin ---------- */
  classes: ClassView[] = [];
  classesLoaded = false;
  selectedClassId: string | null = null;
  weekStart = signal<string>('');
  slots: TimetableSlotView[] = [];
  loading = false;
  error = '';
  successMessage = '';

  get slotsByDay() { return this.groupByDay(this.slots); }

  /* Référentiels formulaire */
  subjects: SubjectView[] = [];
  subjectsLoaded = false;
  teachers: TeacherView[] = [];
  teachersLoaded = false;

  /* Formulaire création/édition */
  showForm = false;
  editingSlotId: string | null = null;
  form: Partial<CreateTimetablePayload & { id?: string }> = {
    classId: '', dayDate: '', startTime: '', endTime: '',
    subjectId: '', subjectLabel: '', teacherId: '', roomId: '', period: ''
  };

  /* Duplication semaine */
  showDup = false;
  dupForm: DuplicateWeekPayload = {
    sourceWeekStart: '', targetStart: '', targetEnd: '', excludedWeekStarts: ''
  };
  dupPreview: any = null;
  dupLoading = false;

  ngOnInit() {
    if (this.isAdmin) {
      this.loadClasses();
    }
  }

  /* ---------- Classes ---------- */
  loadClasses() {
    this.classesLoaded = false;
    this.classService.getClasses().then(list => {
      this.classes = list;
      this.classesLoaded = true;
      if (list.length === 1) { this.selectedClassId = list[0].id; this.loadWeek(); }
    }).catch(() => { this.classesLoaded = true; this.error = 'Impossible de charger les classes.'; });
  }

  get classOptions() { return this.classes.map(c => ({ id: c.id, label: c.codeClasse })); }

  onClassChange() {
    if (!this.selectedClassId) return;
    this.weekStart.set(this.mondayOf(new Date().toISOString().slice(0, 10)));
    this.loadWeek();
  }

  /* ---------- Semaine ---------- */
  loadWeek() {
    if (!this.selectedClassId || !this.weekStart()) return;
    this.loading = true; this.error = ''; this.successMessage = '';
    const to = this.addDays(this.weekStart(), 6);
    this.api.getClassSchedule(this.selectedClassId, this.weekStart(), to).subscribe({
      next: s => { this.slots = s; this.loading = false; },
      error: () => { this.slots = []; this.loading = false; this.error = 'Impossible de charger l\'emploi du temps.'; }
    });
  }

  shiftWeek(days: number) {
    this.weekStart.set(this.addDays(this.weekStart(), days));
    this.loadWeek();
  }

  goToday() { this.weekStart.set(this.mondayOf(new Date().toISOString().slice(0, 10))); this.loadWeek(); }

  get weekLabel(): string {
    const d = new Date(this.weekStart() + 'T00:00:00');
    const end = new Date(this.addDays(this.weekStart(), 6) + 'T00:00:00');
    const fmt = (date: Date) => date.toLocaleDateString('fr-FR', { day: 'numeric', month: 'short' });
    return `${fmt(d)} – ${fmt(end)}`;
  }

  /* ---------- CRUD créneaux ---------- */
  openForm(day: string) {
    this.editingSlotId = null;
    this.form = { classId: this.selectedClassId!, dayDate: day, startTime: '08:00', endTime: '09:00', subjectId: '', subjectLabel: '', teacherId: '', roomId: '', period: '' };
    this.showForm = true;
    this.loadReferentiels();
  }

  openEdit(slot: TimetableSlotView) {
    this.editingSlotId = slot.id;
    this.form = {
      id: slot.id, classId: this.selectedClassId!, dayDate: slot.startTime.slice(0, 10),
      startTime: slot.startTime.slice(11, 16), endTime: slot.endTime.slice(11, 16),
      subjectId: '', subjectLabel: slot.subjectLabel, teacherId: slot.teacherId ?? '', roomId: slot.roomId, period: ''
    };
    this.showForm = true;
    this.loadReferentiels();
  }

  private loadReferentiels() {
    if (!this.subjectsLoaded) {
      this.subjectService.getSubjects('').subscribe({
        next: r => { this.subjects = r; this.subjectsLoaded = true; },
        error: () => this.subjectsLoaded = true
      });
    }
    if (!this.teachersLoaded) {
      this.api.listTeachers().subscribe({
        next: t => { this.teachers = t; this.teachersLoaded = true; },
        error: () => this.teachersLoaded = true
      });
    }
  }

  get subjectOptions() { return this.subjects.map(s => ({ id: s.id, label: `${s.code} – ${s.libelle}` })); }
  get teacherOptions() { return this.teachers.map(t => ({ id: t.id, label: `${t.prenoms} ${t.nom}` })); }

  saveSlot() {
    const payload = {
      classId: this.form.classId!,
      dayDate: this.form.dayDate!,
      startTime: this.form.startTime!,
      endTime: this.form.endTime!,
      subjectId: this.form.subjectId!,
      subjectLabel: this.form.subjectLabel || '',
      teacherId: this.form.teacherId || undefined,
      roomId: this.form.roomId || undefined,
      period: this.form.period || undefined
    } as CreateTimetablePayload;
    const obs: Observable<any> = this.editingSlotId
      ? this.api.updateSlot(this.editingSlotId, { ...payload, classId: this.form.classId! } as UpdateTimetablePayload)
      : this.api.createSlot(this.form.classId!, payload);
    obs.subscribe({
      next: () => { this.successMessage = 'Créneau enregistré.'; this.closeForm(); this.loadWeek(); },
      error: (e: any) => this.error = e?.error?.detail || e?.error?.message || 'Échec de l\'enregistrement.'
    });
  }

  deleteSlot(slot: TimetableSlotView) {
    if (!confirm(`Supprimer le créneau « ${slot.subjectLabel } » du ${slot.startTime.slice(0,10)} ${slot.startTime.slice(11,16)} ?`)) return;
    this.api.deleteSlot(slot.id).subscribe({
      next: () => { this.successMessage = 'Créneau supprimé.'; this.loadWeek(); },
      error: () => this.error = 'Impossible de supprimer ce créneau.'
    });
  }

  cancelSlot(slot: TimetableSlotView) {
    this.api.cancelSlot(slot.id).subscribe({
      next: () => { this.successMessage = 'Créneau annulé.'; this.loadWeek(); },
      error: () => this.error = 'Impossible d\'annuler ce créneau.'
    });
  }

  reactivateSlot(slot: TimetableSlotView) {
    this.api.reactivateSlot(slot.id).subscribe({
      next: () => { this.successMessage = 'Créneau réactivé.'; this.loadWeek(); },
      error: () => this.error = 'Impossible de réactiver ce créneau.'
    });
  }

  openMove(slot: TimetableSlotView) {
    this.openForm(slot.startTime.slice(0, 10));
    // openForm sets dayDate; then prefill edit values:
    this.editingSlotId = slot.id;
    this.form = {
      id: slot.id, classId: this.selectedClassId!, dayDate: slot.startTime.slice(0, 10),
      startTime: slot.startTime.slice(11, 16), endTime: slot.endTime.slice(11, 16),
      subjectId: '', subjectLabel: slot.subjectLabel, teacherId: slot.teacherId ?? '', roomId: slot.roomId, period: ''
    };
  }

  closeForm() { this.showForm = false; this.editingSlotId = null; }

  /* ---------- Duplication ---------- */
  openDuplicate() {
    this.dupForm = { sourceWeekStart: this.weekStart(), targetStart: '', targetEnd: '', excludedWeekStarts: '' };
    this.dupPreview = null;
    this.showDup = true;
  }

  previewDuplicate() {
    this.dupLoading = true;
    this.api.duplicatePreview(this.selectedClassId!, this.dupForm).subscribe({
      next: r => { this.dupPreview = r; this.dupLoading = false; },
      error: () => { this.dupPreview = null; this.dupLoading = false; this.error = 'Impossible de générer l\'aperçu.'; }
    });
  }

  executeDuplicate() {
    this.dupLoading = true;
    this.api.duplicateExecute(this.selectedClassId!, this.dupForm).subscribe({
      next: () => { this.successMessage = 'Semaine dupliquée.'; this.closeDup(); this.loadWeek(); },
      error: () => { this.dupLoading = false; this.error = 'Impossible de dupliquer la semaine.'; }
    });
  }

  closeDup() { this.showDup = false; this.dupPreview = null; }

  get dupToCreate() { return this.dupPreview?.items?.filter((i: any) => i.status === 'TO_CREATE').length ?? 0; }
  get dupConflicts() { return this.dupPreview?.items?.filter((i: any) => i.status === 'CONFLICT').length ?? 0; }
  get dupIgnored() { return this.dupPreview?.items?.filter((i: any) => i.status === 'IGNORED' || i.status === 'ALREADY_EXISTS').length ?? 0; }

  /* ---------- Utilitaires ---------- */
  private groupByDay(slots: TimetableSlotView[]): { day: string; items: TimetableSlotView[] }[] {
    const days: string[] = [];
    let d = this.weekStart();
    for (let i = 0; i < 7; i++) { days.push(d); d = this.addDays(d, 1); }
    return days.map(day => ({ day, items: slots.filter(s => s.startTime.slice(0, 10) === day).sort((a, b) => a.startTime.localeCompare(b.startTime)) }));
  }

  private mondayOf(iso: string): string {
    const d = new Date(iso + 'T00:00:00');
    const day = d.getDay() || 7;
    d.setDate(d.getDate() - (day - 1));
    return d.toISOString().slice(0, 10);
  }

  private addDays(iso: string, n: number): string {
    const d = new Date(iso + 'T00:00:00');
    d.setDate(d.getDate() + n);
    return d.toISOString().slice(0, 10);
  }

  slotDateForNew(): string {
    return this.weekStart() || new Date().toISOString().slice(0, 10);
  }

  fmtDate(iso: string): string {
    return new Date(iso + 'T00:00:00').toLocaleDateString('fr-FR', { weekday: 'short', day: 'numeric', month: 'short' });
  }

  isCancelled(s: TimetableSlotView) { return s.status === 'CANCELLED'; }
  isMoved(s: TimetableSlotView) { return s.status === 'MOVED'; }
}
