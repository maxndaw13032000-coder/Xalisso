import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { TransactionService } from 'app/entities/transaction/service/transaction.service';
import { ITransaction } from 'app/entities/transaction/transaction.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { TontineService } from '../service/tontine.service';
import { ITontine } from '../tontine.model';

import { TontineFormService } from './tontine-form.service';
import { TontineUpdate } from './tontine-update';

describe('Tontine Management Update Component', () => {
  let comp: TontineUpdate;
  let fixture: ComponentFixture<TontineUpdate>;
  let activatedRoute: ActivatedRoute;
  let tontineFormService: TontineFormService;
  let tontineService: TontineService;
  let userProfileService: UserProfileService;
  let transactionService: TransactionService;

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

    fixture = TestBed.createComponent(TontineUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    tontineFormService = TestBed.inject(TontineFormService);
    tontineService = TestBed.inject(TontineService);
    userProfileService = TestBed.inject(UserProfileService);
    transactionService = TestBed.inject(TransactionService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call UserProfile query and add missing value', () => {
      const tontine: ITontine = { id: 30278 };
      const userProfiles: IUserProfile[] = [{ id: 22058 }];
      tontine.userProfiles = userProfiles;

      const userProfileCollection: IUserProfile[] = [{ id: 22058 }];
      vitest.spyOn(userProfileService, 'query').mockReturnValue(of(new HttpResponse({ body: userProfileCollection })));
      const additionalUserProfiles = [...userProfiles];
      const expectedCollection: IUserProfile[] = [...additionalUserProfiles, ...userProfileCollection];
      vitest.spyOn(userProfileService, 'addUserProfileToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ tontine });
      comp.ngOnInit();

      expect(userProfileService.query).toHaveBeenCalled();
      expect(userProfileService.addUserProfileToCollectionIfMissing).toHaveBeenCalledWith(
        userProfileCollection,
        ...additionalUserProfiles.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.userProfilesSharedCollection()).toEqual(expectedCollection);
    });

    it('should call Transaction query and add missing value', () => {
      const tontine: ITontine = { id: 30278 };
      const transactions: ITransaction[] = [{ id: 29476 }];
      tontine.transactions = transactions;

      const transactionCollection: ITransaction[] = [{ id: 29476 }];
      vitest.spyOn(transactionService, 'query').mockReturnValue(of(new HttpResponse({ body: transactionCollection })));
      const additionalTransactions = [...transactions];
      const expectedCollection: ITransaction[] = [...additionalTransactions, ...transactionCollection];
      vitest.spyOn(transactionService, 'addTransactionToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ tontine });
      comp.ngOnInit();

      expect(transactionService.query).toHaveBeenCalled();
      expect(transactionService.addTransactionToCollectionIfMissing).toHaveBeenCalledWith(
        transactionCollection,
        ...additionalTransactions.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.transactionsSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const tontine: ITontine = { id: 30278 };
      const userProfile: IUserProfile = { id: 22058 };
      tontine.userProfiles = [userProfile];
      const transaction: ITransaction = { id: 29476 };
      tontine.transactions = [transaction];

      activatedRoute.data = of({ tontine });
      comp.ngOnInit();

      expect(comp.userProfilesSharedCollection()).toContainEqual(userProfile);
      expect(comp.transactionsSharedCollection()).toContainEqual(transaction);
      expect(comp.tontine).toEqual(tontine);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<ITontine>();
      const tontine = { id: 22709 };
      vitest.spyOn(tontineFormService, 'getTontine').mockReturnValue(tontine);
      vitest.spyOn(tontineService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ tontine });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(tontine);
      saveSubject.complete();

      // THEN
      expect(tontineFormService.getTontine).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(tontineService.update).toHaveBeenCalledWith(expect.objectContaining(tontine));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<ITontine>();
      const tontine = { id: 22709 };
      vitest.spyOn(tontineFormService, 'getTontine').mockReturnValue({ id: null });
      vitest.spyOn(tontineService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ tontine: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(tontine);
      saveSubject.complete();

      // THEN
      expect(tontineFormService.getTontine).toHaveBeenCalled();
      expect(tontineService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<ITontine>();
      const tontine = { id: 22709 };
      vitest.spyOn(tontineService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ tontine });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(tontineService.update).toHaveBeenCalled();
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

    describe('compareTransaction', () => {
      it('should forward to transactionService', () => {
        const entity = { id: 29476 };
        const entity2 = { id: 15110 };
        vitest.spyOn(transactionService, 'compareTransaction');
        comp.compareTransaction(entity, entity2);
        expect(transactionService.compareTransaction).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
