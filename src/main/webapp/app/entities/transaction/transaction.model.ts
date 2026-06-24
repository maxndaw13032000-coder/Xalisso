import dayjs from 'dayjs/esm';

import { Operator } from 'app/entities/enumerations/operator.model';
import { Status } from 'app/entities/enumerations/status.model';
import { ITontine } from 'app/entities/tontine/tontine.model';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';

export interface ITransaction {
  id: number;
  reference?: string | null;
  contributionAmount?: number | null;
  operator?: keyof typeof Operator | null;
  status?: keyof typeof Status | null;
  createdAt?: dayjs.Dayjs | null;
  providerPaymentId?: string | null;
  webhookEventId?: string | null;
  paidAt?: dayjs.Dayjs | null;
  receiptNumber?: string | null;
  receiptContent?: string | null;
  sender?: Pick<IUserProfile, 'id'> | null;
  receiver?: Pick<IUserProfile, 'id'> | null;
  tontines?: Pick<ITontine, 'id'>[] | null;
}

export type NewTransaction = Omit<ITransaction, 'id'> & { id: null };
