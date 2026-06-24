import dayjs from 'dayjs/esm';

import { Type } from 'app/entities/enumerations/type.model';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';

export interface INotification {
  id: number;
  title?: string | null;
  content?: string | null;
  type?: keyof typeof Type | null;
  isRead?: boolean | null;
  createdAt?: dayjs.Dayjs | null;
  users?: Pick<IUserProfile, 'id'>[] | null;
}

export type NewNotification = Omit<INotification, 'id'> & { id: null };
