import type { MenuItem } from "../api/types";
import { formatPrice } from "../format";

type Props = { items: MenuItem[] };

export const MenuPage = ({ items }: Props) => {
  if (items.length === 0) return <p>Menu is unavailable</p>;
  return (
    <ul>
      {items.map((item) => (
        <li key={item.id}>
          <h2>{item.name}</h2>
          <p>{item.description}</p>
          <p>{formatPrice(item.price)}</p>
        </li>
      ))}
    </ul>
  );
};
