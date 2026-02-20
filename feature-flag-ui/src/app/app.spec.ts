import { TestBed, ComponentFixture } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { RouterTestingModule } from '@angular/router/testing';
import { App } from './app';
import { FeatureService } from './services/feature-service';
import { Loading } from './services/loading';
import { of } from 'rxjs';

describe('App', () => {
  let component: App;
  let fixture: ComponentFixture<App>;
  let featureService: FeatureService;
  let loadingService: Loading;

  const mockUsers = [{ id: '1', name: 'User 1' }];
  const mockGroups = [{ id: '1', name: 'Group 1' }];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [
        App,
        HttpClientTestingModule,
        RouterTestingModule
      ],
      providers: [Loading]
    }).compileComponents();

    fixture = TestBed.createComponent(App);
    component = fixture.componentInstance;
    featureService = TestBed.inject(FeatureService);
    loadingService = TestBed.inject(Loading);
  });

  it('should create the app', () => {
    expect(component).toBeTruthy();
  });

  it('should initialize loading signal from Loading service', () => {
    expect(component.loading).toBeDefined();
    expect(component.loading()).toBe(false);
  });

  it('should have title signal set to "feature-flag-ui"', () => {
    expect(component.title()).toBe('feature-flag-ui');
  });

  describe('ngOnInit', () => {
    it('should call getUsers and getGroups on initialization', () => {
      const getUsersSpy = vi.spyOn(featureService, 'getUsers').mockReturnValue(of(mockUsers));
      const getGroupsSpy = vi.spyOn(featureService, 'getGroups').mockReturnValue(of(mockGroups));

      component.ngOnInit();

      expect(getUsersSpy).toHaveBeenCalled();
      expect(getGroupsSpy).toHaveBeenCalled();
    });

    it('should subscribe to forkJoin of users and groups', () => {
      const getUsersSpy = vi.spyOn(featureService, 'getUsers').mockReturnValue(of(mockUsers));
      const getGroupsSpy = vi.spyOn(featureService, 'getGroups').mockReturnValue(of(mockGroups));

      component.ngOnInit();

      expect(getUsersSpy).toHaveBeenCalledTimes(1);
      expect(getGroupsSpy).toHaveBeenCalledTimes(1);
    });
  });

  it('should display loading spinner when loading is true', () => {
    loadingService.show();
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    const spinner = compiled.querySelector('mat-progress-spinner');
    expect(spinner).toBeTruthy();
  });

  it('should not display loading spinner when loading is false', () => {
    loadingService.hide();
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    const spinner = compiled.querySelector('mat-progress-spinner');
    expect(spinner).toBeFalsy();
  });
});
