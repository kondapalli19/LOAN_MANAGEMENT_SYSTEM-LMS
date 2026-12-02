import {
  HttpEvent,
  HttpHandlerFn,
  HttpInterceptorFn,
  HttpRequest
} from '@angular/common/http';

import { Observable } from 'rxjs';

const generateUuid = (): string => {
  if (typeof crypto !== 'undefined' && typeof crypto.randomUUID === 'function') {
    return crypto.randomUUID();
  }

  return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, (char) => {
    const random = Math.floor(Math.random() * 16);
    const value = char === 'x'
      ? random
      : (random & 0x3) | 0x8;

    return value.toString(16);
  });
};

export const loanHeaderInterceptor: HttpInterceptorFn =
  (
    req: HttpRequest<unknown>,
    next: HttpHandlerFn
  ): Observable<HttpEvent<unknown>> => {

    // Change this to your actual Loan API URL
    const isLoanApi = req.url.includes('/api/loans');

    if (!isLoanApi) {
      return next(req);
    }

    const loanRequest = req.clone({
      headers: req.headers
        .set('x-fapi-auth-date', new Date().toISOString())
        .set('x-fapi-customer-ip-address', '127.0.0.1')
        .set('x-fapi-interaction-id', generateUuid())
    });

    return next(loanRequest);
  };