import type { MenuItem } from "../api/types";
import { formatPrice } from "../format";
import { MAX_QUANTITY, type OrderComposition } from "../orders/useOrderComposition";
import { ErrorMessage } from "../ui/ErrorMessage";

type Props = { items: MenuItem[]; composition: OrderComposition };

export const MenuPage = ({ items, composition }: Props) => {
  const { quantities, phase, canPlace, change, place } = composition;
  if (items.length === 0) return <p>Menu is unavailable</p>;
  return (
    <>
      <ul>
        {items.map((item) => {
          const quantity = quantities[item.id] ?? 0;
          return (
            <li key={item.id}>
              <h2>{item.name}</h2>
              <p>{item.description}</p>
              <p>{formatPrice(item.price)}</p>
              <div role="group" aria-label={`Quantity of ${item.name}`}>
                <button
                  type="button"
                  aria-label={`Remove one ${item.name}`}
                  disabled={quantity === 0}
                  onClick={() => change(item.id, -1)}
                >
                  -
                </button>
                <output aria-label={`${item.name} quantity`}>{quantity}</output>
                <button
                  type="button"
                  aria-label={`Add one ${item.name}`}
                  disabled={quantity >= MAX_QUANTITY}
                  onClick={() => change(item.id, 1)}
                >
                  +
                </button>
              </div>
            </li>
          );
        })}
      </ul>
      <button type="button" disabled={!canPlace} onClick={place}>
        Place order
      </button>
      {phase.status === "placed" && <p role="status">Order placed. Total: {formatPrice(phase.total)}</p>}
      {phase.status === "error" && <ErrorMessage onRetry={place} />}
    </>
  );
};
