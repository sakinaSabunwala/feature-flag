import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FeatureAccess } from './feature-access';
import { FeatureService } from '../../services/feature-service';
import { FeatureDto } from '../../models/FeatureModel';
import { User } from '../../models/UserModel';
import { Group } from '../../models/GroupModel';
import { of } from 'rxjs';

describe('FeatureAccess', () => {
  let component: FeatureAccess;
  let fixture: ComponentFixture<FeatureAccess>;
  let featureService: FeatureService;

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
      imports: [FeatureAccess]
    }).compileComponents();

    fixture = TestBed.createComponent(FeatureAccess);
    component = fixture.componentInstance;
    featureService = TestBed.inject(FeatureService);
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should initialize with empty request object', () => {
    expect(component.request.featureKey).toBe('');
    expect(component.request.userId).toBe('');
    expect(component.request.groupId).toBe('');
  });

  it('should initialize with empty arrays', () => {
    expect(component.users).toEqual([]);
    expect(component.groups).toEqual([]);
    expect(component.features).toEqual([]);
  });

  it('should initialize result signal as null', () => {
    expect(component.result()).toBeNull();
  });

  describe('ngOnInit', () => {
    it('should call loadInitialData on initialization', () => {
      const loadInitialDataSpy = vi.spyOn(component, 'loadInitialData');
      component.ngOnInit();
      expect(loadInitialDataSpy).toHaveBeenCalled();
    });
  });

  describe('loadInitialData', () => {
    it('should load features, users, and groups', () => {
      vi.spyOn(featureService, 'getFeatures').mockReturnValue(of(mockFeatures));
      vi.spyOn(featureService, 'getUsers').mockReturnValue(of(mockUsers));
      vi.spyOn(featureService, 'getGroups').mockReturnValue(of(mockGroups));

      component.loadInitialData();

      expect(component.features).toEqual(mockFeatures);
      expect(component.users).toEqual(mockUsers);
      expect(component.groups).toEqual(mockGroups);
    });

    it('should subscribe to getFeatures', () => {
      const getFeaturesSpy = vi.spyOn(featureService, 'getFeatures').mockReturnValue(of(mockFeatures));
      component.loadInitialData();
      expect(getFeaturesSpy).toHaveBeenCalled();
    });

    it('should subscribe to getUsers', () => {
      const getUsersSpy = vi.spyOn(featureService, 'getUsers').mockReturnValue(of(mockUsers));
      component.loadInitialData();
      expect(getUsersSpy).toHaveBeenCalled();
    });

    it('should subscribe to getGroups', () => {
      const getGroupsSpy = vi.spyOn(featureService, 'getGroups').mockReturnValue(of(mockGroups));
      component.loadInitialData();
      expect(getGroupsSpy).toHaveBeenCalled();
    });
  });

  describe('checkAccess', () => {
    it('should check access and set result to true when enabled', () => {
      component.request = {
        featureKey: 'feature1',
        userId: '1',
        groupId: ''
      };

      const mockResponse = { enabled: true };
      vi.spyOn(featureService, 'checkAccess').mockReturnValue(of(mockResponse));

      component.checkAccess();

      expect(component.result()).toBe(true);
    });

    it('should check access and set result to false when disabled', () => {
      component.request = {
        featureKey: 'feature1',
        userId: '1',
        groupId: ''
      };

      const mockResponse = { enabled: false };
      vi.spyOn(featureService, 'checkAccess').mockReturnValue(of(mockResponse));

      component.checkAccess();

      expect(component.result()).toBe(false);
    });

    it('should call featureService.checkAccess with correct request', () => {
      component.request = {
        featureKey: 'feature1',
        userId: 'user1',
        groupId: 'group1'
      };

      const checkAccessSpy = vi.spyOn(featureService, 'checkAccess').mockReturnValue(of({ enabled: true }));

      component.checkAccess();

      expect(checkAccessSpy).toHaveBeenCalledWith(component.request);
    });
  });
});
