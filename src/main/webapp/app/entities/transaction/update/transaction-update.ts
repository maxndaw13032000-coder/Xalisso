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

import { TransactionService } from '../service/transaction.service';
import { ITransaction } from '../transaction.model';

import { TransactionFormGroup, TransactionFormService } from './transaction-form.service';

@Component({
  selector: 'jhi-transaction-update',
  templateUrl: './transaction-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class TransactionUpdate implements OnInit {
  readonly isSaving = signal(false);
  transaction: ITransaction | null = null;
  operatorValues = Object.keys(Operator);
  statusValues = Object.keys(Status);

  userProfilesSharedCollection = signal<IUserProfile[]>([]);
  tontinesSharedCollection = signal<ITontine[]>([]);

  protected transactionService = inject(TransactionService);
  protected transactionFormService = inject(TransactionFormService);
  protected userProfileService = inject(UserProfileService);
  protected tontineService = inject(TontineService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: TransactionFormGroup = this.transactionFormService.createTransactionFormGroup();

  compareUserProfile = (o1: IUserProfile | null, o2: IUserProfile | null): boolean => this.userProfileService.compareUserProfile(o1, o2);

  compareTontine = (o1: ITontine | null, o2: ITontine | null): boolean => this.tontineService.compareTontine(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ transaction }) => {
      this.transaction = transaction;
      if (transaction) {
        this.updateForm(transaction);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const transaction = this.transactionFormService.getTransaction(this.editForm);
    if (transaction.id === null) {
      this.subscribeToSaveResponse(this.transactionService.create(transaction));
    } else {
      this.subscribeToSaveResponse(this.transactionService.update(transaction));
    }
  }

  protected subscribeToSaveResponse(result: Observable<ITransaction | null>): void {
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

  protected updateForm(transaction: ITransaction): void {
    this.transaction = transaction;
    this.transactionFormService.resetForm(this.editForm, transaction);

    this.userProfilesSharedCollection.update(userProfiles =>
      this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(userProfiles, transaction.sender, transaction.receiver),
    );
    this.tontinesSharedCollection.update(tontines =>
      this.tontineService.addTontineToCollectionIfMissing<ITontine>(tontines, ...(transaction.tontines ?? [])),
    );
  }

  protected loadRelationshipsOptions(): void {
    this.userProfileService
      .query()
      .pipe(map((res: HttpResponse<IUserProfile[]>) => res.body ?? []))
      .pipe(
        map((userProfiles: IUserProfile[]) =>
          this.userProfileService.addUserProfileToCollectionIfMissing<IUserProfile>(
            userProfiles,
            this.transaction?.sender,
            this.transaction?.receiver,
          ),
        ),
      )
      .subscribe((userProfiles: IUserProfile[]) => this.userProfilesSharedCollection.set(userProfiles));

    this.tontineService
      .query()
      .pipe(map((res: HttpResponse<ITontine[]>) => res.body ?? []))
      .pipe(
        map((tontines: ITontine[]) =>
          this.tontineService.addTontineToCollectionIfMissing<ITontine>(tontines, ...(this.transaction?.tontines ?? [])),
        ),
      )
      .subscribe((tontines: ITontine[]) => this.tontinesSharedCollection.set(tontines));
  }
}
