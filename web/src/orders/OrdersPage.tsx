import { formatPrice } from "../format";
import { LoadView } from "../ui/LoadView";
import { useOrders } from "./useOrders";

export const OrdersPage = () => {
  const { state, retry } = useOrders();
  return (
    <LoadView state={state} onRetry={retry}>
      {(orders) =>
        orders.length === 0 ? (
          <p className="message">No orders yet</p>
        ) : (
          <ul className="card-list">
            {orders.map((order) => (
              <li key={order.id} className="card">
                <ul className="order-lines">
                  {order.items.map((item) => (
                    <li key={item.burgerId}>
                      {item.name} x {item.quantity}
                    </li>
                  ))}
                </ul>
                <p className="price">Total: {formatPrice(order.total)}</p>
                <p>Status: {order.status}</p>
              </li>
            ))}
          </ul>
        )
      }
    </LoadView>
  );
};
