import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IUserProfile, NewUserProfile } from '../user-profile.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IUserProfile for edit and NewUserProfileFormGroupInput for create.
 */
type UserProfileFormGroupInput = IUserProfile | PartialWithRequiredKeyOf<NewUserProfile>;

type UserProfileFormDefaults = Pick<NewUserProfile, 'id' | 'isVerify' | 'isKycVerified' | 'tontines' | 'notifications'>;

type UserProfileFormGroupContent = {
  id: FormControl<IUserProfile['id'] | NewUserProfile['id']>;
  phoneNumber: FormControl<IUserProfile['phoneNumber']>;
  indicative: FormControl<IUserProfile['indicative']>;
  gender: FormControl<IUserProfile['gender']>;
  isVerify: FormControl<IUserProfile['isVerify']>;
  isKycVerified: FormControl<IUserProfile['isKycVerified']>;
  user: FormControl<IUserProfile['user']>;
  kyc: FormControl<IUserProfile['kyc']>;
  tontines: FormControl<IUserProfile['tontines']>;
  notifications: FormControl<IUserProfile['notifications']>;
};

export type UserProfileFormGroup = FormGroup<UserProfileFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class UserProfileFormService {
  createUserProfileFormGroup(userProfile?: UserProfileFormGroupInput): UserProfileFormGroup {
    const userProfileRawValue = {
      ...this.getFormDefaults(),
      ...(userProfile ?? { id: null }),
    };
    return new FormGroup<UserProfileFormGroupContent>({
      id: new FormControl(
        { value: userProfileRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      phoneNumber: new FormControl(userProfileRawValue.phoneNumber, {
        validators: [Validators.required],
      }),
      indicative: new FormControl(userProfileRawValue.indicative, {
        validators: [Validators.required],
      }),
      gender: new FormControl(userProfileRawValue.gender),
      isVerify: new FormControl(userProfileRawValue.isVerify, {
        validators: [Validators.required],
      }),
      isKycVerified: new FormControl(userProfileRawValue.isKycVerified, {
        validators: [Validators.required],
      }),
      user: new FormControl(userProfileRawValue.user),
      kyc: new FormControl(userProfileRawValue.kyc),
      tontines: new FormControl(userProfileRawValue.tontines ?? []),
      notifications: new FormControl(userProfileRawValue.notifications ?? []),
    });
  }

  getUserProfile(form: UserProfileFormGroup): IUserProfile | NewUserProfile {
    return form.getRawValue() as IUserProfile | NewUserProfile;
  }

  resetForm(form: UserProfileFormGroup, userProfile: UserProfileFormGroupInput): void {
    const userProfileRawValue = { ...this.getFormDefaults(), ...userProfile };
    form.reset({
      ...userProfileRawValue,
      id: { value: userProfileRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): UserProfileFormDefaults {
    return {
      id: null,
      isVerify: false,
      isKycVerified: false,
      tontines: [],
      notifications: [],
    };
  }
}
