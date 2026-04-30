import { Selecteddate4userPipePipe } from './selecteddate4user-pipe.pipe';

describe('Selecteddate4userPipePipe', () => {
  let pipe: Selecteddate4userPipePipe;

  beforeEach(() => {
    pipe = new Selecteddate4userPipePipe();
  });

  it('should create an instance', () => {
    expect(pipe).toBeTruthy();
  });

  it('should return true when the event choice id exists in the value list', () => {
    const choices = [{ id: 1 }, { id: 2 }] as any;
    const event = { extendedProps: { choiceid: 2 } } as any;

    expect(pipe.transform(choices, 2, event)).toBe(true);
  });

  it('should return false when the event choice id does not exist', () => {
    const choices = [{ id: 1 }, { id: 2 }] as any;
    const event = { extendedProps: { choiceid: 3 } } as any;

    expect(pipe.transform(choices, 1, event)).toBe(false);
  });
});
