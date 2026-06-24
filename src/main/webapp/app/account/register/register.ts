import { HttpErrorResponse } from '@angular/common/http';
import { AfterViewInit, Component, ElementRef, inject, signal, viewChild } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { TranslateModule, TranslateService } from '@ngx-translate/core';

import { EMAIL_ALREADY_USED_TYPE, LOGIN_ALREADY_USED_TYPE } from 'app/shared/jhipster/error.constants';
import { TranslateDirective } from 'app/shared/language';

import { RegisterService } from './register.service';
import { CommonModule } from '@angular/common';
import { indicative } from 'app/core/util/indicative';

@Component({
  selector: 'jhi-register',
  imports: [TranslateDirective, TranslateModule, RouterLink, ReactiveFormsModule, CommonModule],
  templateUrl: './register.html',
  styleUrl: './register.scss',
})
export default class Register implements AfterViewInit {
  login = viewChild.required<ElementRef>('login');

  readonly doNotMatch = signal(false);
  readonly error = signal(false);
  readonly errorPhoneNumberExists = signal(false);
  readonly errorUserExists = signal(false);
  readonly success = signal(false);
  private readonly router = inject(Router);
  private readonly registerService = inject(RegisterService);

  countries = inject(indicative).countries;

  registerForm = new FormGroup({
    phoneNumber: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.pattern('^[0-9]{9}$')],
    }),

    indicative: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.pattern('^\\+[0-9]{3}$')],
    }),

    gender: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required],
    }),

    firstName: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.minLength(2), Validators.pattern("^[a-zA-ZÀ-ÿ' -]{2,}$")],
    }),

    lastName: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.minLength(2), Validators.pattern("^[a-zA-ZÀ-ÿ' -]{2,}$")],
    }),
  });

  onCountryChange(event: Event): void {
    const value = (event.target as HTMLSelectElement).value;

    const selected = this.countries.find(c => c.code === value);

    if (selected) {
      this.registerForm.get('indicative')?.setValue(selected.code);
    }
  }

  ngAfterViewInit(): void {
    this.login().nativeElement.focus();
  }

  register(): void {
    this.doNotMatch.set(false);
    this.error.set(false);
    this.errorPhoneNumberExists.set(false);
    this.errorUserExists.set(false);

    const { phoneNumber, indicative, gender, firstName, lastName } = this.registerForm.getRawValue();
    console.log(
      'registering user with phone number',
      phoneNumber,
      'and indicative',
      indicative,
      'gender',
      gender,
      'firstName',
      firstName,
      'lastName',
      lastName,
    );
    this.registerService
      .save({ phoneNumber, indicative, gender, firstName, lastName, isVerify: false, isKycVerified: false })
      .subscribe({ next: () => this.success.set(true), error: response => this.processError(response) });
  }

  registerSuccess(): void {
    if (this.success()) {
      const { phoneNumber, indicative } = this.registerForm.getRawValue();
      this.router.navigate(['/otp/verifyotp'], { state: { phoneNumber, indicative } });
    }
  }

  private processError(response: HttpErrorResponse): void {
    if (response.status === 400 && response.error.type === LOGIN_ALREADY_USED_TYPE) {
      this.errorUserExists.set(true);
    } else if (response.status === 400 && response.error.type === EMAIL_ALREADY_USED_TYPE) {
      this.errorPhoneNumberExists.set(true);
    } else {
      this.error.set(true);
    }
  }
}
