import { HttpInterceptorFn } from '@angular/common/http';
import { getOrCreateCartToken } from './cart-token';

export const cartTokenInterceptor: HttpInterceptorFn = (req, next) => {
  if (!req.url.startsWith('/api/')) {
    return next(req);
  }
  const headers: Record<string, string> = {
    'X-Cart-Token': getOrCreateCartToken(),
  };
  const token = localStorage.getItem('pinklie.token');
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }
  return next(req.clone({ setHeaders: headers }));
};
