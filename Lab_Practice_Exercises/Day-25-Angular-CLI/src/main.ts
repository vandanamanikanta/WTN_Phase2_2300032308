import { Component } from '@angular/core';
import { bootstrapApplication } from '@angular/platform-browser';

@Component({ selector: 'app-header', standalone: true, template: `<header><h1>Student Management – Angular CLI</h1></header>` })
export class HeaderComponent {}

@Component({ selector: 'app-home', standalone: true, template: `<section><h2>Home Component</h2><p>Created with Angular 19 standalone components.</p></section>` })
export class HomeComponent {}

@Component({ selector: 'app-student', standalone: true, template: `<section><h2>Student Component</h2><p>Ready for data binding, directives, services, and routing.</p></section>` })
export class StudentComponent {}

@Component({ selector: 'app-footer', standalone: true, template: `<footer>Wipro TalentNext Phase 2 · Day 25 Angular CLI</footer>` })
export class FooterComponent {}

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [HeaderComponent, HomeComponent, StudentComponent, FooterComponent],
  template: `<app-header /><main><app-home /><app-student /></main><app-footer />`,
})
export class AppComponent {}

bootstrapApplication(AppComponent).catch((err) => console.error(err));
