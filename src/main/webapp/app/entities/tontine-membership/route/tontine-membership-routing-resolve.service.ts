import { HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';

import { EMPTY, Observable, of } from 'rxjs';
import { catchError } from 'rxjs/operators';

import { TontineMembershipService } from '../service/tontine-membership.service';
import { ITontineMembership } from '../tontine-membership.model';

const tontineMembershipResolve = (route: ActivatedRouteSnapshot): Observable<null | ITontineMembership> => {
  const id = route.params.id;
  if (id) {
    const router = inject(Router);
    const service = inject(TontineMembershipService);
    return service.find(id).pipe(
      catchError((error: HttpErrorResponse) => {
        if (error.status === 404) {
          router.navigate(['404']);
        } else {
          router.navigate(['error']);
        }
        return EMPTY;
      }),
    );
  }

  return of(null);
};

export default tontineMembershipResolve;
