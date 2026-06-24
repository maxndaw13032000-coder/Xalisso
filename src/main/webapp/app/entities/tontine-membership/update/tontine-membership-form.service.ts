import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { ITontineMembership, NewTontineMembership } from '../tontine-membership.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ITontineMembership for edit and NewTontineMembershipFormGroupInput for create.
 */
type TontineMembershipFormGroupInput = ITontineMembership | PartialWithRequiredKeyOf<NewTontineMembership>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends ITontineMembership | NewTontineMembership> = Omit<T, 'joinedAt'> & {
  joinedAt?: string | null;
};

type TontineMembershipFormRawValue = FormValueOf<ITontineMembership>;

type NewTontineMembershipFormRawValue = FormValueOf<NewTontineMembership>;

type TontineMembershipFormDefaults = Pick<NewTontineMembership, 'id' | 'joinedAt'>;

type TontineMembershipFormGroupContent = {
  id: FormControl<TontineMembershipFormRawValue['id'] | NewTontineMembership['id']>;
  drawOrder: FormControl<TontineMembershipFormRawValue['drawOrder']>;
  joinedAt: FormControl<TontineMembershipFormRawValue['joinedAt']>;
  user: FormControl<TontineMembershipFormRawValue['user']>;
  tontine: FormControl<TontineMembershipFormRawValue['tontine']>;
};

export type TontineMembershipFormGroup = FormGroup<TontineMembershipFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class TontineMembershipFormService {
  createTontineMembershipFormGroup(tontineMembership?: TontineMembershipFormGroupInput): TontineMembershipFormGroup {
    const tontineMembershipRawValue = this.convertTontineMembershipToTontineMembershipRawValue({
      ...this.getFormDefaults(),
      ...(tontineMembership ?? { id: null }),
    });
    return new FormGroup<TontineMembershipFormGroupContent>({
      id: new FormControl(
        { value: tontineMembershipRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      drawOrder: new FormControl(tontineMembershipRawValue.drawOrder),
      joinedAt: new FormControl(tontineMembershipRawValue.joinedAt),
      user: new FormControl(tontineMembershipRawValue.user),
      tontine: new FormControl(tontineMembershipRawValue.tontine),
    });
  }

  getTontineMembership(form: TontineMembershipFormGroup): ITontineMembership | NewTontineMembership {
    return this.convertTontineMembershipRawValueToTontineMembership(
      form.getRawValue() as TontineMembershipFormRawValue | NewTontineMembershipFormRawValue,
    );
  }

  resetForm(form: TontineMembershipFormGroup, tontineMembership: TontineMembershipFormGroupInput): void {
    const tontineMembershipRawValue = this.convertTontineMembershipToTontineMembershipRawValue({
      ...this.getFormDefaults(),
      ...tontineMembership,
    });
    form.reset({
      ...tontineMembershipRawValue,
      id: { value: tontineMembershipRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): TontineMembershipFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      joinedAt: currentTime,
    };
  }

  private convertTontineMembershipRawValueToTontineMembership(
    rawTontineMembership: TontineMembershipFormRawValue | NewTontineMembershipFormRawValue,
  ): ITontineMembership | NewTontineMembership {
    return {
      ...rawTontineMembership,
      joinedAt: dayjs(rawTontineMembership.joinedAt, DATE_TIME_FORMAT),
    };
  }

  private convertTontineMembershipToTontineMembershipRawValue(
    tontineMembership: ITontineMembership | (Partial<NewTontineMembership> & TontineMembershipFormDefaults),
  ): TontineMembershipFormRawValue | PartialWithRequiredKeyOf<NewTontineMembershipFormRawValue> {
    return {
      ...tontineMembership,
      joinedAt: tontineMembership.joinedAt ? tontineMembership.joinedAt.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
