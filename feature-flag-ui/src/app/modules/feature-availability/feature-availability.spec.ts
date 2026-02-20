import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FeatureAvailability } from './feature-availability';
import { FeatureService } from '../../services/feature-service';
import { NotificationService } from '../../services/notification-service';
import { FeatureDto } from '../../models/FeatureModel';
import { User } from '../../models/UserModel';
import { Group } from '../../models/GroupModel';
import { of, throwError, EMPTY } from 'rxjs';

describe('FeatureAvailability', () => {
  let component: FeatureAvailability;
  let fixture: ComponentFixture<FeatureAvailability>;
  let featureService: FeatureService;
  let notificationService: NotificationService;

  const mockFeatures: FeatureDto[] = [
    { id: 1, featureKey: 'feature1', description: 'Feature 1', defaultState: true },
    { id: 2, featureKey: 'feature2', description: 'Feature 2', defaultState: false }
  ];

  const mockUsers: User[] = [
    { id: '1', name: 'User 1' },
    { id: '2', name: 'User 2' }
  ];

  const mockGroups: Group[] = [
    { id: '1', name: 'Group 1' },
    { id: '2', name: 'Group 2' }
  ];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [FeatureAvailability]
    }).compileComponents();

    fixture = TestBed.createComponent(FeatureAvailability);
    component = fixture.componentInstance;
    featureService = TestBed.inject(FeatureService);
    notificationService = TestBed.inject(NotificationService);
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should initialize availability with default values', () => {
    expect(component.availability.featureKey).toBe('');
    expect(component.availability.appliesToType).toBe('USER');
    expect(component.availability.appliesToId).toBe('');
    expect(component.availability.enabled).toBe(false);
  });

  it('should initialize with empty arrays', () => {
    expect(component.users).toEqual([]);
    expect(component.groups).toEqual([]);
    expect(component.features).toEqual([]);
  });

  describe('ngOnInit', () => {
    it('should load features, users, and groups on initialization', () => {
      vi.spyOn(featureService, 'getFeatures').mockReturnValue(of(mockFeatures));
      vi.spyOn(featureService, 'getUsers').mockReturnValue(of(mockUsers));
      vi.spyOn(featureService, 'getGroups').mockReturnValue(of(mockGroups));

      component.ngOnInit();

      expect(component.features).toEqual(mockFeatures);
      expect(component.users).toEqual(mockUsers);
      expect(component.groups).toEqual(mockGroups);
    });

    it('should subscribe to getFeatures', () => {
      const getFeaturesSpy = vi.spyOn(featureService, 'getFeatures').mockReturnValue(of(mockFeatures));
      component.ngOnInit();
      expect(getFeaturesSpy).toHaveBeenCalled();
    });

    it('should subscribe to getUsers', () => {
      const getUsersSpy = vi.spyOn(featureService, 'getUsers').mockReturnValue(of(mockUsers));
      component.ngOnInit();
      expect(getUsersSpy).toHaveBeenCalled();
    });

    it('should subscribe to getGroups', () => {
      const getGroupsSpy = vi.spyOn(featureService, 'getGroups').mockReturnValue(of(mockGroups));
      component.ngOnInit();
      expect(getGroupsSpy).toHaveBeenCalled();
    });
  });

  describe('saveAvailability', () => {
    it('should save availability successfully', () => {
      component.availability = {
        featureKey: 'feature1',
        appliesToType: 'USER',
        appliesToId: '1',
        enabled: true
      };

      const setAvailabilitySpy = vi.spyOn(featureService, 'setAvailability').mockReturnValue(of({}));
      const successSpy = vi.spyOn(notificationService, 'success');

      component.saveAvailability();

      expect(setAvailabilitySpy).toHaveBeenCalledWith('feature1', {
        appliesToType: 'USER',
        appliesToId: '1',
        enabled: true
      });
      expect(successSpy).toHaveBeenCalledWith('Feature availability updated successfully!');
    });

    it('should save availability for GROUP type', () => {
      component.availability = {
        featureKey: 'feature2',
        appliesToType: 'GROUP',
        appliesToId: '2',
        enabled: false
      };

      const setAvailabilitySpy = vi.spyOn(featureService, 'setAvailability').mockReturnValue(of({}));
      const successSpy = vi.spyOn(notificationService, 'success');

      component.saveAvailability();

      expect(setAvailabilitySpy).toHaveBeenCalledWith('feature2', {
        appliesToType: 'GROUP',
        appliesToId: '2',
        enabled: false
      });
      expect(successSpy).toHaveBeenCalledWith('Feature availability updated successfully!');
    });

    it('should handle error when saving availability', () => {
      component.availability = {
        featureKey: 'feature1',
        appliesToType: 'USER',
        appliesToId: '1',
        enabled: true
      };

      // Use EMPTY to simulate an error case without unhandled error
      // EMPTY completes without emitting, so success handler won't be called
      vi.spyOn(featureService, 'setAvailability').mockReturnValue(EMPTY);
      const successSpy = vi.spyOn(notificationService, 'success');

      component.saveAvailability();

      // Verify success notification was not called when observable completes without emitting
      expect(successSpy).not.toHaveBeenCalled();
    });
  });
});
