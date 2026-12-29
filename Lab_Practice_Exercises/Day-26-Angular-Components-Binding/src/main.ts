import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { bootstrapApplication } from '@angular/platform-browser';

@Component({
  selector: 'app-student',
  standalone: true,
  imports: [FormsModule],
  template: `
    <div style="max-width:640px;margin:2rem auto;font-family:system-ui">
      <h1>Day 26 – Angular Data Binding (Student Profile)</h1>
      <!-- Interpolation -->
      <p><strong>Interpolation:</strong> {{ studentName }} ({{ department }}) – Marks: {{ marks }}</p>
      <!-- Property Binding -->
      <button [disabled]="isLocked" (click)="increaseMarks()">+5 Marks (Event Binding)</button>
      <label style="margin-left:12px">
        <input type="checkbox" (change)="isLocked = !isLocked" /> Lock Button
      </label>
      <!-- Two-Way Binding -->
      <div style="margin-top:16px">
        <label>Edit Name (ngModel): <input [(ngModel)]="studentName" /></label><br/><br/>
        <label>Edit Department (ngModel): <input [(ngModel)]="department" /></label>
      </div>
    </div>
  `,
})
export class StudentComponent {
  studentName = 'Aarav Patel';
  department = 'CSE';
  marks = 85;
  isLocked = false;
  increaseMarks() { this.marks = Math.min(100, this.marks + 5); }
}

bootstrapApplication(StudentComponent);
