export default function ProductResults({ products, onClose }) {
  if (!products || products.length === 0) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-end sm:items-center sm:justify-center">
      <div
        className="absolute inset-0"
        style={{ background: 'rgba(43, 32, 19, 0.45)' }}
        onClick={onClose}
      />

      <div
        className="relative w-full sm:max-w-md rounded-t-3xl sm:rounded-3xl px-5 pt-5 pb-8 sm:pb-6 max-h-[80vh] overflow-y-auto rise-in"
        style={{ background: 'var(--ivory)', border: '1px solid var(--border)' }}
      >
        <div className="flex items-center justify-between mb-4">
          <h2 className="font-display text-lg font-semibold" style={{ color: 'var(--ink)' }}>
            Found {products.length} {products.length === 1 ? 'match' : 'matches'}
          </h2>
          <button
            onClick={onClose}
            aria-label="Close"
            className="w-8 h-8 rounded-full flex items-center justify-center"
            style={{ background: 'var(--turmeric-pale)', color: 'var(--turmeric-deep)' }}
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
              <path d="M6 6l12 12M18 6L6 18" stroke="currentColor" strokeWidth="2" strokeLinecap="round" />
            </svg>
          </button>
        </div>

        <ul className="space-y-2">
          {products.map((p, i) => (
            <li
              key={p.id || i}
              className="flex items-center justify-between gap-3 rounded-2xl px-4 py-3"
              style={{ background: 'var(--card)', border: '1px solid var(--border)' }}
            >
              <div className="min-w-0">
                <p className="text-sm font-medium truncate" style={{ color: 'var(--ink)' }}>{p.name}</p>
                {p.brand && <p className="text-xs mt-0.5" style={{ color: 'var(--ink-soft)' }}>{p.brand}</p>}
              </div>
              <span className="font-mono text-sm flex-shrink-0" style={{ color: 'var(--turmeric-deep)' }}>
                ₹{p.price}
              </span>
            </li>
          ))}
        </ul>
      </div>
    </div>
  );
}