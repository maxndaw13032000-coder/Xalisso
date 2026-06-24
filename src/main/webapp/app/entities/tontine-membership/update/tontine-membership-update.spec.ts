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
import { TontineMembershipService } from '../service/tontine-membership.service';
import { ITontineMembership } from '../tontine-membership.model';

import { TontineMembershipFormService } from './tontine-membership-form.service';
import { TontineMembershipUpdate } from './tontine-membership-update';

describe('TontineMembership Management Update Component', () => {
  let comp: TontineMembershipUpdate;
  let fixture: ComponentFixture<TontineMembershipUpdate>;
  let activatedRoute: ActivatedRoute;
  let tontineMembershipFormService: TontineMembershipFormService;
  let tontineMembershipService: TontineMembershipService;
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

    fixture = TestBed.createComponent(TontineMembershipUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    tontineMembershipFormService = TestBed.inject(TontineMembershipFormService);
    tontineMembershipService = TestBed.inject(TontineMembershipService);
    userProfileService = TestBed.inject(UserProfileService);
    tontineService = TestBed.inject(TontineService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call UserProfile query and add missing value', () => {
      const tontineMembership: ITontineMembership = { id: 7150 };
      const user: IUserProfile = { id: 22058 };
      tontineMembership.user = user;

      const userProfileCollection: IUserProfile[] = [{ id: 22058 }];
      vitest.spyOn(userProfileService, 'query').mockReturnValue(of(new HttpResponse({ body: userProfileCollection })));
      const additionalUserProfiles = [user];
      const expectedCollection: IUserProfile[] = [...additionalUserProfiles, ...userProfileCollection];
      vitest.spyOn(userProfileService, 'addUserProfileToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ tontineMembership });
      comp.ngOnInit();

      expect(userProfileService.query).toHaveBeenCalled();
      expect(userProfileService.addUserProfileToCollectionIfMissing).toHaveBeenCalledWith(
        userProfileCollection,
        ...additionalUserProfiles.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.userProfilesSharedCollection()).toEqual(expectedCollection);
    });

    it('should call Tontine query and add missing value', () => {
      const tontineMembership: ITontineMembership = { id: 7150 };
      const tontine: ITontine = { id: 22709 };
      tontineMembership.tontine = tontine;

      const tontineCollection: ITontine[] = [{ id: 22709 }];
      vitest.spyOn(tontineService, 'query').mockReturnValue(of(new HttpResponse({ body: tontineCollection })));
      const additionalTontines = [tontine];
      const expectedCollection: ITontine[] = [...additionalTontines, ...tontineCollection];
      vitest.spyOn(tontineService, 'addTontineToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ tontineMembership });
      comp.ngOnInit();

      expect(tontineService.query).toHaveBeenCalled();
      expect(tontineService.addTontineToCollectionIfMissing).toHaveBeenCalledWith(
        tontineCollection,
        ...additionalTontines.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.tontinesSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const tontineMembership: ITontineMembership = { id: 7150 };
      const user: IUserProfile = { id: 22058 };
      tontineMembership.user = user;
      const tontine: ITontine = { id: 22709 };
      tontineMembership.tontine = tontine;

      activatedRoute.data = of({ tontineMembership });
      comp.ngOnInit();

      expect(comp.userProfilesSharedCollection()).toContainEqual(user);
      expect(comp.tontinesSharedCollection()).toContainEqual(tontine);
      expect(comp.tontineMembership).toEqual(tontineMembership);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<ITontineMembership>();
      const tontineMembership = { id: 36 };
      vitest.spyOn(tontineMembershipFormService, 'getTontineMembership').mockReturnValue(tontineMembership);
      vitest.spyOn(tontineMembershipService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ tontineMembership });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(tontineMembership);
      saveSubject.complete();

      // THEN
      expect(tontineMembershipFormService.getTontineMembership).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(tontineMembershipService.update).toHaveBeenCalledWith(expect.objectContaining(tontineMembership));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<ITontineMembership>();
      const tontineMembership = { id: 36 };
      vitest.spyOn(tontineMembershipFormService, 'getTontineMembership').mockReturnValue({ id: null });
      vitest.spyOn(tontineMembershipService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ tontineMembership: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(tontineMembership);
      saveSubject.complete();

      // THEN
      expect(tontineMembershipFormService.getTontineMembership).toHaveBeenCalled();
      expect(tontineMembershipService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<ITontineMembership>();
      const tontineMembership = { id: 36 };
      vitest.spyOn(tontineMembershipService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ tontineMembership });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(tontineMembershipService.update).toHaveBeenCalled();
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
