import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatButtonModule } from '@angular/material/button';
import { MatSelectModule } from '@angular/material/select';

export const MATERIAL_FORM_IMPORTS = [
  MatFormFieldModule,
  MatCheckboxModule,
  MatButtonModule,
  MatInputModule,           // 🔑 for matInput
  MatSelectModule,
];