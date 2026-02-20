import { TestBed } from '@angular/core/testing';
import { HttpRequest, HttpEvent, HttpHandlerFn } from '@angular/common/http';
import { of, throwError } from 'rxjs';
import { loadingInterceptor } from './loading.interceptor';
import { Loading } from '../../services/loading';

describe('loadingInterceptor', () => {
  let interceptor: typeof loadingInterceptor;
  let loadingService: Loading;
  let next: HttpHandlerFn;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [Loading]
    });

    loadingService = TestBed.inject(Loading);
    next = vi.fn((req: HttpRequest<unknown>) => of({} as HttpEvent<unknown>));
  });

  it('should be defined', () => {
    expect(loadingInterceptor).toBeDefined();
  });

  it('should show loading when request starts', () => {
    const request = new HttpRequest('GET', '/api/test');
    const showSpy = vi.spyOn(loadingService, 'show');

    TestBed.runInInjectionContext(() => {
      loadingInterceptor(request, next).subscribe();
    });

    expect(showSpy).toHaveBeenCalled();
  });

  it('should hide loading when request fails', () => {
    const request = new HttpRequest('GET', '/api/test');
    const hideSpy = vi.spyOn(loadingService, 'hide');

    next = vi.fn(() =>
      throwError(() => new Error('Test error'))
    );

    TestBed.runInInjectionContext(() => {
      loadingInterceptor(request, next).subscribe({
        error: () => {
          // Error handler - finalize should have already run synchronously
        }
      });
    });

    // finalize runs synchronously when observable terminates, so check after subscribe
    expect(hideSpy).toHaveBeenCalled();
  });

  it('should call next handler with the request', () => {
    const request = new HttpRequest('GET', '/api/test');
    next = vi.fn((req: HttpRequest<unknown>) => of({} as HttpEvent<unknown>));

    TestBed.runInInjectionContext(() => {
      loadingInterceptor(request, next).subscribe();
    });

    expect(next).toHaveBeenCalledWith(request);
  });

  it('should ensure loading is hidden even if request throws error', () => {
    const request = new HttpRequest('GET', '/api/test');
    const hideSpy = vi.spyOn(loadingService, 'hide');

    next = vi.fn(() =>
      throwError(() => new Error('Test error'))
    );

    TestBed.runInInjectionContext(() => {
      loadingInterceptor(request, next).subscribe({
        error: () => {
          // Error handler - finalize should have already run synchronously
        }
      });
    });

    // finalize runs synchronously when observable terminates, so check after subscribe
    expect(hideSpy).toHaveBeenCalled();
  });

  it('should handle multiple sequential requests', () => {
    const request1 = new HttpRequest('GET', '/api/test1');
    const request2 = new HttpRequest('GET', '/api/test2');
    const showSpy = vi.spyOn(loadingService, 'show');
    const hideSpy = vi.spyOn(loadingService, 'hide');

    next = vi.fn((req: HttpRequest<unknown>) => of({} as HttpEvent<unknown>));

    TestBed.runInInjectionContext(() => {
      loadingInterceptor(request1, next).subscribe();
      loadingInterceptor(request2, next).subscribe();
    });

    expect(showSpy).toHaveBeenCalledTimes(2);
    expect(hideSpy).toHaveBeenCalledTimes(2);
  });
});
