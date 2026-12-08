import { useState } from "react";
import { LoadView } from "./ui/LoadView";
import { MenuPage } from "./menu/MenuPage";
import { useMenu } from "./menu/useMenu";
import { OrdersPage } from "./orders/OrdersPage";
import { useOrderComposition } from "./menu/useOrderComposition";
import { ReceiptIcon, RestaurantIcon } from "./ui/icons";

const TABS = [
  { name: "Menu", Icon: RestaurantIcon },
  { name: "My orders", Icon: ReceiptIcon },
] as const;
type Tab = (typeof TABS)[number]["name"];

export const App = () => {
  const [tab, setTab] = useState<Tab>("Menu");
  const menu = useMenu();
  const composition = useOrderComposition();

  return (
    <>
      <header className="app-header">
        <h1>Burger Demo</h1>
      </header>
      <main className="content">
        <nav className="tabs">
          {TABS.map(({ name, Icon }) => (
            <button
              key={name}
              type="button"
              className="tab"
              aria-current={tab === name ? "page" : undefined}
              onClick={() => setTab(name)}
            >
              <Icon />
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
    </>
  );
};
