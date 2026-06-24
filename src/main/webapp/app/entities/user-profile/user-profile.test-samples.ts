import { IUserProfile, NewUserProfile } from './user-profile.model';

export const sampleWithRequiredData: IUserProfile = {
  id: 4033,
  phoneNumber: 'crever personnel drôlement',
  indicative: 'gigantesque d’autant que au point que',
  isVerify: true,
  isKycVerified: false,
};

export const sampleWithPartialData: IUserProfile = {
  id: 9981,
  phoneNumber: 'autrement',
  indicative: 'vide après que',
  gender: 'enregistrer touchant',
  isVerify: true,
  isKycVerified: true,
};

export const sampleWithFullData: IUserProfile = {
  id: 9570,
  phoneNumber: 'antagoniste entrer circulaire',
  indicative: 'prestataire de services rapide',
  gender: 'croâ abriter',
  isVerify: true,
  isKycVerified: false,
};

export const sampleWithNewData: NewUserProfile = {
  phoneNumber: 'vouh outre altruiste',
  indicative: 'quelque',
  isVerify: false,
  isKycVerified: true,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
