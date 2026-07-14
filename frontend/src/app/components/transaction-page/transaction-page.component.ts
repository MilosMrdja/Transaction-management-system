import { CommonModule } from '@angular/common';
import { Component, OnInit, ViewChild } from '@angular/core';
import { AddTransactionModalComponent } from '../add-transaction-modal/add-transaction-modal.component';
import { TransactionTableComponent } from '../transaction-table/transaction-table.component';
import { CreateTransactionRequest, Transaction } from '../../models/transaction.model';
import { TransactionService } from '../../services/transaction.service';

@Component({
  selector: 'app-transaction-page',
  standalone: true,
  imports: [CommonModule, TransactionTableComponent, AddTransactionModalComponent],
  templateUrl: './transaction-page.component.html',
  styleUrl: './transaction-page.component.css'
})
export class TransactionPageComponent implements OnInit {
  title = 'Transaction Management System';

  transactions: Transaction[] = [];
  loading = true;
  loadError: string | null = null;
  successMessage: string | null = null;
  isModalOpen = false;

  @ViewChild(AddTransactionModalComponent) modal?: AddTransactionModalComponent;

  constructor(private transactionService: TransactionService) {}

  ngOnInit(): void {
    this.loadTransactions();
  }

  loadTransactions(): void {
    this.loading = true;
    this.loadError = null;

    this.transactionService.getAllTransactions().subscribe({
      next: (transactions) => {
        this.transactions = transactions;
        this.loading = false;
      },
      error: () => {
        this.loadError = 'Could not load transactions. Is the backend running on http://localhost:8080?';
        this.loading = false;
      }
    });
  }

  openModal(): void {
    this.successMessage = null;
    this.isModalOpen = true;
  }

  closeModal(): void {
    this.isModalOpen = false;
  }

  dismissSuccess(): void {
    this.successMessage = null;
  }

  handleCreateTransaction(request: CreateTransactionRequest): void {
    this.transactionService.createTransaction(request).subscribe({
      next: (created) => {
        this.transactions = [...this.transactions, created];
        this.isModalOpen = false;
        this.successMessage = 'Transaction added successfully.';
      },
      error: (err) => {
        const message = this.transactionService.getErrorMessage(err);
        this.modal?.showError(message);
      }
    });
  }
}
