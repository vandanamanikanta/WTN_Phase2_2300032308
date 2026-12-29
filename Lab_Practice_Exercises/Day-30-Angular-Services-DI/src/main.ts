import { Injectable, Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { bootstrapApplication } from '@angular/platform-browser';

export interface Student { studentId: number; studentName: string; department: string; email: string; marks: number; }

@Injectable({ providedIn: 'root' })
export class StudentService {
  private nextId = 3;
  private students: Student[] = [
    { studentId: 1, studentName: 'Aarav Patel', department: 'CSE', email: 'aarav@college.edu', marks: 88 },
    { studentId: 2, studentName: 'Diya Nair', department: 'ECE', email: 'diya@college.edu', marks: 93 },
  ];

  getStudents(): Student[] { return [...this.students]; }
  getStudentById(id: number): Student | undefined { return this.students.find((s) => s.studentId === id); }
  addStudent(s: Omit<Student, 'studentId'>): Student {
    const created: Student = { studentId: this.nextId++, ...s };
    this.students.push(created);
    return created;
  }
  updateStudent(id: number, patch: Partial<Student>): Student | undefined {
    const target = this.getStudentById(id);
    if (target) Object.assign(target, patch);
    return target;
  }
  deleteStudent(id: number): void {
    this.students = this.students.filter((s) => s.studentId !== id);
  }
}

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div style="max-width:760px;margin:2rem auto;font-family:system-ui">
      <h1>Day 30 – Angular Services &amp; Dependency Injection</h1>
      <button (click)="addDemo()">Add Sample Student</button>
      <ul>
        <li *ngFor="let s of students">
          <strong>#{{ s.studentId }} {{ s.studentName }}</strong> ({{ s.department }}) – {{ s.marks }}
          <button (click)="remove(s.studentId)">Delete</button>
        </li>
      </ul>
    </div>
  `,
})
export class AppComponent {
  private studentService = inject(StudentService);
  students = this.studentService.getStudents();
  addDemo() {
    this.studentService.addStudent({ studentName: 'New Student', department: 'IT', email: 'new@college.edu', marks: 82 });
    this.students = this.studentService.getStudents();
  }
  remove(id: number) {
    this.studentService.deleteStudent(id);
    this.students = this.studentService.getStudents();
  }
}

bootstrapApplication(AppComponent);
