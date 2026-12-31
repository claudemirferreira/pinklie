export interface Payment {
  paymentId: string;
  method: string;
  status: string;
  qrCode?: string;
  qrCodeBase64?: string;
  digitableLine?: string;
  expiresAt?: string;
  orderStatus: string;
}

export interface OrderPaymentView {
  orderNumber: string;
  status: string;
  total: number;
  pixEnabled: boolean;
  cardEnabled: boolean;
  boletoEnabled: boolean;
  publicKey: string;
  sandbox: boolean;
  payment: Payment | null;
}
