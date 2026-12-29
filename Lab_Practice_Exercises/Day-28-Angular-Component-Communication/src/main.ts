import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { bootstrapApplication } from '@angular/platform-browser';

interface Student { id: number; name: string; dept: string; marks: number; }

@Component({
  selector: 'app-student-card',
  standalone: true,
  template: `
    <div style="border:1px solid #cbd5e1;padding:12px;border-radius:8px;margin-bottom:8px">
      <strong>{{ student.name }}</strong> ({{ student.dept }}) – {{ student.marks }} marks
      <button style="margin-left:12px" (click)="selected.emit(student)">Select</button>
    </div>
  `,
})
export class StudentCardComponent {
  @Input() student!: Student;
  @Output() selected = new EventEmitter<Student>();
}

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, StudentCardComponent],
  template: `
    <div style="max-width:680px;margin:2rem auto;font-family:system-ui">
      <h1>Day 28 – Nested Components (&#64;Input / &#64;Output / EventEmitter)</h1>
      <app-student-card *ngFor="let s of students" [student]="s" (selected)="onSelect($event)" />
      <p *ngIf="active">Selected from Child: <strong>{{ active.name }} ({{ active.dept }})</strong></p>
    </div>
  `,
})
export class ParentComponent {
  students: Student[] = [
    { id: 1, name: 'Aarav Patel', dept: 'CSE', marks: 88 },
    { id: 2, name: 'Diya Nair', dept: 'ECE', marks: 93 },
    { id: 3, name: 'Rohan', dept: 'IT', marks: 79 },
  ];
  active?: Student;
  onSelect(s: Student) { this.active = s; }
}

bootstrapApplication(ParentComponent);
