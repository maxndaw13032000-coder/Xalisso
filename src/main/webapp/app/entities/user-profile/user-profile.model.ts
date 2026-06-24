import { IKyc } from 'app/entities/kyc/kyc.model';
import { INotification } from 'app/entities/notification/notification.model';
import { ITontine } from 'app/entities/tontine/tontine.model';
import { IUser } from 'app/entities/user/user.model';

export interface IUserProfile {
  id: number;
  phoneNumber?: string | null;
  indicative?: string | null;
  gender?: string | null;
  isVerify?: boolean | null;
  isKycVerified?: boolean | null;
  user?: Pick<IUser, 'id'> | null;
  kyc?: Pick<IKyc, 'id'> | null;
  tontines?: Pick<ITontine, 'id'>[] | null;
  notifications?: Pick<INotification, 'id'>[] | null;
}

export type NewUserProfile = Omit<IUserProfile, 'id'> & { id: null };
