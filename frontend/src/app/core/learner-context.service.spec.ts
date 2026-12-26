import { LearnerContextService } from './learner-context.service';

describe('LearnerContextService', () => {
  beforeEach(() => localStorage.clear());

  it('stores and resolves selected learner', () => {
    const service = new LearnerContextService();
    service.select('abc');
    expect(service.selectedLearnerId()).toBe('abc');
    expect(localStorage.getItem('kalanblowso.selectedLearnerId')).toBe('abc');
  });

  it('defaults to first child when none selected', () => {
    const service = new LearnerContextService();
    const resolved = service.resolveDefault([{ learnerId: 'l1' }, { learnerId: 'l2' }]);
    expect(resolved).toBe('l1');
    expect(service.selectedLearnerId()).toBe('l1');
  });

  it('keeps existing selection when still valid', () => {
    localStorage.setItem('kalanblowso.selectedLearnerId', 'l2');
    const service = new LearnerContextService();
    const resolved = service.resolveDefault([{ learnerId: 'l1' }, { learnerId: 'l2' }]);
    expect(resolved).toBe('l2');
  });
});
