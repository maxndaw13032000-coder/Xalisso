import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { IKyc } from 'app/entities/kyc/kyc.model';
import { KycService } from 'app/entities/kyc/service/kyc.service';
import { TontineService } from 'app/entities/tontine/service/tontine.service';
import { ITontine } from 'app/entities/tontine/tontine.model';
import { UserService } from 'app/entities/user/service/user.service';
import { IUser } from 'app/entities/user/user.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';

import { UserProfileService } from '../service/user-profile.service';
import { IUserProfile } from '../user-profile.model';

import { UserProfileFormGroup, UserProfileFormService } from './user-profile-form.service';
import { INotification } from 'app/entities/notification/notification.model';
import { NotificationService } from 'app/entities/notification/service/notification.service';

@Component({
  selector: 'jhi-user-profile-update',
  templateUrl: './user-profile-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class UserProfileUpdate implements OnInit {
  readonly isSaving = signal(false);
  userProfile: IUserProfile | null = null;

  usersSharedCollection = signal<IUser[]>([]);
  kycsCollection = signal<IKyc[]>([]);
  tontinesSharedCollection = signal<ITontine[]>([]);
  notificationsSharedCollection = signal<INotification[]>([]);

  protected userProfileService = inject(UserProfileService);
  protected userProfileFormService = inject(UserProfileFormService);
  protected userService = inject(UserService);
  protected kycService = inject(KycService);
  protected tontineService = inject(TontineService);
  protected notificationService = inject(NotificationService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: UserProfileFormGroup = this.userProfileFormService.createUserProfileFormGroup();

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  compareKyc = (o1: IKyc | null, o2: IKyc | null): boolean => this.kycService.compareKyc(o1, o2);

  compareTontine = (o1: ITontine | null, o2: ITontine | null): boolean => this.tontineService.compareTontine(o1, o2);

  compareNotification = (o1: INotification | null, o2: INotification | null): boolean =>
    this.notificationService.compareNotification(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ userProfile }) => {
      this.userProfile = userProfile;
      if (userProfile) {
        this.updateForm(userProfile);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const userProfile = this.userProfileFormService.getUserProfile(this.editForm);
    if (userProfile.id === null) {
      this.subscribeToSaveResponse(this.userProfileService.create(userProfile));
    } else {
      this.subscribeToSaveResponse(this.userProfileService.update(userProfile));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IUserProfile | null>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving.set(false);
  }

  protected updateForm(userProfile: IUserProfile): void {
    this.userProfile = userProfile;
    this.userProfileFormService.resetForm(this.editForm, userProfile);

    this.usersSharedCollection.update(users => this.userService.addUserToCollectionIfMissing<IUser>(users, userProfile.user));
    this.kycsCollection.set(this.kycService.addKycToCollectionIfMissing<IKyc>(this.kycsCollection(), userProfile.kyc));
    this.tontinesSharedCollection.update(tontines =>
      this.tontineService.addTontineToCollectionIfMissing<ITontine>(tontines, ...(userProfile.tontines ?? [])),
    );
    this.notificationsSharedCollection.update(notifications =>
      this.notificationService.addNotificationToCollectionIfMissing<INotification>(notifications, ...(userProfile.notifications ?? [])),
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(map((users: IUser[]) => this.userService.addUserToCollectionIfMissing<IUser>(users, this.userProfile?.user)))
      .subscribe((users: IUser[]) => this.usersSharedCollection.set(users));

    this.kycService
      .query({ filter: 'userprofile-is-null' })
      .pipe(map((res: HttpResponse<IKyc[]>) => res.body ?? []))
      .pipe(map((kycs: IKyc[]) => this.kycService.addKycToCollectionIfMissing<IKyc>(kycs, this.userProfile?.kyc)))
      .subscribe((kycs: IKyc[]) => this.kycsCollection.set(kycs));

    this.tontineService
      .query()
      .pipe(map((res: HttpResponse<ITontine[]>) => res.body ?? []))
      .pipe(
        map((tontines: ITontine[]) =>
          this.tontineService.addTontineToCollectionIfMissing<ITontine>(tontines, ...(this.userProfile?.tontines ?? [])),
        ),
      )
      .subscribe((tontines: ITontine[]) => this.tontinesSharedCollection.set(tontines));

    this.notificationService
      .query()
      .pipe(map((res: HttpResponse<INotification[]>) => res.body ?? []))
      .pipe(
        map((notifications: INotification[]) =>
          this.notificationService.addNotificationToCollectionIfMissing<INotification>(
            notifications,
            ...(this.userProfile?.notifications ?? []),
          ),
        ),
      )
      .subscribe((notifications: INotification[]) => this.notificationsSharedCollection.set(notifications));
  }
}
