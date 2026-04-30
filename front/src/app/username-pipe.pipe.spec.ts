import { UsernamePipePipe } from './username-pipe.pipe';

describe('UsernamePipePipe', () => {
  let pipe: UsernamePipePipe;

  beforeEach(() => {
    pipe = new UsernamePipePipe();
  });

  it('should create an instance', () => {
    expect(pipe).toBeTruthy();
  });

  it('should return the username for a matching user id', () => {
    const users = [
      { id: 1, username: 'alice' },
      { id: 2, username: 'bob' }
    ] as any;

    expect(pipe.transform(users, 2)).toBe('bob');
  });
});
