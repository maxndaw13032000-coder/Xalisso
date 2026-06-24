import dayjs from 'dayjs/esm';

import { Operator } from 'app/entities/enumerations/operator.model';
import { Status } from 'app/entities/enumerations/status.model';
import { ITontine } from 'app/entities/tontine/tontine.model';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';

export interface IPayout {
  id: number;
  reference?: string | null;
  amount?: number | null;
  operator?: keyof typeof Operator | null;
  status?: keyof typeof Status | null;
  createdAt?: dayjs.Dayjs | null;
  beneficiary?: Pick<IUserProfile, 'id'> | null;
  tontine?: Pick<ITontine, 'id'> | null;
}

export type NewPayout = Omit<IPayout, 'id'> & { id: null };
