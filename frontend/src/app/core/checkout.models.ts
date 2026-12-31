export interface AddressPayload {
  cep: string;
  street: string;
  number: string;
  neighborhood: string;
  city: string;
  state: string;
}

export interface Address extends AddressPayload {
  id: string;
}

export interface ShippingQuote {
  eligible: boolean;
  city: string;
  shipping: number;
  deadlineDays: number;
}

export interface CheckoutResult {
  orderNumber: string;
  status: string;
  subtotal: number;
  shipping: number;
  total: number;
}
