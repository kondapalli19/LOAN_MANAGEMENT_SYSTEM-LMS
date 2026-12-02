import { ApplicationConfig } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { routes } from './app.routes';
import { apiInterceptor } from './core/api.interceptor';
import { fapiHeadersInterceptor } from './core/fapi-headers.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),
    provideHttpClient(withInterceptors([apiInterceptor])),
    provideHttpClient(
      withInterceptors([apiInterceptor, fapiHeadersInterceptor])
    )
  ]
};