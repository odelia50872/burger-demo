type IconName = "restaurant" | "receipt";

const PATHS: Record<IconName, string> = {
  restaurant:
    "M285-80v-368q-52-11-88.5-52.5T160-600v-280h60v280h65v-280h60v280h65v-280h60v280q0 58-36.5 99.5T345-448v368h-60Zm415 0v-320H585v-305q0-79 48-127t127-48v800h-60Z",
  receipt:
    "M120-81v-798l60 60 60-60 60 60 60-60 60 60 60-60 60 60 60-60 60 60 60-60 60 60 60-60v798l-60-60-60 60-60-60-60 60-60-60-60 60-60-59.85L360-81l-60-59.85L240-81l-60-59.85L120-81Zm117-215h490v-60H237v60Zm0-154h490v-60H237v60Zm0-155h490v-60H237v60Zm-57 423h600v-596H180v596Zm0-596v596-596Z",
};

const Icon = ({ name }: { name: IconName }) => (
  <svg viewBox="0 -960 960 960" aria-hidden="true" focusable="false" data-icon={name} fill="currentColor">
    <path d={PATHS[name]} />
  </svg>
);

export const RestaurantIcon = () => <Icon name="restaurant" />;

export const ReceiptIcon = () => <Icon name="receipt" />;
