import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { TontineService } from 'app/entities/tontine/service/tontine.service';
import { ITontine } from 'app/entities/tontine/tontine.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { TontineMembershipService } from '../service/tontine-membership.service';
import { ITontineMembership } from '../tontine-membership.model';

import { TontineMembershipFormGroup, TontineMembershipFormService } from './tontine-membership-form.service';

@Component({
  selector: 'jhi-tontine-membership-update',
  templateUrl: './tontine-membership-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class TontineMembershipUpdate implements OnInit {
  readonly isSaving = signal(false);
  tontineMembership: ITontineMembership | null = null;

  userProfilesSharedCollection = signal<IUserProfile[]>([]);
  tontinesSharedCollection = signal<ITontine[]>([]);

  protected tontineMembershipService = inject(TontineMembershipService);
  protected tontineMembershipFormService = inject(TontineMembershipFormService);
  protected userProfileService = inject(UserProfileService);
  protected tontineService = inject(TontineService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: TontineMembershipFormGroup = this.tontineMembershipFormService.createTontineMembershipFormGroup();

  compareUserProfile = (o1: IUserProfile | null, o2: IUserProfile | null): boolean => this.userProfileService.compareUserProfile(o1, o2);

  compareTontine = (o1: ITontine | null, o2: ITontine | null): boolean => this.tontineService.compareTontine(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ tontineMembership }) => {
      this.tontineMembership = tontineMembership;
      if (tontineMembership) {
        this.updateForm(tontineMembership);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const tontineMembership = this.tontineMembershipFormService.getTontineMembership(this.editForm);
    if (tontineMembership.id === null) {
      this.subscribeToSaveResponse(this.tontineMembershipService.create(tontineMembership));
    } else {
      this.subscribeToSaveResponse(this.tontineMembershipService.update(tontineMembership));
    }
  }

  protected subscribeToSaveResponse(result: Observable<ITontineMembership | null>): void {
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

  protected updateForm(tontineMembership: ITontineMembership): void {
    this.tontineMembership = tontineMembership;
    this.tontineMembershipFormService.resetForm(this.editForm, tontineMembership);

    this.userProfilesSharedCollection.update(userProfiles =>
      this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(userProfiles, tontineMembership.user),
    );
    this.tontinesSharedCollection.update(tontines =>
      this.tontineService.addTontineToCollectionIfMissing<ITontine>(tontines, tontineMembership.tontine),
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userProfileService
      .query()
      .pipe(map((res: HttpResponse<IUserProfile[]>) => res.body ?? []))
      .pipe(
        map((userProfiles: IUserProfile[]) =>
          this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(userProfiles, this.tontineMembership?.user),
        ),
      )
      .subscribe((userProfiles: IUserProfile[]) => this.userProfilesSharedCollection.set(userProfiles));

    this.tontineService
      .query()
      .pipe(map((res: HttpResponse<ITontine[]>) => res.body ?? []))
      .pipe(
        map((tontines: ITontine[]) =>
          this.tontineService.addTontineToCollectionIfMissing<ITontine>(tontines, this.tontineMembership?.tontine),
        ),
      )
      .subscribe((tontines: ITontine[]) => this.tontinesSharedCollection.set(tontines));
  }
}
