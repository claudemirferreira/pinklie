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

export interface AdminCategory {
  id: string;
  name: string;
  slug: string;
}

export interface AdminProductVariant {
  id?: string;
  sku: string;
  color: string;
  size: string;
  stock: number;
}

export interface AdminProduct {
  id: string;
  categoryId: string;
  categoryName: string;
  name: string;
  slug: string;
  code: string;
  description: string;
  wholesalePrice: number;
  active: boolean;
  images: string[];
  variants: AdminProductVariant[];
}

export interface AdminProductPayload {
  categoryId: string;
  name: string;
  slug?: string;
  code: string;
  description: string;
  wholesalePrice: number;
  active: boolean;
  variants: AdminProductVariant[];
}

export interface StoreSettings {
  minOrder: number;
  manausShipping: number;
  manausDeadlineDays: number;
  whatsappNumber: string;
  pixEnabled: boolean;
  cardEnabled: boolean;
  boletoEnabled: boolean;
}

export interface AdminCustomerSummary {
  id: string;
  name: string;
  email: string;
  whatsapp: string;
  documentType: string;
  document: string;
}

export interface AdminCustomerDetail extends AdminCustomerSummary {
  addresses: {
    id: string;
    cep: string;
    street: string;
    number: string;
    neighborhood: string;
    city: string;
    state: string;
  }[];
  orders: {
    orderNumber: string;
    status: string;
    channel: string;
    total: number;
    createdAt: string;
  }[];
}
