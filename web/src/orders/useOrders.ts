import { listOrders } from "../api/client";
import { useLoad } from "../ui/useLoad";

export const useOrders = () => useLoad(listOrders);
