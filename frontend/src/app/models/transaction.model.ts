export type TransactionStatus = 'Pending' | 'Settled' | 'Failed';

export interface Transaction {
  id: number;
  transactionDate: string; // ISO format YYYY-MM-DD
  accountNumber: string;
  accountHolderName: string;
  amount: number;
  status: TransactionStatus;
}

/**
 * Shape of the payload sent to POST /transactions.
 * Status is deliberately omitted - the backend assigns it randomly.
 */
export interface CreateTransactionRequest {
  transactionDate: string;
  accountNumber: string;
  accountHolderName: string;
  amount: number;
}
