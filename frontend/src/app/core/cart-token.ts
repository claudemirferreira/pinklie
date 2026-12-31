const KEY = 'pinklie.cartToken';

export function getOrCreateCartToken(): string {
  const existing = localStorage.getItem(KEY);
  if (existing) {
    return existing;
  }
  const token = crypto.randomUUID();
  localStorage.setItem(KEY, token);
  return token;
}
