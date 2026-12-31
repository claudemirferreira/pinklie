export interface CartItem {
  id: string;
  variantId: string;
  productName: string;
  slug: string;
  color: string;
  size: string;
  quantity: number;
  unitPrice: number;
  lineTotal: number;
  stock: number;
}

export interface Cart {
  id: string;
  cartToken: string;
  items: CartItem[];
  subtotal: number;
  minOrder: number;
  missingToMinOrder: number;
  minOrderReached: boolean;
}
