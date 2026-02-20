import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Features } from './features';
import { FeatureService } from '../../services/feature-service';
import { NotificationService } from '../../services/notification-service';
import { FeatureDto } from '../../models/FeatureModel';
import { of, throwError } from 'rxjs';

describe('Features', () => {
  let component: Features;
  let fixture: ComponentFixture<Features>;
  let featureService: FeatureService;
  let notificationService: NotificationService;

  const mockFeatures: FeatureDto[] = [
    { id: 1, featureKey: 'feature1', description: 'Feature 1', defaultState: true },
    { id: 2, featureKey: 'feature2', description: 'Feature 2', defaultState: false }
  ];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Features]
    }).compileComponents();

    fixture = TestBed.createComponent(Features);
    component = fixture.componentInstance;
    featureService = TestBed.inject(FeatureService);
    notificationService = TestBed.inject(NotificationService);
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should initialize with empty features array', () => {
    expect(component.features()).toEqual([]);
  });

  it('should initialize newFeature with default values', () => {
    expect(component.newFeature.featureKey).toBe('');
    expect(component.newFeature.description).toBe('');
    expect(component.newFeature.defaultState).toBe(true);
  });

  it('should set loading to false initially', () => {
    expect(component.loading).toBe(false);
  });

  it('should have correct displayedColumns', () => {
    expect(component.displayedColumns).toEqual(['name', 'description', 'enabled']);
  });

  describe('ngOnInit', () => {
    it('should call loadFeatures on initialization', () => {
      const loadFeaturesSpy = vi.spyOn(component, 'loadFeatures');
      component.ngOnInit();
      expect(loadFeaturesSpy).toHaveBeenCalled();
    });
  });

  describe('loadFeatures', () => {
    it('should load features successfully', () => {
      vi.spyOn(featureService, 'getFeatures').mockReturnValue(of(mockFeatures));

      component.loadFeatures();

      expect(component.features()).toEqual(mockFeatures);
      expect(component.loading).toBe(false);
    });
    
    it('should set loading to false after successful fetch', () => {
      vi.spyOn(featureService, 'getFeatures').mockReturnValue(of(mockFeatures));

      component.loadFeatures();

      expect(component.loading).toBe(false);
    });

    it('should handle error when loading features', () => {
      vi.spyOn(featureService, 'getFeatures').mockReturnValue(throwError(() => new Error('Failed')));

      component.loadFeatures();

      expect(component.loading).toBe(false);
      expect(component.features()).toEqual([]);
    });
  });

  describe('createFeature', () => {
    it('should create feature successfully', () => {
      const newFeature: FeatureDto = {
        featureKey: 'new-feature',
        description: 'New Feature',
        defaultState: true
      };
      component.newFeature = newFeature;

      const saveSpy = vi.spyOn(featureService, 'saveFeature').mockReturnValue(of(newFeature));
      const successSpy = vi.spyOn(notificationService, 'success');
      const loadFeaturesSpy = vi.spyOn(component, 'loadFeatures');
      const resetSpy = vi.spyOn(component, 'reset');

      component.createFeature();

      expect(saveSpy).toHaveBeenCalledWith(newFeature);
      expect(successSpy).toHaveBeenCalledWith('Feature created successfully');
      expect(resetSpy).toHaveBeenCalled();
      expect(loadFeaturesSpy).toHaveBeenCalled();
    });

    it('should handle error when creating feature', () => {
      component.newFeature = {
        featureKey: 'test',
        description: 'Test',
        defaultState: true
      };

      vi.spyOn(featureService, 'saveFeature').mockReturnValue(throwError(() => new Error('Failed')));
      const errorSpy = vi.spyOn(notificationService, 'error');

      component.createFeature();

      expect(errorSpy).toHaveBeenCalledWith('Failed to create feature');
    });
  });

  describe('reset', () => {
    it('should reset newFeature to default values', () => {
      component.newFeature = {
        featureKey: 'test',
        description: 'Test Description',
        defaultState: false
      };

      component.reset();

      expect(component.newFeature.featureKey).toBe('');
      expect(component.newFeature.description).toBe('');
      expect(component.newFeature.defaultState).toBe(true);
    });
  });

  describe('trackByKey', () => {
    it('should return featureKey for tracking', () => {
      const feature: FeatureDto = {
        id: 1,
        featureKey: 'test-key',
        description: 'Test',
        defaultState: true
      };

      const result = component.trackByKey(0, feature);
      expect(result).toBe('test-key');
    });
  });
});
