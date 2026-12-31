import { HttpInterceptorFn } from '@angular/common/http';
import { getOrCreateCartToken } from './cart-token';

export const cartTokenInterceptor: HttpInterceptorFn = (req, next) => {
  if (!req.url.startsWith('/api/')) {
    return next(req);
  }
  return next(req.clone({
    setHeaders: { 'X-Cart-Token': getOrCreateCartToken() },
  }));
};
