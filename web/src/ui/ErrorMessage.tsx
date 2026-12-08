type Props = { onRetry: () => void };

export const ErrorMessage = ({ onRetry }: Props) => (
  <div className="message-error" role="alert">
    <p>Something went wrong</p>
    <button type="button" className="button-primary" onClick={onRetry}>
      Retry
    </button>
  </div>
);
