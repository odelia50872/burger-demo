import { useState } from "react";
import { LoadView } from "./ui/LoadView";
import { MenuPage } from "./menu/MenuPage";
import { useMenu } from "./menu/useMenu";
import { OrdersPage } from "./orders/OrdersPage";
import { useOrderComposition } from "./orders/useOrderComposition";

const TABS = ["Menu", "My orders"] as const;
type Tab = (typeof TABS)[number];

export const App = () => {
  const [tab, setTab] = useState<Tab>("Menu");
  const menu = useMenu();
  const composition = useOrderComposition();

  return (
    <main>
      <nav>
        {TABS.map((name) => (
          <button
            key={name}
            type="button"
            aria-current={tab === name ? "page" : undefined}
            onClick={() => setTab(name)}
          >
            {name}
          </button>
        ))}
      </nav>
      {tab === "Menu" ? (
        <LoadView state={menu.state} onRetry={menu.retry}>
          {(items) => <MenuPage items={items} composition={composition} />}
        </LoadView>
      ) : (
        <OrdersPage />
      )}
    </main>
  );
};
