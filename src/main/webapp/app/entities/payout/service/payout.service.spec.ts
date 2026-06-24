import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { IPayout } from '../payout.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../payout.test-samples';

import { PayoutService, RestPayout } from './payout.service';

const requireRestSample: RestPayout = {
  ...sampleWithRequiredData,
  createdAt: sampleWithRequiredData.createdAt?.toJSON(),
};

describe('Payout Service', () => {
  let service: PayoutService;
  let httpMock: HttpTestingController;
  let expectedResult: IPayout | IPayout[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(PayoutService);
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

    it('should create a Payout', () => {
      const payout = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(payout).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a Payout', () => {
      const payout = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(payout).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a Payout', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of Payout', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a Payout', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests.length).toBe(1);
    });

    describe('addPayoutToCollectionIfMissing', () => {
      it('should add a Payout to an empty array', () => {
        const payout: IPayout = sampleWithRequiredData;
        expectedResult = service.addPayoutToCollectionIfMissing([], payout);
        expect(expectedResult).toEqual([payout]);
      });

      it('should not add a Payout to an array that contains it', () => {
        const payout: IPayout = sampleWithRequiredData;
        const payoutCollection: IPayout[] = [
          {
            ...payout,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addPayoutToCollectionIfMissing(payoutCollection, payout);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a Payout to an array that doesn't contain it", () => {
        const payout: IPayout = sampleWithRequiredData;
        const payoutCollection: IPayout[] = [sampleWithPartialData];
        expectedResult = service.addPayoutToCollectionIfMissing(payoutCollection, payout);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(payout);
      });

      it('should add only unique Payout to an array', () => {
        const payoutArray: IPayout[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const payoutCollection: IPayout[] = [sampleWithRequiredData];
        expectedResult = service.addPayoutToCollectionIfMissing(payoutCollection, ...payoutArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const payout: IPayout = sampleWithRequiredData;
        const payout2: IPayout = sampleWithPartialData;
        expectedResult = service.addPayoutToCollectionIfMissing([], payout, payout2);
        expect(expectedResult).toEqual([payout, payout2]);
      });

      it('should accept null and undefined values', () => {
        const payout: IPayout = sampleWithRequiredData;
        expectedResult = service.addPayoutToCollectionIfMissing([], null, payout, undefined);
        expect(expectedResult).toEqual([payout]);
      });

      it('should return initial array if no Payout is added', () => {
        const payoutCollection: IPayout[] = [sampleWithRequiredData];
        expectedResult = service.addPayoutToCollectionIfMissing(payoutCollection, undefined, null);
        expect(expectedResult).toEqual(payoutCollection);
      });
    });

    describe('comparePayout', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.comparePayout(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 13459 };
        const entity2 = null;

        const compareResult1 = service.comparePayout(entity1, entity2);
        const compareResult2 = service.comparePayout(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 13459 };
        const entity2 = { id: 16400 };

        const compareResult1 = service.comparePayout(entity1, entity2);
        const compareResult2 = service.comparePayout(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 13459 };
        const entity2 = { id: 13459 };

        const compareResult1 = service.comparePayout(entity1, entity2);
        const compareResult2 = service.comparePayout(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
