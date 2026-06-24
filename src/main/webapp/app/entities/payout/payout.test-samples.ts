import dayjs from 'dayjs/esm';

import { IPayout, NewPayout } from './payout.model';

export const sampleWithRequiredData: IPayout = {
  id: 32050,
  reference: 'concurrence perplexe touchant',
  amount: 22870.41,
  operator: 'ORANGE_MONEY',
  status: 'ERROR',
  createdAt: dayjs('2026-05-21T19:24'),
};

export const sampleWithPartialData: IPayout = {
  id: 12528,
  reference: 'sincère',
  amount: 32570.75,
  operator: 'ORANGE_MONEY',
  status: 'DONE',
  createdAt: dayjs('2026-05-21T09:40'),
};

export const sampleWithFullData: IPayout = {
  id: 19042,
  reference: 'incalculable',
  amount: 32656.27,
  operator: 'ORANGE_MONEY',
  status: 'ERROR',
  createdAt: dayjs('2026-05-21T06:25'),
};

export const sampleWithNewData: NewPayout = {
  reference: 'hors tant',
  amount: 7935.13,
  operator: 'ORANGE_MONEY',
  status: 'ERROR',
  createdAt: dayjs('2026-05-21T10:18'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
