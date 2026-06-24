import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { Operator } from 'app/entities/enumerations/operator.model';
import { Status } from 'app/entities/enumerations/status.model';
import { TontineService } from 'app/entities/tontine/service/tontine.service';
import { ITontine } from 'app/entities/tontine/tontine.model';
import { UserProfileService } from 'app/entities/user-profile/service/user-profile.service';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';

import { IPayout } from '../payout.model';
import { PayoutService } from '../service/payout.service';

import { PayoutFormGroup, PayoutFormService } from './payout-form.service';

@Component({
  selector: 'jhi-payout-update',
  templateUrl: './payout-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class PayoutUpdate implements OnInit {
  readonly isSaving = signal(false);
  payout: IPayout | null = null;
  operatorValues = Object.keys(Operator);
  statusValues = Object.keys(Status);

  userProfilesSharedCollection = signal<IUserProfile[]>([]);
  tontinesSharedCollection = signal<ITontine[]>([]);

  protected payoutService = inject(PayoutService);
  protected payoutFormService = inject(PayoutFormService);
  protected userProfileService = inject(UserProfileService);
  protected tontineService = inject(TontineService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: PayoutFormGroup = this.payoutFormService.createPayoutFormGroup();

  compareUserProfile = (o1: IUserProfile | null, o2: IUserProfile | null): boolean => this.userProfileService.compareUserProfile(o1, o2);

  compareTontine = (o1: ITontine | null, o2: ITontine | null): boolean => this.tontineService.compareTontine(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ payout }) => {
      this.payout = payout;
      if (payout) {
        this.updateForm(payout);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const payout = this.payoutFormService.getPayout(this.editForm);
    if (payout.id === null) {
      this.subscribeToSaveResponse(this.payoutService.create(payout));
    } else {
      this.subscribeToSaveResponse(this.payoutService.update(payout));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IPayout | null>): void {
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

  protected updateForm(payout: IPayout): void {
    this.payout = payout;
    this.payoutFormService.resetForm(this.editForm, payout);

    this.userProfilesSharedCollection.update(userProfiles =>
      this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(userProfiles, payout.beneficiary),
    );
    this.tontinesSharedCollection.update(tontines =>
      this.tontineService.addTontineToCollectionIfMissing<ITontine>(tontines, payout.tontine),
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userProfileService
      .query()
      .pipe(map((res: HttpResponse<IUserProfile[]>) => res.body ?? []))
      .pipe(
        map((userProfiles: IUserProfile[]) =>
          this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(userProfiles, this.payout?.beneficiary),
        ),
      )
      .subscribe((userProfiles: IUserProfile[]) => this.userProfilesSharedCollection.set(userProfiles));

    this.tontineService
      .query()
      .pipe(map((res: HttpResponse<ITontine[]>) => res.body ?? []))
      .pipe(map((tontines: ITontine[]) => this.tontineService.addTontineToCollectionIfMissing<ITontine>(tontines, this.payout?.tontine)))
      .subscribe((tontines: ITontine[]) => this.tontinesSharedCollection.set(tontines));
  }
}
