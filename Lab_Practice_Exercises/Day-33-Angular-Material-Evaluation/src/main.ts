import { AfterViewInit, Component, ViewChild, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient, provideHttpClient } from '@angular/common/http';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatPaginator, MatPaginatorModule } from '@angular/material/paginator';
import { MatSort, MatSortModule } from '@angular/material/sort';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { bootstrapApplication } from '@angular/platform-browser';

interface Student { studentId: number; studentName: string; department: string; email: string; marks: number; }

@Component({
  selector: 'app-add-dialog', standalone: true,
  imports: [FormsModule, MatFormFieldModule, MatInputModule, MatButtonModule, MatDialogModule],
  template: `
    <h2 mat-dialog-title>Add Student</h2>
    <mat-dialog-content style="display:grid;gap:8px;min-width:280px">
      <mat-form-field><mat-label>Name</mat-label><input matInput [(ngModel)]="data.studentName" /></mat-form-field>
      <mat-form-field><mat-label>Department</mat-label><input matInput [(ngModel)]="data.department" /></mat-form-field>
      <mat-form-field><mat-label>Email</mat-label><input matInput [(ngModel)]="data.email" /></mat-form-field>
      <mat-form-field><mat-label>Marks</mat-label><input matInput type="number" [(ngModel)]="data.marks" /></mat-form-field>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button (click)="ref.close()">Cancel</button>
      <button mat-raised-button color="primary" (click)="ref.close(data)">Save</button>
    </mat-dialog-actions>
  `,
})
export class AddStudentDialog {
  ref = inject(MatDialogRef<AddStudentDialog>);
  data = { studentName: '', department: 'CSE', email: '', marks: 80 };
}

@Component({
  selector: 'app-root', standalone: true,
  imports: [
    CommonModule, MatToolbarModule, MatSidenavModule, MatTableModule,
    MatPaginatorModule, MatSortModule, MatFormFieldModule, MatInputModule, MatButtonModule, MatDialogModule,
  ],
  template: `
    <mat-sidenav-container style="min-height:100vh">
      <mat-sidenav mode="side" opened style="width:200px;padding:16px">
        <h3>Menu</h3><p>Dashboard</p><p>Students</p>
      </mat-sidenav>
      <mat-sidenav-content>
        <mat-toolbar color="primary">
          <span>Day 33 – Student Management Dashboard (Angular Material)</span>
          <span style="flex:1"></span>
          <button mat-raised-button (click)="openAdd()">Add Student</button>
        </mat-toolbar>
        <div style="padding:20px">
          <mat-form-field style="width:320px">
            <mat-label>Filter Students</mat-label>
            <input matInput (keyup)="applyFilter($event)" placeholder="Search..." />
          </mat-form-field>
          <table mat-table [dataSource]="dataSource" matSort class="mat-elevation-z2" style="width:100%">
            <ng-container matColumnDef="studentId"><th mat-header-cell *matHeaderCellDef mat-sort-header>ID</th><td mat-cell *matCellDef="let s">{{ s.studentId }}</td></ng-container>
            <ng-container matColumnDef="studentName"><th mat-header-cell *matHeaderCellDef mat-sort-header>Name</th><td mat-cell *matCellDef="let s">{{ s.studentName }}</td></ng-container>
            <ng-container matColumnDef="department"><th mat-header-cell *matHeaderCellDef mat-sort-header>Dept</th><td mat-cell *matCellDef="let s">{{ s.department }}</td></ng-container>
            <ng-container matColumnDef="marks"><th mat-header-cell *matHeaderCellDef mat-sort-header>Marks</th><td mat-cell *matCellDef="let s">{{ s.marks }}</td></ng-container>
            <tr mat-header-row *matHeaderRowDef="cols"></tr>
            <tr mat-row *matRowDef="let row; columns: cols;"></tr>
          </table>
          <mat-paginator [pageSizeOptions]="[5, 10]" showFirstLastButtons></mat-paginator>
        </div>
      </mat-sidenav-content>
    </mat-sidenav-container>
  `,
})
export class AppComponent implements AfterViewInit {
  private http = inject(HttpClient);
  private dialog = inject(MatDialog);
  cols = ['studentId', 'studentName', 'department', 'marks'];
  dataSource = new MatTableDataSource<Student>([]);
  @ViewChild(MatPaginator) paginator!: MatPaginator;
  @ViewChild(MatSort) sort!: MatSort;

  ngAfterViewInit() {
    this.dataSource.paginator = this.paginator;
    this.dataSource.sort = this.sort;
    this.load();
  }
  load() {
    this.http.get<Student[]>('http://localhost:8089/students').subscribe({
      next: (rows) => (this.dataSource.data = rows),
      error: () => (this.dataSource.data = []),
    });
  }
  applyFilter(e: Event) {
    this.dataSource.filter = (e.target as HTMLInputElement).value.trim().toLowerCase();
  }
  openAdd() {
    this.dialog.open(AddStudentDialog).afterClosed().subscribe((val) => {
      if (val) this.http.post('http://localhost:8089/students', val).subscribe(() => this.load());
    });
  }
}

bootstrapApplication(AppComponent, { providers: [provideHttpClient()] });
