import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../tontine.test-samples';

import { TontineFormService } from './tontine-form.service';

describe('Tontine Form Service', () => {
  let service: TontineFormService;

  beforeEach(() => {
    service = TestBed.inject(TontineFormService);
  });

  describe('Service methods', () => {
    describe('createTontineFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createTontineFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            name: expect.any(Object),
            jackpot: expect.any(Object),
            contributionAmount: expect.any(Object),
            description: expect.any(Object),
            maxMembers: expect.any(Object),
            frequency: expect.any(Object),
            startDate: expect.any(Object),
            endDate: expect.any(Object),
            userProfiles: expect.any(Object),
            transactions: expect.any(Object),
          }),
        );
      });

      it('passing ITontine should create a new form with FormGroup', () => {
        const formGroup = service.createTontineFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            name: expect.any(Object),
            jackpot: expect.any(Object),
            contributionAmount: expect.any(Object),
            description: expect.any(Object),
            maxMembers: expect.any(Object),
            frequency: expect.any(Object),
            startDate: expect.any(Object),
            endDate: expect.any(Object),
            userProfiles: expect.any(Object),
            transactions: expect.any(Object),
          }),
        );
      });
    });

    describe('getTontine', () => {
      it('should return NewTontine for default Tontine initial value', () => {
        const formGroup = service.createTontineFormGroup(sampleWithNewData);

        const tontine = service.getTontine(formGroup);

        expect(tontine).toMatchObject(sampleWithNewData);
      });

      it('should return NewTontine for empty Tontine initial value', () => {
        const formGroup = service.createTontineFormGroup();

        const tontine = service.getTontine(formGroup);

        expect(tontine).toMatchObject({});
      });

      it('should return ITontine', () => {
        const formGroup = service.createTontineFormGroup(sampleWithRequiredData);

        const tontine = service.getTontine(formGroup);

        expect(tontine).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ITontine should not enable id FormControl', () => {
        const formGroup = service.createTontineFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewTontine should disable id FormControl', () => {
        const formGroup = service.createTontineFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
