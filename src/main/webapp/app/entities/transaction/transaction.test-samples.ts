import dayjs from 'dayjs/esm';

import { ITransaction, NewTransaction } from './transaction.model';

export const sampleWithRequiredData: ITransaction = {
  id: 3793,
  reference: 'à peine de manière à ce que euh',
  contributionAmount: 24721.61,
  operator: 'ORANGE_MONEY',
  status: 'ERROR',
  createdAt: dayjs('2026-05-21T20:15'),
};

export const sampleWithPartialData: ITransaction = {
  id: 21074,
  reference: 'juger',
  contributionAmount: 15952.26,
  operator: 'ORANGE_MONEY',
  status: 'PENDING',
  createdAt: dayjs('2026-05-21T16:23'),
};

export const sampleWithFullData: ITransaction = {
  id: 20285,
  reference: 'brusque',
  contributionAmount: 24229.04,
  operator: 'WAVE',
  status: 'DONE',
  createdAt: dayjs('2026-05-21T07:21'),
};

export const sampleWithNewData: NewTransaction = {
  reference: 'adversaire lunatique amorphe',
  contributionAmount: 5642.6,
  operator: 'ORANGE_MONEY',
  status: 'PENDING',
  createdAt: dayjs('2026-05-21T09:52'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
