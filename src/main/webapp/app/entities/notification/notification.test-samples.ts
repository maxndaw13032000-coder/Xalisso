import dayjs from 'dayjs/esm';

import { INotification, NewNotification } from './notification.model';

export const sampleWithRequiredData: INotification = {
  id: 10110,
  title: 'ramper triathlète',
  content: 'conseil d’administration',
  type: 'SMS',
  isRead: true,
  createdAt: dayjs('2026-05-21T09:23'),
};

export const sampleWithPartialData: INotification = {
  id: 27987,
  title: 'à côté de adapter de sorte que',
  content: 'psitt',
  type: 'IN_APP',
  isRead: true,
  createdAt: dayjs('2026-05-21T14:26'),
};

export const sampleWithFullData: INotification = {
  id: 5787,
  title: 'sédentaire émérite',
  content: 'avare',
  type: 'PUSH',
  isRead: true,
  createdAt: dayjs('2026-05-21T15:26'),
};

export const sampleWithNewData: NewNotification = {
  title: 'de peur que en vérité coin-coin',
  content: 'juriste couper cadre',
  type: 'IN_APP',
  isRead: true,
  createdAt: dayjs('2026-05-21T15:37'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
