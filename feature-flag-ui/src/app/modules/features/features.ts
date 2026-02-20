import { Component, OnInit, signal } from '@angular/core';
import { FeatureDto } from '../../models/FeatureModel';
import { FeatureService } from '../../services/feature-service';
import { COMMON_IMPORTS } from '../../shared/imports/common.imports';
import { MATERIAL_FORM_IMPORTS } from '../../shared/imports/mat.forms.imports';
import { MATERIAL_LAYOUT_IMPORTS } from '../../shared/imports/material-layout.imports';
import { NotificationService } from '../../services/notification-service';
import { MatSlideToggle } from '@angular/material/slide-toggle';

@Component({
  selector: 'app-features',
  imports: [COMMON_IMPORTS,MATERIAL_FORM_IMPORTS,MATERIAL_LAYOUT_IMPORTS,MatSlideToggle],
  templateUrl: './features.html',
  styleUrl: './features.scss',
})
export class Features implements OnInit{

  displayedColumns: string[] = ['name', 'description', 'enabled'];

  features = signal<FeatureDto[]>([]);

  newFeature: FeatureDto = {
    featureKey: '',
    description: '',
    defaultState: true
  };
  loading= false;

  constructor(private featureService: FeatureService,private notify: NotificationService) {}

  ngOnInit(): void {
    this.loadFeatures();
  }

  loadFeatures(): void {
    this.loading = true;

    this.featureService.getFeatures().subscribe({
      next: (data) => {
        this.features.set(data);
        this.loading = false;
      },
      error: (err) => {
        this.loading = false;
      },
    });
  }

  createFeature(): void {
    this.featureService.saveFeature(this.newFeature).subscribe({
      next: () => {
        this.notify.success('Feature created successfully');
        this.reset();
        this.loadFeatures();
      },
      error: (err) => this.notify.error('Failed to create feature'),
    });
  }


  reset(): void {
    this.newFeature = {
      featureKey: '',
      description: '',
      defaultState: true
    };
  }

  trackByKey(index: number, item: FeatureDto): string {
    return item.featureKey;
  }

}
