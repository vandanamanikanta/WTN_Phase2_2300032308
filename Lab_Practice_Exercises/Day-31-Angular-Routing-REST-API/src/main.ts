import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient, provideHttpClient } from '@angular/common/http';
import { ActivatedRoute, RouterLink, RouterOutlet, Routes, provideRouter } from '@angular/router';
import { bootstrapApplication } from '@angular/platform-browser';

interface Student { studentId: number; studentName: string; department: string; email: string; marks: number; }
const API = 'http://localhost:8089/students';

@Component({ selector: 'app-home', standalone: true, template: `<h2>Home</h2><p>Navigate to Students to fetch records from Spring Boot REST API (<code>${API}</code>).</p>` })
export class HomeComponent {}

@Component({
  selector: 'app-student-list', standalone: true, imports: [CommonModule, RouterLink],
  template: `
    <h2>Students</h2>
    <p *ngIf="loading">Loading...</p>
    <p *ngIf="error" style="color:red">{{ error }}</p>
    <ul *ngIf="!loading && !error">
      <li *ngFor="let s of students">
        <a [routerLink]="['/students', s.studentId]">{{ s.studentName }}</a> ({{ s.department }}) – {{ s.marks }}
      </li>
    </ul>
  `,
})
export class StudentListComponent implements OnInit {
  private http = inject(HttpClient);
  students: Student[] = [];
  loading = true;
  error = '';
  ngOnInit() {
    this.http.get<Student[]>(API).subscribe({
      next: (data) => { this.students = data; this.loading = false; },
      error: (err) => { this.error = `API error: ${err.message}`; this.loading = false; },
    });
  }
}

@Component({
  selector: 'app-student-detail', standalone: true, imports: [CommonModule],
  template: `
    <h2>Student Detail (#{{ id }})</h2>
    <p *ngIf="student">{{ student.studentName }} | {{ student.department }} | {{ student.email }} | Marks: {{ student.marks }}</p>
  `,
})
export class StudentDetailComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private http = inject(HttpClient);
  id = this.route.snapshot.paramMap.get('id');
  student?: Student;
  ngOnInit() {
    this.http.get<Student>(`${API}/${this.id}`).subscribe((s) => (this.student = s));
  }
}

@Component({ selector: 'app-add-student', standalone: true, template: `<h2>Add Student</h2><p>POST JSON payload to <code>${API}</code> (see Day 32 for full validated forms).</p>` })
export class AddStudentComponent {}

const routes: Routes = [
  { path: 'home', component: HomeComponent },
  { path: 'students', component: StudentListComponent },
  { path: 'students/:id', component: StudentDetailComponent },
  { path: 'add-student', component: AddStudentComponent },
  { path: '', redirectTo: 'home', pathMatch: 'full' },
];

@Component({
  selector: 'app-root', standalone: true, imports: [RouterLink, RouterOutlet],
  template: `
    <div style="max-width:780px;margin:2rem auto;font-family:system-ui">
      <h1>Day 31 – Angular Routing &amp; REST API (HttpClient)</h1>
      <nav style="display:flex;gap:14px;margin-bottom:16px">
        <a routerLink="/home">Home</a>
        <a routerLink="/students">Students</a>
        <a routerLink="/add-student">Add Student</a>
      </nav>
      <router-outlet />
    </div>
  `,
})
export class AppComponent {}

bootstrapApplication(AppComponent, { providers: [provideRouter(routes), provideHttpClient()] });
