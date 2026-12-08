type Props = { onRetry: () => void };

export const ErrorMessage = ({ onRetry }: Props) => (
  <div role="alert">
    <p>Something went wrong</p>
    <button type="button" onClick={onRetry}>
      Retry
    </button>
  </div>
);
