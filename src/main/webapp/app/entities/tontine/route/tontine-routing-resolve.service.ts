import { HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';

import { EMPTY, Observable, of } from 'rxjs';
import { catchError } from 'rxjs/operators';

import { TontineService } from '../service/tontine.service';
import { ITontine } from '../tontine.model';

const tontineResolve = (route: ActivatedRouteSnapshot): Observable<null | ITontine> => {
  const id = route.params.id;
  if (id) {
    const router = inject(Router);
    const service = inject(TontineService);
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

export default tontineResolve;
