import { Component, OnInit, signal } from '@angular/core';
import { FeatureService } from '../../services/feature-service';
import { COMMON_IMPORTS } from '../../shared/imports/common.imports';
import { MATERIAL_FORM_IMPORTS } from '../../shared/imports/mat.forms.imports';
import { MATERIAL_LAYOUT_IMPORTS } from '../../shared/imports/material-layout.imports';
import { User } from '../../models/UserModel';
import { Group } from '../../models/GroupModel';
import { FeatureDto } from '../../models/FeatureModel';

@Component({
  selector: 'app-feature-access',
  imports: [COMMON_IMPORTS, MATERIAL_FORM_IMPORTS, MATERIAL_LAYOUT_IMPORTS],
  templateUrl: './feature-access.html',
  styleUrl: './feature-access.scss',
})
export class FeatureAccess implements OnInit {
  request = {
    featureKey: '',
    userId: '',
    groupId: '',
  };

  users: User[] = [];
  groups: Group[] = [];
  features: FeatureDto[] = [];
  page = 0;
  pageSize = 10;

  result = signal<boolean | null>(null);

  constructor(private featureService: FeatureService) {}

  ngOnInit() {
    this.loadInitialData();
  }

  loadInitialData() {
    this.featureService.getAllFeatures().subscribe((res) => (this.features = res));
    this.featureService.getUsers().subscribe((users) => (this.users = users));
    this.featureService.getGroups().subscribe((groups) => (this.groups = groups));
  }

  checkAccess() {
    this.featureService
      .checkAccess(this.request)
      .subscribe((res: any) => this.result.set(res.enabled));
  }
}
