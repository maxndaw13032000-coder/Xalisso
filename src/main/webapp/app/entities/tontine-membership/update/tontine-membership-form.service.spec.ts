import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../tontine-membership.test-samples';

import { TontineMembershipFormService } from './tontine-membership-form.service';

describe('TontineMembership Form Service', () => {
  let service: TontineMembershipFormService;

  beforeEach(() => {
    service = TestBed.inject(TontineMembershipFormService);
  });

  describe('Service methods', () => {
    describe('createTontineMembershipFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createTontineMembershipFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            drawOrder: expect.any(Object),
            joinedAt: expect.any(Object),
            user: expect.any(Object),
            tontine: expect.any(Object),
          }),
        );
      });

      it('passing ITontineMembership should create a new form with FormGroup', () => {
        const formGroup = service.createTontineMembershipFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            drawOrder: expect.any(Object),
            joinedAt: expect.any(Object),
            user: expect.any(Object),
            tontine: expect.any(Object),
          }),
        );
      });
    });

    describe('getTontineMembership', () => {
      it('should return NewTontineMembership for default TontineMembership initial value', () => {
        const formGroup = service.createTontineMembershipFormGroup(sampleWithNewData);

        const tontineMembership = service.getTontineMembership(formGroup);

        expect(tontineMembership).toMatchObject(sampleWithNewData);
      });

      it('should return NewTontineMembership for empty TontineMembership initial value', () => {
        const formGroup = service.createTontineMembershipFormGroup();

        const tontineMembership = service.getTontineMembership(formGroup);

        expect(tontineMembership).toMatchObject({});
      });

      it('should return ITontineMembership', () => {
        const formGroup = service.createTontineMembershipFormGroup(sampleWithRequiredData);

        const tontineMembership = service.getTontineMembership(formGroup);

        expect(tontineMembership).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ITontineMembership should not enable id FormControl', () => {
        const formGroup = service.createTontineMembershipFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewTontineMembership should disable id FormControl', () => {
        const formGroup = service.createTontineMembershipFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
