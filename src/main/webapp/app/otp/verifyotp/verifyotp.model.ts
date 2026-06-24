export class Verifyotp {
  constructor(
    public phoneNumber: string,
    public indicative: string,
    public otp: string,
  ) {}
}
