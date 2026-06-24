import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { IOtp } from '../otp.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../otp.test-samples';

import { OtpService, RestOtp } from './otp.service';

const requireRestSample: RestOtp = {
  ...sampleWithRequiredData,
  expirationDate: sampleWithRequiredData.expirationDate?.toJSON(),
};

describe('Otp Service', () => {
  let service: OtpService;
  let httpMock: HttpTestingController;
  let expectedResult: IOtp | IOtp[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(OtpService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  describe('Service methods', () => {
    it('should find an element', () => {
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.find(123).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should create a Otp', () => {
      const otp = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(otp).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a Otp', () => {
      const otp = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(otp).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a Otp', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of Otp', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a Otp', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests.length).toBe(1);
    });

    describe('addOtpToCollectionIfMissing', () => {
      it('should add a Otp to an empty array', () => {
        const otp: IOtp = sampleWithRequiredData;
        expectedResult = service.addOtpToCollectionIfMissing([], otp);
        expect(expectedResult).toEqual([otp]);
      });

      it('should not add a Otp to an array that contains it', () => {
        const otp: IOtp = sampleWithRequiredData;
        const otpCollection: IOtp[] = [
          {
            ...otp,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addOtpToCollectionIfMissing(otpCollection, otp);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a Otp to an array that doesn't contain it", () => {
        const otp: IOtp = sampleWithRequiredData;
        const otpCollection: IOtp[] = [sampleWithPartialData];
        expectedResult = service.addOtpToCollectionIfMissing(otpCollection, otp);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(otp);
      });

      it('should add only unique Otp to an array', () => {
        const otpArray: IOtp[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const otpCollection: IOtp[] = [sampleWithRequiredData];
        expectedResult = service.addOtpToCollectionIfMissing(otpCollection, ...otpArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const otp: IOtp = sampleWithRequiredData;
        const otp2: IOtp = sampleWithPartialData;
        expectedResult = service.addOtpToCollectionIfMissing([], otp, otp2);
        expect(expectedResult).toEqual([otp, otp2]);
      });

      it('should accept null and undefined values', () => {
        const otp: IOtp = sampleWithRequiredData;
        expectedResult = service.addOtpToCollectionIfMissing([], null, otp, undefined);
        expect(expectedResult).toEqual([otp]);
      });

      it('should return initial array if no Otp is added', () => {
        const otpCollection: IOtp[] = [sampleWithRequiredData];
        expectedResult = service.addOtpToCollectionIfMissing(otpCollection, undefined, null);
        expect(expectedResult).toEqual(otpCollection);
      });
    });

    describe('compareOtp', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareOtp(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 24935 };
        const entity2 = null;

        const compareResult1 = service.compareOtp(entity1, entity2);
        const compareResult2 = service.compareOtp(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 24935 };
        const entity2 = { id: 21363 };

        const compareResult1 = service.compareOtp(entity1, entity2);
        const compareResult2 = service.compareOtp(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 24935 };
        const entity2 = { id: 24935 };

        const compareResult1 = service.compareOtp(entity1, entity2);
        const compareResult2 = service.compareOtp(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
