import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IKyc } from '../kyc.model';
import { KycService } from '../service/kyc.service';

import { KycFormService } from './kyc-form.service';
import { KycUpdate } from './kyc-update';

describe('Kyc Management Update Component', () => {
  let comp: KycUpdate;
  let fixture: ComponentFixture<KycUpdate>;
  let activatedRoute: ActivatedRoute;
  let kycFormService: KycFormService;
  let kycService: KycService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [TranslateModule.forRoot()],
      providers: [
        provideHttpClientTesting(),
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    });

    fixture = TestBed.createComponent(KycUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    kycFormService = TestBed.inject(KycFormService);
    kycService = TestBed.inject(KycService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should update editForm', () => {
      const kyc: IKyc = { id: 1441 };

      activatedRoute.data = of({ kyc });
      comp.ngOnInit();

      expect(comp.kyc).toEqual(kyc);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IKyc>();
      const kyc = { id: 19546 };
      vitest.spyOn(kycFormService, 'getKyc').mockReturnValue(kyc);
      vitest.spyOn(kycService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ kyc });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(kyc);
      saveSubject.complete();

      // THEN
      expect(kycFormService.getKyc).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(kycService.update).toHaveBeenCalledWith(expect.objectContaining(kyc));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IKyc>();
      const kyc = { id: 19546 };
      vitest.spyOn(kycFormService, 'getKyc').mockReturnValue({ id: null });
      vitest.spyOn(kycService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ kyc: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(kyc);
      saveSubject.complete();

      // THEN
      expect(kycFormService.getKyc).toHaveBeenCalled();
      expect(kycService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IKyc>();
      const kyc = { id: 19546 };
      vitest.spyOn(kycService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ kyc });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(kycService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
