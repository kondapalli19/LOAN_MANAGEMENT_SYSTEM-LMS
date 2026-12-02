import { HttpInterceptorFn } from '@angular/common/http';
import { environment } from '../../environments/environment';

export const fapiHeadersInterceptor: HttpInterceptorFn = (req, next) => {
  // Only touch calls to the loan API, not /auth
  if (!req.url.startsWith(`${environment.apiUrl}/api/`)) {
    return next(req);
  }

  const headers: Record<string, string> = {
    'x-fapi-auth-date': new Date().toUTCString(),   // HTTP-date format
    'x-fapi-interaction-id': crypto.randomUUID(),
    'x-fapi-customer-ip-address': '127.0.0.1'       // see note below
  };

  return next(req.clone({ setHeaders: headers }));
};