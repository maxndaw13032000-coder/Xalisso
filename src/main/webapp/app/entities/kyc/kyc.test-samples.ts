import { IKyc, NewKyc } from './kyc.model';

export const sampleWithRequiredData: IKyc = {
  id: 13085,
  idCardNumber: 'cyan',
  idCardRecto: '../fake-data/blob/hipster.png',
  idCardRectoContentType: 'unknown',
  idCardVerso: '../fake-data/blob/hipster.png',
  idCardVersoContentType: 'unknown',
};

export const sampleWithPartialData: IKyc = {
  id: 21127,
  idCardNumber: 'groin groin compenser pendant',
  idCardRecto: '../fake-data/blob/hipster.png',
  idCardRectoContentType: 'unknown',
  idCardVerso: '../fake-data/blob/hipster.png',
  idCardVersoContentType: 'unknown',
};

export const sampleWithFullData: IKyc = {
  id: 20276,
  idCardNumber: 'sous qualifier triathlète',
  idCardRecto: '../fake-data/blob/hipster.png',
  idCardRectoContentType: 'unknown',
  idCardVerso: '../fake-data/blob/hipster.png',
  idCardVersoContentType: 'unknown',
};

export const sampleWithNewData: NewKyc = {
  idCardNumber: 'de façon à auprès de',
  idCardRecto: '../fake-data/blob/hipster.png',
  idCardRectoContentType: 'unknown',
  idCardVerso: '../fake-data/blob/hipster.png',
  idCardVersoContentType: 'unknown',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
