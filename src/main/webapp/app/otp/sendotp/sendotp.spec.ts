import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Sendotp } from './sendotp';

describe('Sendotp', () => {
  let component: Sendotp;
  let fixture: ComponentFixture<Sendotp>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Sendotp],
    }).compileComponents();

    fixture = TestBed.createComponent(Sendotp);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
