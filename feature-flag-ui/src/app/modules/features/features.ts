import { Component, OnInit, signal } from '@angular/core';
import { FeatureDto } from '../../models/FeatureModel';
import { FeatureService } from '../../services/feature-service';
import { COMMON_IMPORTS } from '../../shared/imports/common.imports';
import { MATERIAL_FORM_IMPORTS } from '../../shared/imports/mat.forms.imports';
import { MATERIAL_LAYOUT_IMPORTS } from '../../shared/imports/material-layout.imports';
import { NotificationService } from '../../services/notification-service';
import { MatSlideToggle } from '@angular/material/slide-toggle';
import { MatDialog } from '@angular/material/dialog';
import { MatTableDataSource } from '@angular/material/table';
import { MatPaginator, PageEvent } from '@angular/material/paginator';

@Component({
  selector: 'app-features',
  imports: [
    COMMON_IMPORTS,
    MATERIAL_FORM_IMPORTS,
    MATERIAL_LAYOUT_IMPORTS,
    MatSlideToggle,
    MatPaginator,
  ],
  templateUrl: './features.html',
  styleUrl: './features.scss',
})
export class Features implements OnInit {
  displayedColumns: string[] = ['name', 'description', 'enabled', 'actions'];

  features = signal<FeatureDto[]>([]);

  newFeature: FeatureDto = {
    featureKey: '',
    description: '',
    defaultState: true,
  };
  loading = false;
  page = 0;
  pageSize = 10;
  totalElements = 0;
  tableData = new MatTableDataSource<FeatureDto>([]);
  editingFeature: FeatureDto | null = null;

  constructor(
    private featureService: FeatureService,
    private notify: NotificationService,
    private dialog: MatDialog
  ) {}

  ngOnInit(): void {
    this.loadFeatures();
  }

  loadFeatures(): void {
    this.loading = true;

    this.featureService.getFeatures(this.page, this.pageSize).subscribe({
      next: (data) => {
        // const response = data;
        this.features.set(data?.content);
        this.tableData.data = data?.content;
        this.totalElements = data?.totalElements || 0;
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
      defaultState: true,
    };
  }

  trackByKey(index: number, item: FeatureDto): string {
    return item.featureKey;
  }

  editFeature(feature: FeatureDto): void {
    this.editingFeature = { ...feature };
    console.log('Edit feature:', feature);
  }

  deleteFeature(feature: FeatureDto): void {
    const confirmed = confirm(`Delete feature "${feature.featureKey}"?`);

    if (!confirmed) return;

    this.featureService.deleteFeature(feature.featureKey).subscribe(() => {
      this.loadFeatures();
    });
    console.log('Delete feature:', feature);
  }

  updateFeature() {
    if (!this.editingFeature) return;

    this.featureService
      .updateFeature(this.editingFeature.featureKey, {
        description: this.editingFeature.description,
        defaultState: this.editingFeature.defaultState,
      })
      .subscribe(() => {
        this.editingFeature = null;
        this.loadFeatures();
      });
  }

  onPageChange(event: PageEvent) {
    this.page = event.pageIndex;
    this.pageSize = event.pageSize;
    this.loadFeatures();
  }
}
