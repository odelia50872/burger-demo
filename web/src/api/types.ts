export type MenuItem = {
  id: string;
  name: string;
  description: string;
  price: number;
  imagePath?: string;
};

export type CreateOrderItem = {
  burgerId: string;
  quantity: number;
};

export type CreateOrderRequest = {
  items: CreateOrderItem[];
};

export type OrderItem = {
  burgerId: string;
  name: string;
  quantity: number;
  unitPrice: number;
};

export type Order = {
  id: string;
  items: OrderItem[];
  total: number;
  status: "received";
  createdAt: string;
};
