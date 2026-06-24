import dayjs from 'dayjs/esm';

import { IOtp, NewOtp } from './otp.model';

export const sampleWithRequiredData: IOtp = {
  id: 12052,
  phoneNumber: 'touriste avant que jeune enfant',
  indicative: 'sous avare',
  code: 'ouin',
  expirationDate: dayjs('2026-05-21T11:51'),
};

export const sampleWithPartialData: IOtp = {
  id: 19897,
  phoneNumber: 'laver pourvu que',
  indicative: 'paf afin que',
  code: "adversaire à l'instar de envelopper",
  expirationDate: dayjs('2026-05-21T19:11'),
};

export const sampleWithFullData: IOtp = {
  id: 1835,
  phoneNumber: "d'après malgré d'abord",
  indicative: 'à condition que ah',
  code: 'touchant pendant que fonctionnaire',
  expirationDate: dayjs('2026-05-21T20:14'),
};

export const sampleWithNewData: NewOtp = {
  phoneNumber: 'pour que outre après que',
  indicative: "à l'instar de",
  code: 'réaliser',
  expirationDate: dayjs('2026-05-21T05:54'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
