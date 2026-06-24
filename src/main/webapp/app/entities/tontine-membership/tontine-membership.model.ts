import dayjs from 'dayjs/esm';

import { ITontine } from 'app/entities/tontine/tontine.model';
import { IUserProfile } from 'app/entities/user-profile/user-profile.model';

export interface ITontineMembership {
  id: number;
  drawOrder?: number | null;
  joinedAt?: dayjs.Dayjs | null;
  user?: Pick<IUserProfile, 'id'> | null;
  tontine?: Pick<ITontine, 'id'> | null;
}

export type NewTontineMembership = Omit<ITontineMembership, 'id'> & { id: null };
