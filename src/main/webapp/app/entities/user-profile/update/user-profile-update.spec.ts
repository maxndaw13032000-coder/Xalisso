import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IKyc } from 'app/entities/kyc/kyc.model';
import { KycService } from 'app/entities/kyc/service/kyc.service';
import { INotification } from 'app/entities/notification/notification.model';
import { NotificationService } from 'app/entities/notification/service/notification.service';
import { TontineService } from 'app/entities/tontine/service/tontine.service';
import { ITontine } from 'app/entities/tontine/tontine.model';
import { UserService } from 'app/entities/user/service/user.service';
import { IUser } from 'app/entities/user/user.model';
import { UserProfileService } from '../service/user-profile.service';
import { IUserProfile } from '../user-profile.model';

import { UserProfileFormService } from './user-profile-form.service';
import { UserProfileUpdate } from './user-profile-update';

describe('UserProfile Management Update Component', () => {
  let comp: UserProfileUpdate;
  let fixture: ComponentFixture<UserProfileUpdate>;
  let activatedRoute: ActivatedRoute;
  let userProfileFormService: UserProfileFormService;
  let userProfileService: UserProfileService;
  let userService: UserService;
  let kycService: KycService;
  let tontineService: TontineService;
  let notificationService: NotificationService;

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

    fixture = TestBed.createComponent(UserProfileUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    userProfileFormService = TestBed.inject(UserProfileFormService);
    userProfileService = TestBed.inject(UserProfileService);
    userService = TestBed.inject(UserService);
    kycService = TestBed.inject(KycService);
    tontineService = TestBed.inject(TontineService);
    notificationService = TestBed.inject(NotificationService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call User query and add missing value', () => {
      const userProfile: IUserProfile = { id: 9009 };
      const user: IUser = { id: 3944 };
      userProfile.user = user;

      const userCollection: IUser[] = [{ id: 3944 }];
      vitest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [user];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      vitest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ userProfile });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.usersSharedCollection()).toEqual(expectedCollection);
    });

    it('should call kyc query and add missing value', () => {
      const userProfile: IUserProfile = { id: 9009 };
      const kyc: IKyc = { id: 19546 };
      userProfile.kyc = kyc;

      const kycCollection: IKyc[] = [{ id: 19546 }];
      vitest.spyOn(kycService, 'query').mockReturnValue(of(new HttpResponse({ body: kycCollection })));
      const expectedCollection: IKyc[] = [kyc, ...kycCollection];
      vitest.spyOn(kycService, 'addKycToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ userProfile });
      comp.ngOnInit();

      expect(kycService.query).toHaveBeenCalled();
      expect(kycService.addKycToCollectionIfMissing).toHaveBeenCalledWith(kycCollection, kyc);
      expect(comp.kycsCollection()).toEqual(expectedCollection);
    });

    it('should call Tontine query and add missing value', () => {
      const userProfile: IUserProfile = { id: 9009 };
      const tontines: ITontine[] = [{ id: 22709 }];
      userProfile.tontines = tontines;

      const tontineCollection: ITontine[] = [{ id: 22709 }];
      vitest.spyOn(tontineService, 'query').mockReturnValue(of(new HttpResponse({ body: tontineCollection })));
      const additionalTontines = [...tontines];
      const expectedCollection: ITontine[] = [...additionalTontines, ...tontineCollection];
      vitest.spyOn(tontineService, 'addTontineToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ userProfile });
      comp.ngOnInit();

      expect(tontineService.query).toHaveBeenCalled();
      expect(tontineService.addTontineToCollectionIfMissing).toHaveBeenCalledWith(
        tontineCollection,
        ...additionalTontines.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.tontinesSharedCollection()).toEqual(expectedCollection);
    });

    it('should call Notification query and add missing value', () => {
      const userProfile: IUserProfile = { id: 9009 };
      const notifications: INotification[] = [{ id: 16124 }];
      userProfile.notifications = notifications;

      const notificationCollection: INotification[] = [{ id: 16124 }];
      vitest.spyOn(notificationService, 'query').mockReturnValue(of(new HttpResponse({ body: notificationCollection })));
      const additionalNotifications = [...notifications];
      const expectedCollection: INotification[] = [...additionalNotifications, ...notificationCollection];
      vitest.spyOn(notificationService, 'addNotificationToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ userProfile });
      comp.ngOnInit();

      expect(notificationService.query).toHaveBeenCalled();
      expect(notificationService.addNotificationToCollectionIfMissing).toHaveBeenCalledWith(
        notificationCollection,
        ...additionalNotifications.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.notificationsSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const userProfile: IUserProfile = { id: 9009 };
      const user: IUser = { id: 3944 };
      userProfile.user = user;
      const kyc: IKyc = { id: 19546 };
      userProfile.kyc = kyc;
      const tontine: ITontine = { id: 22709 };
      userProfile.tontines = [tontine];
      const notification: INotification = { id: 16124 };
      userProfile.notifications = [notification];

      activatedRoute.data = of({ userProfile });
      comp.ngOnInit();

      expect(comp.usersSharedCollection()).toContainEqual(user);
      expect(comp.kycsCollection()).toContainEqual(kyc);
      expect(comp.tontinesSharedCollection()).toContainEqual(tontine);
      expect(comp.notificationsSharedCollection()).toContainEqual(notification);
      expect(comp.userProfile).toEqual(userProfile);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IUserProfile>();
      const userProfile = { id: 22058 };
      vitest.spyOn(userProfileFormService, 'getUserProfile').mockReturnValue(userProfile);
      vitest.spyOn(userProfileService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ userProfile });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(userProfile);
      saveSubject.complete();

      // THEN
      expect(userProfileFormService.getUserProfile).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(userProfileService.update).toHaveBeenCalledWith(expect.objectContaining(userProfile));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IUserProfile>();
      const userProfile = { id: 22058 };
      vitest.spyOn(userProfileFormService, 'getUserProfile').mockReturnValue({ id: null });
      vitest.spyOn(userProfileService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ userProfile: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(userProfile);
      saveSubject.complete();

      // THEN
      expect(userProfileFormService.getUserProfile).toHaveBeenCalled();
      expect(userProfileService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IUserProfile>();
      const userProfile = { id: 22058 };
      vitest.spyOn(userProfileService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ userProfile });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(userProfileService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareUser', () => {
      it('should forward to userService', () => {
        const entity = { id: 3944 };
        const entity2 = { id: 6275 };
        vitest.spyOn(userService, 'compareUser');
        comp.compareUser(entity, entity2);
        expect(userService.compareUser).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareKyc', () => {
      it('should forward to kycService', () => {
        const entity = { id: 19546 };
        const entity2 = { id: 1441 };
        vitest.spyOn(kycService, 'compareKyc');
        comp.compareKyc(entity, entity2);
        expect(kycService.compareKyc).toHaveBeenCalledWith(entity, entity2);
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

    describe('compareNotification', () => {
      it('should forward to notificationService', () => {
        const entity = { id: 16124 };
        const entity2 = { id: 16244 };
        vitest.spyOn(notificationService, 'compareNotification');
        comp.compareNotification(entity, entity2);
        expect(notificationService.compareNotification).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
