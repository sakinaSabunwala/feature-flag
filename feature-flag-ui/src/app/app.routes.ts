import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', redirectTo: 'features', pathMatch: 'full' },
  { path: 'features', loadComponent: () => import('../app/modules/features/features').then(m => m.Features) },
  { path: 'availability', loadComponent: () => import('../app/modules/feature-availability/feature-availability').then(m => m.FeatureAvailability) },
  { path: 'access-check', loadComponent: () => import('../app/modules/feature-access/feature-access').then(m => m.FeatureAccess) }
];
