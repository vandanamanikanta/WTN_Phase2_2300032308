import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpClient, provideHttpClient } from '@angular/common/http';
import { bootstrapApplication } from '@angular/platform-browser';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  template: `
    <div style="max-width:760px;margin:2rem auto;font-family:system-ui;display:grid;gap:24px">
      <h1>Day 32 – Angular Forms (Template-Driven &amp; Reactive)</h1>

      <!-- Exercise 1: Template-Driven Form -->
      <form #tdForm="ngForm" (ngSubmit)="submitTemplate(tdForm)" style="border:1px solid #cbd5e1;padding:16px;border-radius:8px">
        <h2>Template-Driven Form</h2>
        <input name="studentName" [(ngModel)]="td.studentName" required minlength="3" placeholder="Name" /><br/><br/>
        <input name="email" [(ngModel)]="td.email" required email placeholder="Email" /><br/><br/>
        <button type="submit" [disabled]="tdForm.invalid">Submit Template Form</button>
      </form>

      <!-- Exercise 2 & 3: Reactive Form with ALL Required Validators -->
      <form [formGroup]="reactiveForm" (ngSubmit)="submitReactive()" style="border:1px solid #cbd5e1;padding:16px;border-radius:8px">
        <h2>Reactive Form (All Validators + POST to Spring Boot)</h2>
        <div>
          <input formControlName="studentName" placeholder="Student Name (min 3)" />
          <small *ngIf="f.studentName.touched && f.studentName.errors" style="color:red"> Required, min 3 chars.</small>
        </div><br/>
        <div>
          <input formControlName="rollNumber" placeholder="Roll No (CS2026-001)" />
          <small *ngIf="f.rollNumber.touched && f.rollNumber.errors" style="color:red"> Pattern: XX0000-000.</small>
        </div><br/>
        <div>
          <input formControlName="department" placeholder="Department" />
        </div><br/>
        <div>
          <input formControlName="email" placeholder="Email" />
          <small *ngIf="f.email.touched && f.email.errors" style="color:red"> Enter valid email.</small>
        </div><br/>
        <div>
          <input type="number" formControlName="marks" placeholder="Marks (0–100)" />
          <small *ngIf="f.marks.touched && f.marks.errors" style="color:red"> Marks must be 0 to 100.</small>
        </div><br/>
        <button type="submit" [disabled]="reactiveForm.invalid">Submit to Spring Boot API</button>
        <p *ngIf="message">{{ message }}</p>
      </form>
    </div>
  `,
})
export class AppComponent {
  private fb = inject(FormBuilder);
  private http = inject(HttpClient);
  td = { studentName: '', email: '' };
  message = '';

  reactiveForm = this.fb.group({
    studentName: ['', [Validators.required, Validators.minLength(3)]],
    rollNumber: ['', [Validators.required, Validators.pattern(/^[A-Z]{2}\d{4}-\d{3}$/)]],
    department: ['CSE', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    marks: [85, [Validators.required, Validators.min(0), Validators.max(100)]],
  });

  get f() { return this.reactiveForm.controls; }
  submitTemplate(form: any) { this.message = `Template submitted: ${JSON.stringify(form.value)}`; }
  submitReactive() {
    this.http.post('http://localhost:8089/students', this.reactiveForm.value).subscribe({
      next: () => (this.message = 'Student submitted to Spring Boot API!'),
      error: (err) => (this.message = `API error: ${err.message}`),
    });
  }
}

bootstrapApplication(AppComponent, { providers: [provideHttpClient()] });
