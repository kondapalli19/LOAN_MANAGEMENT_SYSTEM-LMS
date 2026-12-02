import { HttpInterceptorFn } from '@angular/common/http';

function getCookie(name: string): string | null {
  const match = document.cookie.match(new RegExp('(?:^|; )' + name + '=([^;]*)'));
  return match ? decodeURIComponent(match[1]) : null;
}

export const apiInterceptor: HttpInterceptorFn = (req, next) => {
  let request = req.clone({ withCredentials: true });

  if (!['GET', 'HEAD', 'OPTIONS'].includes(req.method)) {
    const token = getCookie('XSRF-TOKEN');
    if (token) {
      request = request.clone({ setHeaders: { 'X-XSRF-TOKEN': token } });
    }
  }
  return next(request);
};