export interface WhatsAppOrderRequest {
  customerName?: string;
  whatsapp?: string;
  address?: {
    cep: string;
    street: string;
    number: string;
    district: string;
    city: string;
    state: string;
  };
}

export interface WhatsAppOrderResponse {
  orderNumber: string;
  status: string;
  whatsappUrl: string;
}
