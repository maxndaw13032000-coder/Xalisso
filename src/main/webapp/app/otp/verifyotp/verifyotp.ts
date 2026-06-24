import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, ElementRef, OnDestroy, OnInit, QueryList, ViewChildren, computed, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';

import { AuthServerProvider } from 'app/core/auth/auth-jwt.service';
import { OTP_INVALID_OR_EXPIRED_TYPE } from 'app/shared/jhipster/error.constants';
import { TranslateDirective } from 'app/shared/language';

import { SendOtpService } from '../sendotp/sendotp.service';

const OTP_LENGTH = 4;
const RESEND_COOLDOWN = 30;

@Component({
  selector: 'jhi-verifyotp',
  imports: [TranslateDirective, TranslateModule, ReactiveFormsModule, CommonModule, FontAwesomeModule],
  templateUrl: './verifyotp.html',
  styleUrl: './verifyotp.scss',
})
export class VerifyOtp implements OnInit, OnDestroy {
  readonly otpInvalidOrExpired = signal(false);
  readonly error = signal(false);
  readonly success = signal(false);
  readonly errorPhoneNumberNotFound = signal(false);
  readonly successResend = signal(false);
  readonly loading = signal(false);
  readonly resending = signal(false);
  readonly cooldown = signal(0);

  readonly digits = Array.from({ length: OTP_LENGTH });

  @ViewChildren('otpInput') private inputs!: QueryList<ElementRef<HTMLInputElement>>;

  private readonly router = inject(Router);
  private readonly authServeProvider = inject(AuthServerProvider);
  private readonly sendOtpService = inject(SendOtpService);

  readonly phoneNumber = this.router.getCurrentNavigation()?.extras.state?.['phoneNumber'] ?? '';
  readonly indicative = this.router.getCurrentNavigation()?.extras.state?.['indicative'] ?? '';

  readonly maskedPhone = computed(() => {
    const num: string = this.phoneNumber;
    if (!num) {
      return '';
    }
    const visible = num.slice(-2);
    return `${this.indicative} •• •• ${visible}`;
  });

  verifyotpForm = new FormGroup({
    otp: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.pattern(`^[0-9]{${OTP_LENGTH}}$`)],
    }),
  });

  private timer?: ReturnType<typeof setInterval>;

  ngOnInit(): void {
    // Come back to send-otp if phone number or indicative are not provided.
    if (this.phoneNumber === '' || this.indicative === '') {
      this.router.navigate(['/otp/sendotp']);
      return;
    }
    this.startCooldown();
  }

  ngOnDestroy(): void {
    this.clearTimer();
  }

  /** Returns the current concatenated OTP value from the inputs. */
  private get otpControl(): FormControl<string> {
    return this.verifyotpForm.controls.otp;
  }

  onInput(index: number, event: Event): void {
    const input = event.target as HTMLInputElement;
    const value = input.value.replace(/\D/g, '');
    input.value = value.slice(-1);
    this.syncValue();
    if (value && index < OTP_LENGTH - 1) {
      this.focusInput(index + 1);
    }
    this.clearErrors();
  }

  onKeyDown(index: number, event: KeyboardEvent): void {
    const input = event.target as HTMLInputElement;
    if (event.key === 'Backspace' && !input.value && index > 0) {
      this.focusInput(index - 1);
    } else if (event.key === 'ArrowLeft' && index > 0) {
      this.focusInput(index - 1);
    } else if (event.key === 'ArrowRight' && index < OTP_LENGTH - 1) {
      this.focusInput(index + 1);
    }
  }

  onPaste(event: ClipboardEvent): void {
    event.preventDefault();
    const text = (event.clipboardData?.getData('text') ?? '').replace(/\D/g, '').slice(0, OTP_LENGTH);
    if (!text) {
      return;
    }
    const arr = this.inputs.toArray();
    text.split('').forEach((char, i) => {
      if (arr[i]) {
        arr[i].nativeElement.value = char;
      }
    });
    this.syncValue();
    this.focusInput(Math.min(text.length, OTP_LENGTH - 1));
    this.clearErrors();
  }

  private syncValue(): void {
    const value = this.inputs
      .toArray()
      .map(ref => ref.nativeElement.value)
      .join('');
    this.otpControl.setValue(value);
    this.otpControl.markAsTouched();
  }

  private focusInput(index: number): void {
    this.inputs.toArray()[index]?.nativeElement.focus();
  }

  clearErrors(): void {
    this.otpInvalidOrExpired.set(false);
    this.error.set(false);
    this.successResend.set(false);
  }

  verifyOtp(): void {
    this.clearErrors();
    if (this.verifyotpForm.invalid) {
      this.otpControl.markAsTouched();
      return;
    }
    this.loading.set(true);
    const { otp } = this.verifyotpForm.getRawValue();
    this.authServeProvider.otpVerify({ phoneNumber: this.phoneNumber, indicative: this.indicative, otp }).subscribe({
      next: () => {
        this.loading.set(false);
        this.success.set(true);
        this.router.navigate(['']);
      },
      error: response => {
        this.loading.set(false);
        this.processError(response);
      },
    });
  }

  resendOtp(): void {
    if (this.cooldown() > 0 || this.resending()) {
      return;
    }
    this.clearErrors();
    this.resending.set(true);
    this.sendOtpService.sendOtp({ phoneNumber: this.phoneNumber, indicative: this.indicative }).subscribe({
      next: () => {
        this.resending.set(false);
        this.successResend.set(true);
        this.startCooldown();
      },
      error: response => {
        this.resending.set(false);
        this.processError(response);
      },
    });
  }

  private startCooldown(): void {
    this.clearTimer();
    this.cooldown.set(RESEND_COOLDOWN);
    this.timer = setInterval(() => {
      const next = this.cooldown() - 1;
      this.cooldown.set(next);
      if (next <= 0) {
        this.clearTimer();
      }
    }, 1000);
  }

  private clearTimer(): void {
    if (this.timer) {
      clearInterval(this.timer);
      this.timer = undefined;
    }
  }

  private processError(response: HttpErrorResponse): void {
    if (response.status === 400 && response.error?.type === OTP_INVALID_OR_EXPIRED_TYPE) {
      this.otpInvalidOrExpired.set(true);
    } else {
      this.error.set(true);
    }
  }
}
