import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { bootstrapApplication } from '@angular/platform-browser';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div style="max-width:780px;margin:2rem auto;font-family:system-ui">
      <h1>Day 27 – Directives &amp; Pipes</h1>
      <label>Filter Department:
        <select [(ngModel)]="dept">
          <option value="ALL">ALL</option><option value="CSE">CSE</option><option value="ECE">ECE</option>
        </select>
      </label>

      <!-- Modern Control Flow (@if, @for, @switch) -->
      @if (filtered.length === 0) {
        <p>No students found.</p>
      } @else {
        <ul>
          @for (s of filtered; track s.id) {
            <li [ngClass]="s.marks >= 80 ? 'pass' : 'avg'" [ngStyle]="{ fontWeight: s.marks >= 90 ? 'bold' : 'normal' }">
              {{ s.name | uppercase }} ({{ s.dept | lowercase }}) – Marks: {{ s.marks | number:'1.1-2' }}
              – Fee: {{ s.fee | currency:'INR' }} – Joined: {{ s.joined | date:'mediumDate' }}
              @switch (s.dept) {
                @case ('CSE') { <span>[Computing]</span> }
                @default { <span>[Engineering]</span> }
              }
            </li>
          }
        </ul>
      }

      <!-- Traditional Directives (*ngIf, *ngFor, *ngSwitch) -->
      <h3>Traditional Directives Demo</h3>
      <div *ngIf="filtered.length > 0">
        <div *ngFor="let s of filtered" [ngSwitch]="s.marks >= 40">
          {{ s.name }}: <span *ngSwitchCase="true">PASS</span><span *ngSwitchCase="false">FAIL</span>
        </div>
      </div>
    </div>
  `,
})
export class AppComponent {
  dept = 'ALL';
  students = [
    { id: 1, name: 'Aarav Patel', dept: 'CSE', marks: 88.5, fee: 75000, joined: new Date(2024, 7, 1) },
    { id: 2, name: 'Diya Nair', dept: 'ECE', marks: 94.25, fee: 72000, joined: new Date(2024, 7, 1) },
    { id: 3, name: 'Rohan', dept: 'CSE', marks: 36, fee: 75000, joined: new Date(2024, 7, 1) },
  ];
  get filtered() {
    return this.dept === 'ALL' ? this.students : this.students.filter((s) => s.dept === this.dept);
  }
}

bootstrapApplication(AppComponent);
