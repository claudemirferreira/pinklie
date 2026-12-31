export interface AccountOrderSummary {
  orderNumber: string;
  status: string;
  channel: string;
  total: number;
  createdAt: string;
}

export interface AccountOrderItem {
  productName: string;
  color: string;
  size: string;
  quantity: number;
  unitPrice: number;
}

export interface AccountOrderDetail {
  orderNumber: string;
  status: string;
  channel: string;
  subtotal: number;
  shipping: number;
  total: number;
  paymentMethod: string | null;
  paymentStatus: string | null;
  cep: string | null;
  street: string | null;
  number: string | null;
  neighborhood: string | null;
  city: string | null;
  state: string | null;
  createdAt: string;
  items: AccountOrderItem[];
}
