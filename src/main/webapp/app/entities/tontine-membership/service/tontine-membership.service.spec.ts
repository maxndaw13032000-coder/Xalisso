import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { ITontineMembership } from '../tontine-membership.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../tontine-membership.test-samples';

import { RestTontineMembership, TontineMembershipService } from './tontine-membership.service';

const requireRestSample: RestTontineMembership = {
  ...sampleWithRequiredData,
  joinedAt: sampleWithRequiredData.joinedAt?.toJSON(),
};

describe('TontineMembership Service', () => {
  let service: TontineMembershipService;
  let httpMock: HttpTestingController;
  let expectedResult: ITontineMembership | ITontineMembership[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(TontineMembershipService);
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

    it('should create a TontineMembership', () => {
      const tontineMembership = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(tontineMembership).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a TontineMembership', () => {
      const tontineMembership = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(tontineMembership).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a TontineMembership', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of TontineMembership', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a TontineMembership', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests.length).toBe(1);
    });

    describe('addTontineMembershipToCollectionIfMissing', () => {
      it('should add a TontineMembership to an empty array', () => {
        const tontineMembership: ITontineMembership = sampleWithRequiredData;
        expectedResult = service.addTontineMembershipToCollectionIfMissing([], tontineMembership);
        expect(expectedResult).toEqual([tontineMembership]);
      });

      it('should not add a TontineMembership to an array that contains it', () => {
        const tontineMembership: ITontineMembership = sampleWithRequiredData;
        const tontineMembershipCollection: ITontineMembership[] = [
          {
            ...tontineMembership,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addTontineMembershipToCollectionIfMissing(tontineMembershipCollection, tontineMembership);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a TontineMembership to an array that doesn't contain it", () => {
        const tontineMembership: ITontineMembership = sampleWithRequiredData;
        const tontineMembershipCollection: ITontineMembership[] = [sampleWithPartialData];
        expectedResult = service.addTontineMembershipToCollectionIfMissing(tontineMembershipCollection, tontineMembership);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(tontineMembership);
      });

      it('should add only unique TontineMembership to an array', () => {
        const tontineMembershipArray: ITontineMembership[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const tontineMembershipCollection: ITontineMembership[] = [sampleWithRequiredData];
        expectedResult = service.addTontineMembershipToCollectionIfMissing(tontineMembershipCollection, ...tontineMembershipArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const tontineMembership: ITontineMembership = sampleWithRequiredData;
        const tontineMembership2: ITontineMembership = sampleWithPartialData;
        expectedResult = service.addTontineMembershipToCollectionIfMissing([], tontineMembership, tontineMembership2);
        expect(expectedResult).toEqual([tontineMembership, tontineMembership2]);
      });

      it('should accept null and undefined values', () => {
        const tontineMembership: ITontineMembership = sampleWithRequiredData;
        expectedResult = service.addTontineMembershipToCollectionIfMissing([], null, tontineMembership, undefined);
        expect(expectedResult).toEqual([tontineMembership]);
      });

      it('should return initial array if no TontineMembership is added', () => {
        const tontineMembershipCollection: ITontineMembership[] = [sampleWithRequiredData];
        expectedResult = service.addTontineMembershipToCollectionIfMissing(tontineMembershipCollection, undefined, null);
        expect(expectedResult).toEqual(tontineMembershipCollection);
      });
    });

    describe('compareTontineMembership', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareTontineMembership(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 36 };
        const entity2 = null;

        const compareResult1 = service.compareTontineMembership(entity1, entity2);
        const compareResult2 = service.compareTontineMembership(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 36 };
        const entity2 = { id: 7150 };

        const compareResult1 = service.compareTontineMembership(entity1, entity2);
        const compareResult2 = service.compareTontineMembership(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 36 };
        const entity2 = { id: 36 };

        const compareResult1 = service.compareTontineMembership(entity1, entity2);
        const compareResult2 = service.compareTontineMembership(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
