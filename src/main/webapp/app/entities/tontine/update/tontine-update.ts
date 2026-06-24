import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbInputDatepicker } from '@ng-bootstrap/ng-bootstrap/datepicker';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';

import { Frequency } from 'app/entities/enumerations/frequency.model';
import { TranslateDirective } from 'app/shared/language';
import { AlertError } from 'app/shared/alert/alert-error';

import { TontineService } from '../service/tontine.service';
import { ITontine } from '../tontine.model';

import { TontineFormGroup, TontineFormService } from './tontine-form.service';

@Component({
  selector: 'jhi-tontine-update',
  templateUrl: './tontine-update.html',
  styleUrl: './tontine-update.scss',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule, NgbInputDatepicker],
})
export class TontineUpdate implements OnInit {
  readonly isSaving = signal(false);
  tontine: ITontine | null = null;
  frequencyValues = Object.keys(Frequency);

  protected tontineService = inject(TontineService);
  protected tontineFormService = inject(TontineFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: TontineFormGroup = this.tontineFormService.createTontineFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ tontine }) => {
      this.tontine = tontine;
      if (tontine) {
        this.updateForm(tontine);
      }
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    if (this.editForm.invalid) {
      this.editForm.markAllAsTouched();
      return;
    }
    this.isSaving.set(true);
    const tontine = this.tontineFormService.getTontine(this.editForm);
    if (tontine.id === null) {
      this.subscribeToSaveResponse(this.tontineService.create(tontine));
    } else {
      this.subscribeToSaveResponse(this.tontineService.update(tontine));
    }
  }

  protected subscribeToSaveResponse(result: Observable<ITontine | null>): void {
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

  protected updateForm(tontine: ITontine): void {
    this.tontine = tontine;
    this.tontineFormService.resetForm(this.editForm, tontine);
  }
}
