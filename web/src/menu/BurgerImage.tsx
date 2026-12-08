import { useState } from "react";
import { imageUrl } from "../api/client";
import type { MenuItem } from "../api/types";

type Props = { item: MenuItem };

export const BurgerImage = ({ item }: Props) => {
  const [loaded, setLoaded] = useState(false);
  if (!item.imagePath) return <div className="burger-image" role="img" aria-label={item.name} />;
  return (
    <div className="burger-image">
      <img
        className={loaded ? undefined : "is-loading"}
        src={imageUrl(item.imagePath)}
        alt={item.name}
        onLoad={() => setLoaded(true)}
        onError={() => setLoaded(false)}
      />
    </div>
  );
};
