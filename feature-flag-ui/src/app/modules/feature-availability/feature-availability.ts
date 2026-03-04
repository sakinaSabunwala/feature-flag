import { Component, OnInit } from '@angular/core';
import { FeatureService } from '../../services/feature-service';
import { COMMON_IMPORTS } from '../../shared/imports/common.imports';
import { MATERIAL_FORM_IMPORTS } from '../../shared/imports/mat.forms.imports';
import { MATERIAL_LAYOUT_IMPORTS } from '../../shared/imports/material-layout.imports';
import { MatOption } from '@angular/material/autocomplete';
import { MatSlideToggle } from '@angular/material/slide-toggle';
import { NotificationService } from '../../services/notification-service';
import { User } from '../../models/UserModel';
import { Group } from '../../models/GroupModel';
import { FeatureDto } from '../../models/FeatureModel';

@Component({
  selector: 'app-feature-availability',
  imports: [
    COMMON_IMPORTS,
    MATERIAL_FORM_IMPORTS,
    MATERIAL_LAYOUT_IMPORTS,
    MatOption,
    MatSlideToggle,
  ],
  templateUrl: './feature-availability.html',
  styleUrl: './feature-availability.scss',
})
export class FeatureAvailability implements OnInit {
  availability = {
    featureKey: '',
    appliesToType: 'USER',
    appliesToId: '',
    enabled: false,
  };

  users: User[] = [];
  groups: Group[] = [];
  features: FeatureDto[] = [];
  page = 0;
  pageSize = 10;

  constructor(private featureService: FeatureService, private notify: NotificationService) {}

  ngOnInit() {
    this.featureService.getAllFeatures().subscribe((features) => (this.features = features));
    this.featureService.getUsers().subscribe((users) => (this.users = users));
    this.featureService.getGroups().subscribe((groups) => (this.groups = groups));
  }

  saveAvailability() {
    this.featureService
      .setAvailability(this.availability.featureKey, {
        appliesToType: this.availability.appliesToType,
        appliesToId: this.availability.appliesToId,
        enabled: this.availability.enabled,
      })
      .subscribe(() => this.notify.success('Feature availability updated successfully!'));
  }
}
