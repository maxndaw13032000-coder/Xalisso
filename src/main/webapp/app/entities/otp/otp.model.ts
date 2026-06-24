import dayjs from 'dayjs/esm';

import { IUserProfile } from 'app/entities/user-profile/user-profile.model';

export interface IOtp {
  id: number;
  phoneNumber?: string | null;
  indicative?: string | null;
  code?: string | null;
  expirationDate?: dayjs.Dayjs | null;
  userProfile?: Pick<IUserProfile, 'id'> | null;
}

export type NewOtp = Omit<IOtp, 'id'> & { id: null };
