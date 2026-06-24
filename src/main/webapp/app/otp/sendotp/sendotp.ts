import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';

import { indicative } from 'app/core/util/indicative';
import { PHONE_NUMBER_NOT_FOUND_TYPE } from 'app/shared/jhipster/error.constants';
import { TranslateDirective } from 'app/shared/language';

import { SendOtpService } from './sendotp.service';

@Component({
  selector: 'jhi-sendotp',
  imports: [TranslateDirective, TranslateModule, ReactiveFormsModule, CommonModule, FontAwesomeModule, RouterLink],
  templateUrl: './sendotp.html',
  styleUrl: './sendotp.scss',
})
export class Sendotp {
  readonly errorPhoneNumberNotFound = signal(false);
  readonly error = signal(false);
  readonly success = signal(false);
  readonly loading = signal(false);

  readonly countries = [...inject(indicative).countries].sort((a, b) => a.name.localeCompare(b.name));

  sendotpForm = new FormGroup({
    phoneNumber: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.pattern('^[0-9]{9}$')],
    }),

    indicative: new FormControl('+221', {
      nonNullable: true,
      validators: [Validators.required, Validators.pattern('^\\+[0-9]{3}$')],
    }),
  });

  readonly phoneCtrl = this.sendotpForm.controls.phoneNumber;
  readonly indicativeCtrl = this.sendotpForm.controls.indicative;

  private readonly sendOtpService = inject(SendOtpService);
  private readonly router = inject(Router);

  onCountryChange(event: Event): void {
    const value = (event.target as HTMLSelectElement).value;
    const selected = this.countries.find(c => c.code === value);
    if (selected) {
      this.indicativeCtrl.setValue(selected.code);
    }
  }

  clearErrors(): void {
    this.error.set(false);
    this.errorPhoneNumberNotFound.set(false);
  }

  sendOtp(): void {
    this.clearErrors();
    if (this.sendotpForm.invalid) {
      this.sendotpForm.markAllAsTouched();
      return;
    }
    this.loading.set(true);
    const { phoneNumber, indicative } = this.sendotpForm.getRawValue();
    this.sendOtpService.sendOtp({ phoneNumber, indicative }).subscribe({
      next: () => {
        this.loading.set(false);
        this.success.set(true);
        this.router.navigate(['/otp/verifyotp'], { state: { phoneNumber, indicative } });
      },
      error: response => {
        this.loading.set(false);
        if (response.status === 400 && response.error?.type === PHONE_NUMBER_NOT_FOUND_TYPE) {
          this.errorPhoneNumberNotFound.set(true);
        } else {
          this.error.set(true);
        }
      },
    });
  }
}
