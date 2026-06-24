import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { IOtp } from '../otp.model';
import { OtpService } from '../service/otp.service';

import { OtpFormService } from './otp-form.service';
import { OtpUpdate } from './otp-update';

describe('Otp Management Update Component', () => {
  let comp: OtpUpdate;
  let fixture: ComponentFixture<OtpUpdate>;
  let activatedRoute: ActivatedRoute;
  let otpFormService: OtpFormService;
  let otpService: OtpService;
  let userProfileService: UserProfileService;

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

    fixture = TestBed.createComponent(OtpUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    otpFormService = TestBed.inject(OtpFormService);
    otpService = TestBed.inject(OtpService);
    userProfileService = TestBed.inject(UserProfileService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call UserProfile query and add missing value', () => {
      const otp: IOtp = { id: 21363 };
      const userProfile: IUserProfile = { id: 22058 };
      otp.userProfile = userProfile;

      const userProfileCollection: IUserProfile[] = [{ id: 22058 }];
      vitest.spyOn(userProfileService, 'query').mockReturnValue(of(new HttpResponse({ body: userProfileCollection })));
      const additionalUserProfiles = [userProfile];
      const expectedCollection: IUserProfile[] = [...additionalUserProfiles, ...userProfileCollection];
      vitest.spyOn(userProfileService, 'addUserProfileToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ otp });
      comp.ngOnInit();

      expect(userProfileService.query).toHaveBeenCalled();
      expect(userProfileService.addUserProfileToCollectionIfMissing).toHaveBeenCalledWith(
        userProfileCollection,
        ...additionalUserProfiles.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.userProfilesSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const otp: IOtp = { id: 21363 };
      const userProfile: IUserProfile = { id: 22058 };
      otp.userProfile = userProfile;

      activatedRoute.data = of({ otp });
      comp.ngOnInit();

      expect(comp.userProfilesSharedCollection()).toContainEqual(userProfile);
      expect(comp.otp).toEqual(otp);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IOtp>();
      const otp = { id: 24935 };
      vitest.spyOn(otpFormService, 'getOtp').mockReturnValue(otp);
      vitest.spyOn(otpService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ otp });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(otp);
      saveSubject.complete();

      // THEN
      expect(otpFormService.getOtp).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(otpService.update).toHaveBeenCalledWith(expect.objectContaining(otp));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IOtp>();
      const otp = { id: 24935 };
      vitest.spyOn(otpFormService, 'getOtp').mockReturnValue({ id: null });
      vitest.spyOn(otpService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ otp: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(otp);
      saveSubject.complete();

      // THEN
      expect(otpFormService.getOtp).toHaveBeenCalled();
      expect(otpService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IOtp>();
      const otp = { id: 24935 };
      vitest.spyOn(otpService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ otp });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(otpService.update).toHaveBeenCalled();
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
  });
});
