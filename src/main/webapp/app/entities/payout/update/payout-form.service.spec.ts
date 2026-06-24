import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../payout.test-samples';

import { PayoutFormService } from './payout-form.service';

describe('Payout Form Service', () => {
  let service: PayoutFormService;

  beforeEach(() => {
    service = TestBed.inject(PayoutFormService);
  });

  describe('Service methods', () => {
    describe('createPayoutFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createPayoutFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            reference: expect.any(Object),
            amount: expect.any(Object),
            operator: expect.any(Object),
            status: expect.any(Object),
            createdAt: expect.any(Object),
            beneficiary: expect.any(Object),
            tontine: expect.any(Object),
          }),
        );
      });

      it('passing IPayout should create a new form with FormGroup', () => {
        const formGroup = service.createPayoutFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            reference: expect.any(Object),
            amount: expect.any(Object),
            operator: expect.any(Object),
            status: expect.any(Object),
            createdAt: expect.any(Object),
            beneficiary: expect.any(Object),
            tontine: expect.any(Object),
          }),
        );
      });
    });

    describe('getPayout', () => {
      it('should return NewPayout for default Payout initial value', () => {
        const formGroup = service.createPayoutFormGroup(sampleWithNewData);

        const payout = service.getPayout(formGroup);

        expect(payout).toMatchObject(sampleWithNewData);
      });

      it('should return NewPayout for empty Payout initial value', () => {
        const formGroup = service.createPayoutFormGroup();

        const payout = service.getPayout(formGroup);

        expect(payout).toMatchObject({});
      });

      it('should return IPayout', () => {
        const formGroup = service.createPayoutFormGroup(sampleWithRequiredData);

        const payout = service.getPayout(formGroup);

        expect(payout).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IPayout should not enable id FormControl', () => {
        const formGroup = service.createPayoutFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewPayout should disable id FormControl', () => {
        const formGroup = service.createPayoutFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
