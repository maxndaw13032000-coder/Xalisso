import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { ITransaction, NewTransaction } from '../transaction.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ITransaction for edit and NewTransactionFormGroupInput for create.
 */
type TransactionFormGroupInput = ITransaction | PartialWithRequiredKeyOf<NewTransaction>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends ITransaction | NewTransaction> = Omit<T, 'createdAt' | 'paidAt'> & {
  createdAt?: string | null;
  paidAt?: string | null;
};

type TransactionFormRawValue = FormValueOf<ITransaction>;

type NewTransactionFormRawValue = FormValueOf<NewTransaction>;

type TransactionFormDefaults = Pick<NewTransaction, 'id' | 'createdAt' | 'tontines'>;

type TransactionFormGroupContent = {
  id: FormControl<TransactionFormRawValue['id'] | NewTransaction['id']>;
  reference: FormControl<TransactionFormRawValue['reference']>;
  contributionAmount: FormControl<TransactionFormRawValue['contributionAmount']>;
  operator: FormControl<TransactionFormRawValue['operator']>;
  status: FormControl<TransactionFormRawValue['status']>;
  createdAt: FormControl<TransactionFormRawValue['createdAt']>;
  providerPaymentId: FormControl<TransactionFormRawValue['providerPaymentId']>;
  webhookEventId: FormControl<TransactionFormRawValue['webhookEventId']>;
  paidAt: FormControl<TransactionFormRawValue['paidAt']>;
  receiptNumber: FormControl<TransactionFormRawValue['receiptNumber']>;
  receiptContent: FormControl<TransactionFormRawValue['receiptContent']>;
  sender: FormControl<TransactionFormRawValue['sender']>;
  receiver: FormControl<TransactionFormRawValue['receiver']>;
  tontines: FormControl<TransactionFormRawValue['tontines']>;
};

export type TransactionFormGroup = FormGroup<TransactionFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class TransactionFormService {
  createTransactionFormGroup(transaction?: TransactionFormGroupInput): TransactionFormGroup {
    const transactionRawValue = this.convertTransactionToTransactionRawValue({
      ...this.getFormDefaults(),
      ...(transaction ?? { id: null }),
    });
    return new FormGroup<TransactionFormGroupContent>({
      id: new FormControl(
        { value: transactionRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      reference: new FormControl(transactionRawValue.reference, {
        validators: [Validators.required],
      }),
      contributionAmount: new FormControl(transactionRawValue.contributionAmount, {
        validators: [Validators.required],
      }),
      operator: new FormControl(transactionRawValue.operator, {
        validators: [Validators.required],
      }),
      status: new FormControl(transactionRawValue.status, {
        validators: [Validators.required],
      }),
      createdAt: new FormControl(transactionRawValue.createdAt, {
        validators: [Validators.required],
      }),
      providerPaymentId: new FormControl(transactionRawValue.providerPaymentId),
      webhookEventId: new FormControl(transactionRawValue.webhookEventId),
      paidAt: new FormControl(transactionRawValue.paidAt),
      receiptNumber: new FormControl(transactionRawValue.receiptNumber),
      receiptContent: new FormControl(transactionRawValue.receiptContent),
      sender: new FormControl(transactionRawValue.sender),
      receiver: new FormControl(transactionRawValue.receiver),
      tontines: new FormControl(transactionRawValue.tontines ?? []),
    });
  }

  getTransaction(form: TransactionFormGroup): ITransaction | NewTransaction {
    return this.convertTransactionRawValueToTransaction(form.getRawValue() as TransactionFormRawValue | NewTransactionFormRawValue);
  }

  resetForm(form: TransactionFormGroup, transaction: TransactionFormGroupInput): void {
    const transactionRawValue = this.convertTransactionToTransactionRawValue({ ...this.getFormDefaults(), ...transaction });
    form.reset({
      ...transactionRawValue,
      id: { value: transactionRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): TransactionFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      createdAt: currentTime,
      tontines: [],
    };
  }

  private convertTransactionRawValueToTransaction(
    rawTransaction: TransactionFormRawValue | NewTransactionFormRawValue,
  ): ITransaction | NewTransaction {
    return {
      ...rawTransaction,
      createdAt: dayjs(rawTransaction.createdAt, DATE_TIME_FORMAT),
      paidAt: rawTransaction.paidAt ? dayjs(rawTransaction.paidAt, DATE_TIME_FORMAT) : undefined,
    };
  }

  private convertTransactionToTransactionRawValue(
    transaction: ITransaction | (Partial<NewTransaction> & TransactionFormDefaults),
  ): TransactionFormRawValue | PartialWithRequiredKeyOf<NewTransactionFormRawValue> {
    return {
      ...transaction,
      createdAt: transaction.createdAt ? transaction.createdAt.format(DATE_TIME_FORMAT) : undefined,
      paidAt: transaction.paidAt ? transaction.paidAt.format(DATE_TIME_FORMAT) : undefined,
      tontines: transaction.tontines ?? [],
    };
  }
}
