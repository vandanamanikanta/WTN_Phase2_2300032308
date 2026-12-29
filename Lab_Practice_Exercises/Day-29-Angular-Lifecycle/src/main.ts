import {
  AfterContentChecked, AfterContentInit, AfterViewChecked, AfterViewInit,
  Component, DoCheck, Input, OnChanges, OnDestroy, OnInit, SimpleChanges,
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { bootstrapApplication } from '@angular/platform-browser';

@Component({
  selector: 'app-lifecycle-child',
  standalone: true,
  template: `<p>Child watching count: <strong>{{ count }}</strong> (open Console for all 8 hook logs)</p>`,
})
export class LifecycleChildComponent
  implements OnChanges, OnInit, DoCheck, AfterContentInit, AfterContentChecked, AfterViewInit, AfterViewChecked, OnDestroy {
  @Input() count = 0;
  ngOnChanges(changes: SimpleChanges) { console.log('1. ngOnChanges', changes); }
  ngOnInit() { console.log('2. ngOnInit – load student records here'); }
  ngDoCheck() { console.log('3. ngDoCheck'); }
  ngAfterContentInit() { console.log('4. ngAfterContentInit'); }
  ngAfterContentChecked() { console.log('5. ngAfterContentChecked'); }
  ngAfterViewInit() { console.log('6. ngAfterViewInit'); }
  ngAfterViewChecked() { console.log('7. ngAfterViewChecked'); }
  ngOnDestroy() { console.log('8. ngOnDestroy – cleanup subscriptions/timers here'); }
}

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, LifecycleChildComponent],
  template: `
    <div style="max-width:680px;margin:2rem auto;font-family:system-ui">
      <h1>Day 29 – Angular Lifecycle Hooks</h1>
      <button (click)="count = count + 1">Update &#64;Input ({{ count }})</button>
      <button style="margin-left:8px" (click)="show = !show">{{ show ? 'Destroy' : 'Create' }} Child</button>
      <app-lifecycle-child *ngIf="show" [count]="count" />
    </div>
  `,
})
export class AppComponent { count = 0; show = true; }

bootstrapApplication(AppComponent);
