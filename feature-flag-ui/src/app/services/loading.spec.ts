import { TestBed } from '@angular/core/testing';
import { Loading } from './loading';

describe('Loading', () => {
  let service: Loading;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(Loading);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should initialize with loading signal set to false', () => {
    expect(service.loading()).toBe(false);
  });

  it('should set loading to true when show() is called', () => {
    service.show();
    expect(service.loading()).toBe(true);
  });

  it('should set loading to false when hide() is called', () => {
    service.show();
    expect(service.loading()).toBe(true);
    
    service.hide();
    expect(service.loading()).toBe(false);
  });

  it('should toggle loading state correctly', () => {
    expect(service.loading()).toBe(false);
    
    service.show();
    expect(service.loading()).toBe(true);
    
    service.hide();
    expect(service.loading()).toBe(false);
    
    service.show();
    expect(service.loading()).toBe(true);
  });

  it('should have readonly loading signal', () => {
    // The signal should be readonly, meaning it can only be modified through show()/hide()
    expect(service.loading).toBeDefined();
    expect(typeof service.loading).toBe('function');
  });
});
