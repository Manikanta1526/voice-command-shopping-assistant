export default function Toast({ message, type = 'info', onClose }) {
  if (!message) return null;

  const styles = {
    success: { background: 'var(--sage-pale)', color: '#33502A', border: '1px solid #CFDFC2' },
    error: { background: 'var(--clay-pale)', color: '#7A2E1B', border: '1px solid #E3B7A6' },
    info: { background: 'var(--turmeric-pale)', color: 'var(--turmeric-deep)', border: '1px solid #F0DFA0' },
  };

  return (
    <div className="fixed top-20 left-0 right-0 z-50 flex justify-center px-5 pointer-events-none">
      <div
        role="status"
        className="fade-in pointer-events-auto max-w-sm w-full rounded-2xl px-4 py-3 flex items-center justify-between gap-3 shadow-lg"
        style={styles[type] || styles.info}
      >
        <p className="text-sm font-medium">{message}</p>
        <button
          onClick={onClose}
          aria-label="Dismiss"
          className="flex-shrink-0 opacity-70 hover:opacity-100"
        >
          <svg width="14" height="14" viewBox="0 0 24 24" fill="none">
            <path d="M6 6l12 12M18 6L6 18" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" />
          </svg>
        </button>
      </div>
    </div>
  );
}