import { Component, OnInit, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinner } from '@angular/material/progress-spinner';
import { MatToolbarModule } from '@angular/material/toolbar';
import { RouterLink, RouterOutlet } from '@angular/router';
import { Loading } from './services/loading';
import { Observable, forkJoin } from 'rxjs';
import { CommonModule } from '@angular/common';
import { FeatureService } from './services/feature-service';

@Component({
  selector: 'app-root',
  imports: [
    CommonModule,
    RouterOutlet,
    RouterLink,     // 🔥 REQUIRED for routerLink
    MatToolbarModule,
    MatButtonModule,MatProgressSpinner],
  templateUrl: './app.html',
  styleUrl: './app.scss'
})
export class App implements OnInit{
  loading;

  constructor(private loadingService: Loading,private featureService: FeatureService) {
    this.loading = this.loadingService.loading;
  }

  ngOnInit(): void {
      forkJoin({
        users: this.featureService.getUsers(),
        groups: this.featureService.getGroups()
      }).subscribe();
  }


  readonly title = signal('feature-flag-ui');
}
