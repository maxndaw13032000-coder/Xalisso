import { Component, inject } from '@angular/core';
import { Router, RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';

import { AccountService } from 'app/core/auth/account.service';
import { TranslateDirective } from 'app/shared/language';

interface Feature {
  icon: string;
  titleKey: string;
  textKey: string;
}

interface Step {
  index: number;
  titleKey: string;
  textKey: string;
}

@Component({
  selector: 'jhi-home',
  templateUrl: './home.html',
  styleUrl: './home.scss',
  imports: [TranslateDirective, TranslateModule, RouterLink, FontAwesomeModule],
})
export default class Home {
  public readonly account = inject(AccountService).account;

  readonly features: Feature[] = [
    { icon: 'users', titleKey: 'home.features.group.title', textKey: 'home.features.group.text' },
    { icon: 'shield-halved', titleKey: 'home.features.secure.title', textKey: 'home.features.secure.text' },
    { icon: 'mobile-screen-button', titleKey: 'home.features.mobile.title', textKey: 'home.features.mobile.text' },
    { icon: 'chart-line', titleKey: 'home.features.track.title', textKey: 'home.features.track.text' },
  ];

  readonly steps: Step[] = [
    { index: 1, titleKey: 'home.steps.one.title', textKey: 'home.steps.one.text' },
    { index: 2, titleKey: 'home.steps.two.title', textKey: 'home.steps.two.text' },
    { index: 3, titleKey: 'home.steps.three.title', textKey: 'home.steps.three.text' },
  ];

  readonly stats = [
    { value: '12K+', labelKey: 'home.stats.members' },
    { value: '850+', labelKey: 'home.stats.tontines' },
    { value: '98%', labelKey: 'home.stats.reliability' },
  ];

  private readonly router = inject(Router);

  login(): void {
    this.router.navigate(['/otp/sendotp']);
  }
}
