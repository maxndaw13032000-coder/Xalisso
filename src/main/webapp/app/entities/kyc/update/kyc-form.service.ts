import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IKyc, NewKyc } from '../kyc.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IKyc for edit and NewKycFormGroupInput for create.
 */
type KycFormGroupInput = IKyc | PartialWithRequiredKeyOf<NewKyc>;

type KycFormDefaults = Pick<NewKyc, 'id'>;

type KycFormGroupContent = {
  id: FormControl<IKyc['id'] | NewKyc['id']>;
  idCardNumber: FormControl<IKyc['idCardNumber']>;
  idCardRecto: FormControl<IKyc['idCardRecto']>;
  idCardRectoContentType: FormControl<IKyc['idCardRectoContentType']>;
  idCardVerso: FormControl<IKyc['idCardVerso']>;
  idCardVersoContentType: FormControl<IKyc['idCardVersoContentType']>;
};

export type KycFormGroup = FormGroup<KycFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class KycFormService {
  createKycFormGroup(kyc?: KycFormGroupInput): KycFormGroup {
    const kycRawValue = {
      ...this.getFormDefaults(),
      ...(kyc ?? { id: null }),
    };
    return new FormGroup<KycFormGroupContent>({
      id: new FormControl(
        { value: kycRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      idCardNumber: new FormControl(kycRawValue.idCardNumber, {
        validators: [Validators.required],
      }),
      idCardRecto: new FormControl(kycRawValue.idCardRecto, {
        validators: [Validators.required],
      }),
      idCardRectoContentType: new FormControl(kycRawValue.idCardRectoContentType),
      idCardVerso: new FormControl(kycRawValue.idCardVerso, {
        validators: [Validators.required],
      }),
      idCardVersoContentType: new FormControl(kycRawValue.idCardVersoContentType),
    });
  }

  getKyc(form: KycFormGroup): IKyc | NewKyc {
    return form.getRawValue() as IKyc | NewKyc;
  }

  resetForm(form: KycFormGroup, kyc: KycFormGroupInput): void {
    const kycRawValue = { ...this.getFormDefaults(), ...kyc };
    form.reset({
      ...kycRawValue,
      id: { value: kycRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): KycFormDefaults {
    return {
      id: null,
    };
  }
}
