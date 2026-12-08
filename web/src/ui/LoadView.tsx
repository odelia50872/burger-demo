import type { ReactNode } from "react";
import { ErrorMessage } from "./ErrorMessage";
import { Loading } from "./Loading";
import type { LoadState } from "./useLoad";

type Props<T> = {
  state: LoadState<T>;
  onRetry: () => void;
  children: (data: T) => ReactNode;
};

export const LoadView = <T,>({ state, onRetry, children }: Props<T>) => {
  if (state.status === "loading") return <Loading />;
  if (state.status === "error") return <ErrorMessage onRetry={onRetry} />;
  return <>{children(state.data)}</>;
};
