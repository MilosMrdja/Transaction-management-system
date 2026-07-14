import { CommonModule } from '@angular/common';
import { Component, Input } from '@angular/core';
import { Transaction } from '../../models/transaction.model';

type SortColumn = 'transactionDate' | 'accountHolderName' | 'amount';
type SortDirection = 'asc' | 'desc';

@Component({
  selector: 'app-transaction-table',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './transaction-table.component.html',
  styleUrl: './transaction-table.component.css'
})
export class TransactionTableComponent {
  @Input({ required: true }) transactions: Transaction[] = [];
  sortColumn: SortColumn = 'transactionDate';
  sortDirection: SortDirection = 'desc';
  readonly pageSize = 10;
  currentPage = 1;

  get sortedTransactions(): Transaction[] {
    return [...this.transactions].sort((a, b) => {
      const comparison = this.compareTransactions(a, b);

      return this.sortDirection === 'asc' ? comparison : -comparison;
    });
  }

  get paginatedTransactions(): Transaction[] {
    const startIndex = (this.safeCurrentPage - 1) * this.pageSize;

    return this.sortedTransactions.slice(startIndex, startIndex + this.pageSize);
  }

  get totalPages(): number {
    return Math.max(Math.ceil(this.transactions.length / this.pageSize), 1);
  }

  get safeCurrentPage(): number {
    return Math.min(this.currentPage, this.totalPages);
  }

  get showingFrom(): number {
    if (this.transactions.length === 0) {
      return 0;
    }

    return (this.safeCurrentPage - 1) * this.pageSize + 1;
  }

  get showingTo(): number {
    return Math.min(this.safeCurrentPage * this.pageSize, this.transactions.length);
  }

  trackByTransactionId(index: number, transaction: Transaction): number {
    return transaction.id;
  }

  sortBy(column: SortColumn): void {
    if (this.sortColumn === column) {
      this.sortDirection = this.sortDirection === 'asc' ? 'desc' : 'asc';
      this.currentPage = 1;
      return;
    }

    this.sortColumn = column;
    this.sortDirection = column === 'accountHolderName' ? 'asc' : 'desc';
    this.currentPage = 1;
  }

  goToPreviousPage(): void {
    this.currentPage = Math.max(this.safeCurrentPage - 1, 1);
  }

  goToNextPage(): void {
    this.currentPage = Math.min(this.safeCurrentPage + 1, this.totalPages);
  }

  sortLabel(column: SortColumn): string {
    if (this.sortColumn !== column) {
      return 'Sort';
    }

    return this.sortDirection === 'asc' ? 'Sorted ascending' : 'Sorted descending';
  }

  sortIcon(column: SortColumn): string {
    if (this.sortColumn !== column) {
      return '';
    }

    return this.sortDirection === 'asc' ? '^' : 'v';
  }

  statusClass(status: string): string {
    return 'status-badge status-' + status.toLowerCase();
  }

  formatCurrency(amount: number): string {
    return amount.toLocaleString('en-US', {
      style: 'currency',
      currency: 'USD'
    });
  }

  private compareTransactions(a: Transaction, b: Transaction): number {
    switch (this.sortColumn) {
      case 'transactionDate':
        return a.transactionDate.localeCompare(b.transactionDate);
      case 'accountHolderName':
        return a.accountHolderName.localeCompare(b.accountHolderName);
      case 'amount':
        return a.amount - b.amount;
    }
  }
}
