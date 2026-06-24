export class Registration {
  constructor(
    public phoneNumber: string,
    public indicative: string,
    public gender: string,
    public firstName: string,
    public lastName: string,
    public isVerify: boolean = false,
    public isKycVerified: boolean = false,
  ) {}
}
