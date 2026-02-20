import { TestBed } from '@angular/core/testing';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { NotificationService } from './notification-service';

describe('NotificationService', () => {
  let service: NotificationService;
  let snackBar: MatSnackBar;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [MatSnackBarModule],
      providers: [NotificationService]
    });
    service = TestBed.inject(NotificationService);
    snackBar = TestBed.inject(MatSnackBar);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  describe('success', () => {
    it('should open snackbar with success message', () => {
      const spy = vi.spyOn(snackBar, 'open');
      const message = 'Operation successful';

      service.success(message);

      expect(spy).toHaveBeenCalledWith(message, 'OK', {
        duration: 3000,
        panelClass: ['snackbar-success']
      });
    });

    it('should use correct duration and panel class for success', () => {
      const spy = vi.spyOn(snackBar, 'open');
      service.success('Test success');

      expect(spy).toHaveBeenCalledWith(
        'Test success',
        'OK',
        expect.objectContaining({
          duration: 3000,
          panelClass: ['snackbar-success']
        })
      );
    });
  });

  describe('error', () => {
    it('should open snackbar with error message', () => {
      const spy = vi.spyOn(snackBar, 'open');
      const message = 'Operation failed';

      service.error(message);

      expect(spy).toHaveBeenCalledWith(message, 'ERROR', {
        duration: 4000,
        panelClass: ['snackbar-error']
      });
    });

    it('should use correct duration and panel class for error', () => {
      const spy = vi.spyOn(snackBar, 'open');
      service.error('Test error');

      expect(spy).toHaveBeenCalledWith(
        'Test error',
        'ERROR',
        expect.objectContaining({
          duration: 4000,
          panelClass: ['snackbar-error']
        })
      );
    });

    it('should have longer duration for error than success', () => {
      const spy = vi.spyOn(snackBar, 'open');
      
      service.success('Success');
      const successCall = spy.mock.calls.find(call => call[1] === 'OK');
      expect(successCall?.[2]?.duration).toBe(3000);

      service.error('Error');
      const errorCall = spy.mock.calls.find(call => call[1] === 'ERROR');
      expect(errorCall?.[2]?.duration).toBe(4000);
    });
  });
});
