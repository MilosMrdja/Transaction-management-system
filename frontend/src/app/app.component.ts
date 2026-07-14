import { Component } from '@angular/core';
import { TransactionPageComponent } from './components/transaction-page/transaction-page.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [TransactionPageComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent {}
