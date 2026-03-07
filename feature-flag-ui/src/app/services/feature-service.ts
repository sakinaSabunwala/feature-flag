import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { FeatureDto } from '../models/FeatureModel';
import { Observable, shareReplay } from 'rxjs';
import { User } from '../models/UserModel';
import { Group } from '../models/GroupModel';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class FeatureService {
  private baseUrl = `${environment.apiUrl}/api/feature/`;
  private users$?: Observable<User[]>;
  private groups$?: Observable<Group[]>;

  constructor(private httpClient: HttpClient) {}

  getFeatures(page: number, pageSize: number): Observable<any> {
    return this.httpClient.get<any>(`${this.baseUrl}getAll?page=${page}&size=${pageSize}`);
  }

  saveFeature(features: FeatureDto): Observable<FeatureDto> {
    return this.httpClient.post<FeatureDto>(this.baseUrl + 'save', features);
  }

  setAvailability(featureKey: string, payload: any) {
    return this.httpClient.post(`${this.baseUrl}${featureKey}/availability`, payload);
  }

  checkAccess(payload: any) {
    return this.httpClient.post(`${this.baseUrl}check-access`, payload);
  }

  getUsers() {
    if (!this.users$) {
      this.users$ = this.httpClient.get<User[]>(`${this.baseUrl}users`).pipe(shareReplay(1));
    }
    return this.users$;
  }

  getGroups() {
    if (!this.groups$) {
      this.groups$ = this.httpClient.get<Group[]>(`${this.baseUrl}groups`).pipe(shareReplay(1));
    }
    return this.groups$;
  }

  deleteFeature(featureKey: string) {
    return this.httpClient.delete(`${this.baseUrl}delete/${featureKey}`);
  }

  updateFeature(featureKey: string, payload: any) {
    return this.httpClient.post(`${this.baseUrl}update/${featureKey}`, payload);
  }

  getAllFeatures(): Observable<FeatureDto[]> {
    return this.httpClient.get<FeatureDto[]>(`${this.baseUrl}getAllFeatures`);
  }
}
