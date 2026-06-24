export interface IKyc {
  id: number;
  idCardNumber?: string | null;
  idCardRecto?: string | null;
  idCardRectoContentType?: string | null;
  idCardVerso?: string | null;
  idCardVersoContentType?: string | null;
}

export type NewKyc = Omit<IKyc, 'id'> & { id: null };
