import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { PollService } from './poll-service.service';

describe('PollService', () => {
  let service: PollService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule]
    });
    service = TestBed.inject(PollService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should call the backend for getPollBySlugId', () => {
    const slugId = 'test-slug';
    service.getPollBySlugId(slugId).subscribe();

    const req = httpMock.expectOne('/api/poll/slug/test-slug');
    expect(req.request.method).toBe('GET');
    req.flush({});
  });

  it('should call the backend for createPoll', () => {
    const poll = { id: 1, title: 'Test poll' } as any;
    service.createPoll(poll).subscribe();

    const req = httpMock.expectOne('/api/polls');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(poll);
    req.flush(poll);
  });
});
