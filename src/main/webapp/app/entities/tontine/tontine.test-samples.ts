import dayjs from 'dayjs/esm';

import { ITontine, NewTontine } from './tontine.model';

export const sampleWithRequiredData: ITontine = {
  id: 1741,
  name: 'soudain',
  jackpot: 14076.67,
  contributionAmount: 6011.66,
  maxMembers: 5535,
  frequency: 'DAILY',
  startDate: dayjs('2026-05-21'),
  endDate: dayjs('2026-05-21'),
};

export const sampleWithPartialData: ITontine = {
  id: 23178,
  name: 'même si',
  jackpot: 32476.56,
  contributionAmount: 4076.48,
  description: 'membre du personnel sitôt que',
  maxMembers: 9818,
  frequency: 'DAILY',
  startDate: dayjs('2026-05-21'),
  endDate: dayjs('2026-05-21'),
};

export const sampleWithFullData: ITontine = {
  id: 24130,
  name: 'athlète',
  jackpot: 29971.46,
  contributionAmount: 21320.3,
  description: 'commis de cuisine',
  maxMembers: 24337,
  frequency: 'MONTHLY',
  startDate: dayjs('2026-05-21'),
  endDate: dayjs('2026-05-21'),
};

export const sampleWithNewData: NewTontine = {
  name: 'ça foule',
  jackpot: 18381.53,
  contributionAmount: 26831.7,
  maxMembers: 8518,
  frequency: 'WEEKLY',
  startDate: dayjs('2026-05-20'),
  endDate: dayjs('2026-05-21'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
