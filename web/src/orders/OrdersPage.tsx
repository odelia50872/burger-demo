import { formatPrice } from "../format";
import { LoadView } from "../ui/LoadView";
import { useOrders } from "./useOrders";

export const OrdersPage = () => {
  const { state, retry } = useOrders();
  return (
    <LoadView state={state} onRetry={retry}>
      {(orders) =>
        orders.length === 0 ? (
          <p>No orders yet</p>
        ) : (
          <ul>
            {orders.map((order) => (
              <li key={order.id}>
                <ul>
                  {order.items.map((item) => (
                    <li key={item.burgerId}>
                      {item.name} x {item.quantity}
                    </li>
                  ))}
                </ul>
                <p>Total: {formatPrice(order.total)}</p>
                <p>Status: {order.status}</p>
              </li>
            ))}
          </ul>
        )
      }
    </LoadView>
  );
};
