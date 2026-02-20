import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { FeatureService } from './feature-service';
import { FeatureDto } from '../models/FeatureModel';
import { User } from '../models/UserModel';
import { Group } from '../models/GroupModel';

describe('FeatureService', () => {
  let service: FeatureService;
  let httpMock: HttpTestingController;
  const baseUrl = 'http://localhost:8080/api/feature/';

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [FeatureService]
    });
    service = TestBed.inject(FeatureService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  describe('getFeatures', () => {
    it('should return an observable of FeatureDto[]', () => {
      const mockFeatures: FeatureDto[] = [
        { id: 1, featureKey: 'feature1', description: 'Feature 1', defaultState: true },
        { id: 2, featureKey: 'feature2', description: 'Feature 2', defaultState: false }
      ];

      service.getFeatures().subscribe(features => {
        expect(features).toEqual(mockFeatures);
        expect(features.length).toBe(2);
      });

      const req = httpMock.expectOne(`${baseUrl}getAll`);
      expect(req.request.method).toBe('GET');
      req.flush(mockFeatures);
    });

    it('should handle empty array response', () => {
      service.getFeatures().subscribe(features => {
        expect(features).toEqual([]);
      });

      const req = httpMock.expectOne(`${baseUrl}getAll`);
      req.flush([]);
    });
  });

  describe('saveFeature', () => {
    it('should POST a feature and return the saved feature', () => {
      const newFeature: FeatureDto = {
        featureKey: 'new-feature',
        description: 'New Feature',
        defaultState: true
      };

      const savedFeature: FeatureDto = {
        id: 1,
        ...newFeature
      };

      service.saveFeature(newFeature).subscribe(feature => {
        expect(feature).toEqual(savedFeature);
        expect(feature.id).toBe(1);
      });

      const req = httpMock.expectOne(`${baseUrl}save`);
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual(newFeature);
      req.flush(savedFeature);
    });
  });

  describe('setAvailability', () => {
    it('should POST availability data for a feature', () => {
      const featureKey = 'feature1';
      const payload = {
        appliesToType: 'USER',
        appliesToId: 'user1',
        enabled: true
      };

      service.setAvailability(featureKey, payload).subscribe(response => {
        expect(response).toBeTruthy();
      });

      const req = httpMock.expectOne(`${baseUrl}${featureKey}/availability`);
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual(payload);
      req.flush({ success: true });
    });
  });

  describe('checkAccess', () => {
    it('should POST access check request', () => {
      const payload = {
        featureKey: 'feature1',
        userId: 'user1',
        groupId: ''
      };

      const mockResponse = { enabled: true };

      service.checkAccess(payload).subscribe(response => {
        expect(response).toEqual(mockResponse);
      });

      const req = httpMock.expectOne(`${baseUrl}check-access`);
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual(payload);
      req.flush(mockResponse);
    });
  });

  describe('getUsers', () => {
    it('should return an observable of User[]', () => {
      const mockUsers: User[] = [
        { id: '1', name: 'User 1' },
        { id: '2', name: 'User 2' }
      ];

      service.getUsers().subscribe(users => {
        expect(users).toEqual(mockUsers);
        expect(users.length).toBe(2);
      });

      const req = httpMock.expectOne(`${baseUrl}users`);
      expect(req.request.method).toBe('GET');
      req.flush(mockUsers);
    });

    it('should cache users and return cached observable on subsequent calls', () => {
      const mockUsers: User[] = [
        { id: '1', name: 'User 1' }
      ];

      // First call
      service.getUsers().subscribe();
      const req1 = httpMock.expectOne(`${baseUrl}users`);
      req1.flush(mockUsers);

      // Second call should use cached observable
      service.getUsers().subscribe(users => {
        expect(users).toEqual(mockUsers);
      });

      // Should not make another HTTP request
      httpMock.expectNone(`${baseUrl}users`);
    });
  });

  describe('getGroups', () => {
    it('should return an observable of Group[]', () => {
      const mockGroups: Group[] = [
        { id: '1', name: 'Group 1' },
        { id: '2', name: 'Group 2' }
      ];

      service.getGroups().subscribe(groups => {
        expect(groups).toEqual(mockGroups);
        expect(groups.length).toBe(2);
      });

      const req = httpMock.expectOne(`${baseUrl}groups`);
      expect(req.request.method).toBe('GET');
      req.flush(mockGroups);
    });

    it('should cache groups and return cached observable on subsequent calls', () => {
      const mockGroups: Group[] = [
        { id: '1', name: 'Group 1' }
      ];

      // First call
      service.getGroups().subscribe();
      const req1 = httpMock.expectOne(`${baseUrl}groups`);
      req1.flush(mockGroups);

      // Second call should use cached observable
      service.getGroups().subscribe(groups => {
        expect(groups).toEqual(mockGroups);
      });

      // Should not make another HTTP request
      httpMock.expectNone(`${baseUrl}groups`);
    });
  });
});
