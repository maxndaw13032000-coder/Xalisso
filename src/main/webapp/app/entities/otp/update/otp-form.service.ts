import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IOtp, NewOtp } from '../otp.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IOtp for edit and NewOtpFormGroupInput for create.
 */
type OtpFormGroupInput = IOtp | PartialWithRequiredKeyOf<NewOtp>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IOtp | NewOtp> = Omit<T, 'expirationDate'> & {
  expirationDate?: string | null;
};

type OtpFormRawValue = FormValueOf<IOtp>;

type NewOtpFormRawValue = FormValueOf<NewOtp>;

type OtpFormDefaults = Pick<NewOtp, 'id' | 'expirationDate'>;

type OtpFormGroupContent = {
  id: FormControl<OtpFormRawValue['id'] | NewOtp['id']>;
  phoneNumber: FormControl<OtpFormRawValue['phoneNumber']>;
  indicative: FormControl<OtpFormRawValue['indicative']>;
  code: FormControl<OtpFormRawValue['code']>;
  expirationDate: FormControl<OtpFormRawValue['expirationDate']>;
  userProfile: FormControl<OtpFormRawValue['userProfile']>;
};

export type OtpFormGroup = FormGroup<OtpFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class OtpFormService {
  createOtpFormGroup(otp?: OtpFormGroupInput): OtpFormGroup {
    const otpRawValue = this.convertOtpToOtpRawValue({
      ...this.getFormDefaults(),
      ...(otp ?? { id: null }),
    });
    return new FormGroup<OtpFormGroupContent>({
      id: new FormControl(
        { value: otpRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      phoneNumber: new FormControl(otpRawValue.phoneNumber, {
        validators: [Validators.required],
      }),
      indicative: new FormControl(otpRawValue.indicative, {
        validators: [Validators.required],
      }),
      code: new FormControl(otpRawValue.code, {
        validators: [Validators.required],
      }),
      expirationDate: new FormControl(otpRawValue.expirationDate, {
        validators: [Validators.required],
      }),
      userProfile: new FormControl(otpRawValue.userProfile, {
        validators: [Validators.required],
      }),
    });
  }

  getOtp(form: OtpFormGroup): IOtp | NewOtp {
    return this.convertOtpRawValueToOtp(form.getRawValue() as OtpFormRawValue | NewOtpFormRawValue);
  }

  resetForm(form: OtpFormGroup, otp: OtpFormGroupInput): void {
    const otpRawValue = this.convertOtpToOtpRawValue({ ...this.getFormDefaults(), ...otp });
    form.reset({
      ...otpRawValue,
      id: { value: otpRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): OtpFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      expirationDate: currentTime,
    };
  }

  private convertOtpRawValueToOtp(rawOtp: OtpFormRawValue | NewOtpFormRawValue): IOtp | NewOtp {
    return {
      ...rawOtp,
      expirationDate: dayjs(rawOtp.expirationDate, DATE_TIME_FORMAT),
    };
  }

  private convertOtpToOtpRawValue(
    otp: IOtp | (Partial<NewOtp> & OtpFormDefaults),
  ): OtpFormRawValue | PartialWithRequiredKeyOf<NewOtpFormRawValue> {
    return {
      ...otp,
      expirationDate: otp.expirationDate ? otp.expirationDate.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
