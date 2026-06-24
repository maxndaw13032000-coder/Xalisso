import dayjs from 'dayjs/esm';

import { ITontineMembership, NewTontineMembership } from './tontine-membership.model';

export const sampleWithRequiredData: ITontineMembership = {
  id: 3681,
};

export const sampleWithPartialData: ITontineMembership = {
  id: 8563,
  drawOrder: 14841,
  joinedAt: dayjs('2026-05-21T07:08'),
};

export const sampleWithFullData: ITontineMembership = {
  id: 19748,
  drawOrder: 29454,
  joinedAt: dayjs('2026-05-21T16:06'),
};

export const sampleWithNewData: NewTontineMembership = {
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
