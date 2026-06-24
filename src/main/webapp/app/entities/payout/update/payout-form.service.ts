import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IPayout, NewPayout } from '../payout.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IPayout for edit and NewPayoutFormGroupInput for create.
 */
type PayoutFormGroupInput = IPayout | PartialWithRequiredKeyOf<NewPayout>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IPayout | NewPayout> = Omit<T, 'createdAt'> & {
  createdAt?: string | null;
};

type PayoutFormRawValue = FormValueOf<IPayout>;

type NewPayoutFormRawValue = FormValueOf<NewPayout>;

type PayoutFormDefaults = Pick<NewPayout, 'id' | 'createdAt'>;

type PayoutFormGroupContent = {
  id: FormControl<PayoutFormRawValue['id'] | NewPayout['id']>;
  reference: FormControl<PayoutFormRawValue['reference']>;
  amount: FormControl<PayoutFormRawValue['amount']>;
  operator: FormControl<PayoutFormRawValue['operator']>;
  status: FormControl<PayoutFormRawValue['status']>;
  createdAt: FormControl<PayoutFormRawValue['createdAt']>;
  beneficiary: FormControl<PayoutFormRawValue['beneficiary']>;
  tontine: FormControl<PayoutFormRawValue['tontine']>;
};

export type PayoutFormGroup = FormGroup<PayoutFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class PayoutFormService {
  createPayoutFormGroup(payout?: PayoutFormGroupInput): PayoutFormGroup {
    const payoutRawValue = this.convertPayoutToPayoutRawValue({
      ...this.getFormDefaults(),
      ...(payout ?? { id: null }),
    });
    return new FormGroup<PayoutFormGroupContent>({
      id: new FormControl(
        { value: payoutRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      reference: new FormControl(payoutRawValue.reference, {
        validators: [Validators.required],
      }),
      amount: new FormControl(payoutRawValue.amount, {
        validators: [Validators.required],
      }),
      operator: new FormControl(payoutRawValue.operator, {
        validators: [Validators.required],
      }),
      status: new FormControl(payoutRawValue.status, {
        validators: [Validators.required],
      }),
      createdAt: new FormControl(payoutRawValue.createdAt, {
        validators: [Validators.required],
      }),
      beneficiary: new FormControl(payoutRawValue.beneficiary),
      tontine: new FormControl(payoutRawValue.tontine),
    });
  }

  getPayout(form: PayoutFormGroup): IPayout | NewPayout {
    return this.convertPayoutRawValueToPayout(form.getRawValue() as PayoutFormRawValue | NewPayoutFormRawValue);
  }

  resetForm(form: PayoutFormGroup, payout: PayoutFormGroupInput): void {
    const payoutRawValue = this.convertPayoutToPayoutRawValue({ ...this.getFormDefaults(), ...payout });
    form.reset({
      ...payoutRawValue,
      id: { value: payoutRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): PayoutFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      createdAt: currentTime,
    };
  }

  private convertPayoutRawValueToPayout(rawPayout: PayoutFormRawValue | NewPayoutFormRawValue): IPayout | NewPayout {
    return {
      ...rawPayout,
      createdAt: dayjs(rawPayout.createdAt, DATE_TIME_FORMAT),
    };
  }

  private convertPayoutToPayoutRawValue(
    payout: IPayout | (Partial<NewPayout> & PayoutFormDefaults),
  ): PayoutFormRawValue | PartialWithRequiredKeyOf<NewPayoutFormRawValue> {
    return {
      ...payout,
      createdAt: payout.createdAt ? payout.createdAt.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
