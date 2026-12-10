import type { MenuItem } from "../api/types";
import { formatPrice } from "../format";
import { MAX_QUANTITY, type OrderComposition } from "./useOrderComposition";
import { BurgerImage } from "./BurgerImage";
import { ErrorMessage } from "../ui/ErrorMessage";

type Props = { items: MenuItem[]; composition: OrderComposition };

export const MenuPage = ({ items, composition }: Props) => {
  const { quantities, phase, canPlace, change, place } = composition;
  const sending = phase.status === "sending";
  if (items.length === 0) return <p className="message">Menu is unavailable</p>;
  return (
    <>
      <ul className="card-list menu-grid">
        {items.map((item) => {
          const quantity = quantities[item.id] ?? 0;
          return (
            <li key={item.id} className="card">
              <div className="burger-media">
                <BurgerImage item={item} />
                <p className="price-badge">{formatPrice(item.price)}</p>
              </div>
              <h2>{item.name}</h2>
              <p className="description">{item.description}</p>
              <div className="quantity-row" role="group" aria-label={`Quantity of ${item.name}`}>
                <button
                  type="button"
                  className="button-quantity"
                  aria-label={`Remove one ${item.name}`}
                  disabled={sending || quantity === 0}
                  onClick={() => change(item.id, -1)}
                >
                  -
                </button>
                <output aria-label={`${item.name} quantity`}>{quantity}</output>
                <button
                  type="button"
                  className="button-quantity"
                  aria-label={`Add one ${item.name}`}
                  disabled={sending || quantity >= MAX_QUANTITY}
                  onClick={() => change(item.id, 1)}
                >
                  +
                </button>
              </div>
            </li>
          );
        })}
      </ul>
      <div className="actions">
        <button type="button" className="button-primary" disabled={!canPlace} onClick={place}>
          {sending ? "Sending…" : "Place order"}
        </button>
        {phase.status === "placed" && (
          <p className="message" role="status">
            Order placed. Total: {formatPrice(phase.total)}
          </p>
        )}
      </div>
      {phase.status === "error" && <ErrorMessage onRetry={place} />}
    </>
  );
};
