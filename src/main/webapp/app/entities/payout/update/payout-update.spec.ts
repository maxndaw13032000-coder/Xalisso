import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { TontineService } from 'app/entities/tontine/service/tontine.service';
import { ITontine } from 'app/entities/tontine/tontine.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { IPayout } from '../payout.model';
import { PayoutService } from '../service/payout.service';

import { PayoutFormService } from './payout-form.service';
import { PayoutUpdate } from './payout-update';

describe('Payout Management Update Component', () => {
  let comp: PayoutUpdate;
  let fixture: ComponentFixture<PayoutUpdate>;
  let activatedRoute: ActivatedRoute;
  let payoutFormService: PayoutFormService;
  let payoutService: PayoutService;
  let userProfileService: UserProfileService;
  let tontineService: TontineService;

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

    fixture = TestBed.createComponent(PayoutUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    payoutFormService = TestBed.inject(PayoutFormService);
    payoutService = TestBed.inject(PayoutService);
    userProfileService = TestBed.inject(UserProfileService);
    tontineService = TestBed.inject(TontineService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call UserProfile query and add missing value', () => {
      const payout: IPayout = { id: 16400 };
      const beneficiary: IUserProfile = { id: 22058 };
      payout.beneficiary = beneficiary;

      const userProfileCollection: IUserProfile[] = [{ id: 22058 }];
      vitest.spyOn(userProfileService, 'query').mockReturnValue(of(new HttpResponse({ body: userProfileCollection })));
      const additionalUserProfiles = [beneficiary];
      const expectedCollection: IUserProfile[] = [...additionalUserProfiles, ...userProfileCollection];
      vitest.spyOn(userProfileService, 'addUserProfileToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ payout });
      comp.ngOnInit();

      expect(userProfileService.query).toHaveBeenCalled();
      expect(userProfileService.addUserProfileToCollectionIfMissing).toHaveBeenCalledWith(
        userProfileCollection,
        ...additionalUserProfiles.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.userProfilesSharedCollection()).toEqual(expectedCollection);
    });

    it('should call Tontine query and add missing value', () => {
      const payout: IPayout = { id: 16400 };
      const tontine: ITontine = { id: 22709 };
      payout.tontine = tontine;

      const tontineCollection: ITontine[] = [{ id: 22709 }];
      vitest.spyOn(tontineService, 'query').mockReturnValue(of(new HttpResponse({ body: tontineCollection })));
      const additionalTontines = [tontine];
      const expectedCollection: ITontine[] = [...additionalTontines, ...tontineCollection];
      vitest.spyOn(tontineService, 'addTontineToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ payout });
      comp.ngOnInit();

      expect(tontineService.query).toHaveBeenCalled();
      expect(tontineService.addTontineToCollectionIfMissing).toHaveBeenCalledWith(
        tontineCollection,
        ...additionalTontines.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.tontinesSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const payout: IPayout = { id: 16400 };
      const beneficiary: IUserProfile = { id: 22058 };
      payout.beneficiary = beneficiary;
      const tontine: ITontine = { id: 22709 };
      payout.tontine = tontine;

      activatedRoute.data = of({ payout });
      comp.ngOnInit();

      expect(comp.userProfilesSharedCollection()).toContainEqual(beneficiary);
      expect(comp.tontinesSharedCollection()).toContainEqual(tontine);
      expect(comp.payout).toEqual(payout);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IPayout>();
      const payout = { id: 13459 };
      vitest.spyOn(payoutFormService, 'getPayout').mockReturnValue(payout);
      vitest.spyOn(payoutService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ payout });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(payout);
      saveSubject.complete();

      // THEN
      expect(payoutFormService.getPayout).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(payoutService.update).toHaveBeenCalledWith(expect.objectContaining(payout));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IPayout>();
      const payout = { id: 13459 };
      vitest.spyOn(payoutFormService, 'getPayout').mockReturnValue({ id: null });
      vitest.spyOn(payoutService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ payout: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(payout);
      saveSubject.complete();

      // THEN
      expect(payoutFormService.getPayout).toHaveBeenCalled();
      expect(payoutService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IPayout>();
      const payout = { id: 13459 };
      vitest.spyOn(payoutService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ payout });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(payoutService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareUserProfile', () => {
      it('should forward to userProfileService', () => {
        const entity = { id: 22058 };
        const entity2 = { id: 9009 };
        vitest.spyOn(userProfileService, 'compareUserProfile');
        comp.compareUserProfile(entity, entity2);
        expect(userProfileService.compareUserProfile).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareTontine', () => {
      it('should forward to tontineService', () => {
        const entity = { id: 22709 };
        const entity2 = { id: 30278 };
        vitest.spyOn(tontineService, 'compareTontine');
        comp.compareTontine(entity, entity2);
        expect(tontineService.compareTontine).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
