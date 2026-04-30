import { DateagoPipe } from './dateago.pipe';

describe('DateagoPipe', () => {
  let pipe: DateagoPipe;

  beforeEach(() => {
    pipe = new DateagoPipe();
  });

  it('should be created', () => {
    expect(pipe).toBeTruthy();
  });

  it('should return "quelques secondes" for a date just now', () => {
    const now = new Date();
    expect(pipe.transform(now.toISOString())).toBe('quelques secondes');
  });

  it('should return "1 mois" for one month ago', () => {
    const oneMonthAgo = new Date(Date.now() - 2592000 * 1000);
    expect(pipe.transform(oneMonthAgo.toISOString())).toBe('1 mois');
  });

  it('should return "2 mois" for two months ago', () => {
    const twoMonthsAgo = new Date(Date.now() - 2 * 2592000 * 1000);
    expect(pipe.transform(twoMonthsAgo.toISOString())).toBe('2 mois');
  });
});
