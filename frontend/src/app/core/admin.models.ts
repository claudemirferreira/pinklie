export interface AdminOrderItem {
  id: string;
  variantId: string;
  productName: string;
  color: string;
  size: string;
  quantity: number;
  unitPrice: number;
  stock: number;
}

export interface AdminOrder {
  id: string;
  orderNumber: string;
  userId: string | null;
  status: string;
  channel: string;
  customerName: string | null;
  customerWhatsapp: string | null;
  subtotal: number;
  shipping: number;
  total: number;
  paymentMethod: string | null;
  cep: string | null;
  street: string | null;
  number: string | null;
  neighborhood: string | null;
  city: string | null;
  state: string | null;
  createdAt: string;
  items: AdminOrderItem[];
}
