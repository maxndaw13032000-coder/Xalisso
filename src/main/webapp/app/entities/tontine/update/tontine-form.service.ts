import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { ITontine, NewTontine } from '../tontine.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ITontine for edit and NewTontineFormGroupInput for create.
 */
type TontineFormGroupInput = ITontine | PartialWithRequiredKeyOf<NewTontine>;

type TontineFormDefaults = Pick<NewTontine, 'id' | 'userProfiles' | 'transactions'>;

type TontineFormGroupContent = {
  id: FormControl<ITontine['id'] | NewTontine['id']>;
  name: FormControl<ITontine['name']>;
  jackpot: FormControl<ITontine['jackpot']>;
  contributionAmount: FormControl<ITontine['contributionAmount']>;
  description: FormControl<ITontine['description']>;
  maxMembers: FormControl<ITontine['maxMembers']>;
  frequency: FormControl<ITontine['frequency']>;
  startDate: FormControl<ITontine['startDate']>;
  endDate: FormControl<ITontine['endDate']>;
  userProfiles: FormControl<ITontine['userProfiles']>;
  transactions: FormControl<ITontine['transactions']>;
};

export type TontineFormGroup = FormGroup<TontineFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class TontineFormService {
  createTontineFormGroup(tontine?: TontineFormGroupInput): TontineFormGroup {
    const tontineRawValue = {
      ...this.getFormDefaults(),
      ...(tontine ?? { id: null }),
    };
    return new FormGroup<TontineFormGroupContent>({
      id: new FormControl(
        { value: tontineRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      name: new FormControl(tontineRawValue.name, {
        validators: [Validators.required],
      }),
      jackpot: new FormControl(tontineRawValue.jackpot, {
        validators: [Validators.required],
      }),
      contributionAmount: new FormControl(tontineRawValue.contributionAmount, {
        validators: [Validators.required],
      }),
      description: new FormControl(tontineRawValue.description),
      maxMembers: new FormControl(tontineRawValue.maxMembers, {
        validators: [Validators.required],
      }),
      frequency: new FormControl(tontineRawValue.frequency, {
        validators: [Validators.required],
      }),
      startDate: new FormControl(tontineRawValue.startDate, {
        validators: [Validators.required],
      }),
      endDate: new FormControl(tontineRawValue.endDate, {
        validators: [Validators.required],
      }),
      userProfiles: new FormControl(tontineRawValue.userProfiles ?? []),
      transactions: new FormControl(tontineRawValue.transactions ?? []),
    });
  }

  getTontine(form: TontineFormGroup): ITontine | NewTontine {
    return form.getRawValue() as ITontine | NewTontine;
  }

  resetForm(form: TontineFormGroup, tontine: TontineFormGroupInput): void {
    const tontineRawValue = { ...this.getFormDefaults(), ...tontine };
    form.reset({
      ...tontineRawValue,
      id: { value: tontineRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): TontineFormDefaults {
    return {
      id: null,
      userProfiles: [],
      transactions: [],
    };
  }
}
