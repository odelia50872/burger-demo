import { listMenu } from "../api/client";
import { useLoad } from "../ui/useLoad";

export const useMenu = () => useLoad(listMenu);
