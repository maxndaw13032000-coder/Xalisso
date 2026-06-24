import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../otp.test-samples';

import { OtpFormService } from './otp-form.service';

describe('Otp Form Service', () => {
  let service: OtpFormService;

  beforeEach(() => {
    service = TestBed.inject(OtpFormService);
  });

  describe('Service methods', () => {
    describe('createOtpFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createOtpFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            phoneNumber: expect.any(Object),
            indicative: expect.any(Object),
            code: expect.any(Object),
            expirationDate: expect.any(Object),
            userProfile: expect.any(Object),
          }),
        );
      });

      it('passing IOtp should create a new form with FormGroup', () => {
        const formGroup = service.createOtpFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            phoneNumber: expect.any(Object),
            indicative: expect.any(Object),
            code: expect.any(Object),
            expirationDate: expect.any(Object),
            userProfile: expect.any(Object),
          }),
        );
      });
    });

    describe('getOtp', () => {
      it('should return NewOtp for default Otp initial value', () => {
        const formGroup = service.createOtpFormGroup(sampleWithNewData);

        const otp = service.getOtp(formGroup);

        expect(otp).toMatchObject(sampleWithNewData);
      });

      it('should return NewOtp for empty Otp initial value', () => {
        const formGroup = service.createOtpFormGroup();

        const otp = service.getOtp(formGroup);

        expect(otp).toMatchObject({});
      });

      it('should return IOtp', () => {
        const formGroup = service.createOtpFormGroup(sampleWithRequiredData);

        const otp = service.getOtp(formGroup);

        expect(otp).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IOtp should not enable id FormControl', () => {
        const formGroup = service.createOtpFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewOtp should disable id FormControl', () => {
        const formGroup = service.createOtpFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
