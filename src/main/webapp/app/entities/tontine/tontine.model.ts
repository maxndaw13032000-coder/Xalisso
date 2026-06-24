import dayjs from 'dayjs/esm';

import { Frequency } from 'app/entities/enumerations/frequency.model';
import { ITransaction } from 'app/entities/transaction/transaction.model';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';

export interface ITontine {
  id: number;
  name?: string | null;
  jackpot?: number | null;
  contributionAmount?: number | null;
  description?: string | null;
  maxMembers?: number | null;
  frequency?: keyof typeof Frequency | null;
  startDate?: dayjs.Dayjs | null;
  endDate?: dayjs.Dayjs | null;
  userProfiles?: Pick<IUserProfile, 'id'>[] | null;
  transactions?: Pick<ITransaction, 'id'>[] | null;
}

export type NewTontine = Omit<ITontine, 'id'> & { id: null };
