import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Output } from '@angular/core';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { CreateTransactionRequest } from '../../models/transaction.model';

@Component({
  selector: 'app-add-transaction-modal',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './add-transaction-modal.component.html',
  styleUrl: './add-transaction-modal.component.css'
})
export class AddTransactionModalComponent {
  @Output() closed = new EventEmitter<void>();
  @Output() submitted = new EventEmitter<CreateTransactionRequest>();

  submitting = false;
  serverError: string | null = null;
  readonly today = this.formatDate(new Date());

  form = this.fb.group({
    transactionDate: ['', [Validators.required, this.notFutureDateValidator.bind(this)]],
    accountNumber: [
      '',
      [Validators.required, Validators.pattern(/^[0-9-]{4,32}$/)]
    ],
    accountHolderName: ['', [Validators.required, Validators.minLength(2)]],
    amount: [null as number | null, [Validators.required, Validators.min(0.01)]]
  });

  constructor(private fb: FormBuilder) {}

  get f() {
    return this.form.controls;
  }

  onBackdropClick(): void {
    this.close();
  }

  close(): void {
    this.closed.emit();
  }

  onSubmit(): void {
    this.serverError = null;

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    this.submitting = true;

    this.submitted.emit({
      transactionDate: value.transactionDate as string,
      accountNumber: value.accountNumber as string,
      accountHolderName: value.accountHolderName as string,
      amount: Number(value.amount)
    });
  }

  /** Called by the parent if the API call fails, so we can show an error and re-enable the form. */
  showError(message: string): void {
    this.submitting = false;
    this.serverError = message;
  }

  private notFutureDateValidator(control: AbstractControl): ValidationErrors | null {
    if (!control.value) {
      return null;
    }

    return control.value > this.today ? { futureDate: true } : null;
  }

  private formatDate(date: Date): string {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');

    return `${year}-${month}-${day}`;
  }
}
