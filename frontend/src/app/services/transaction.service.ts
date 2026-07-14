import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { CreateTransactionRequest, Transaction } from '../models/transaction.model';

@Injectable({
  providedIn: 'root'
})
export class TransactionService {
  private readonly baseUrl = `${environment.apiUrl}/transactions`;

  constructor(private http: HttpClient) {}

  getAllTransactions(): Observable<Transaction[]> {
    return this.http.get<Transaction[]>(this.baseUrl);
  }

  createTransaction(request: CreateTransactionRequest): Observable<Transaction> {
    return this.http.post<Transaction>(this.baseUrl, request);
  }

  getErrorMessage(error: unknown): string {
    const fallback = 'Something went wrong. Please try again.';
    const response = (error as { error?: unknown })?.error;

    if (typeof response === 'string') {
      return response;
    }

    if (response && typeof response === 'object') {
      const body = response as { message?: unknown; messages?: unknown; error?: unknown };

      if (Array.isArray(body.messages)) {
        return body.messages.filter(Boolean).join(' ');
      }

      if (typeof body.message === 'string' && body.message.trim()) {
        return body.message;
      }

      if (typeof body.error === 'string' && body.error.trim()) {
        return body.error;
      }
    }

    return fallback;
  }
}
