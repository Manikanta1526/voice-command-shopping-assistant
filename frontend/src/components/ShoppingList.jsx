export default function ShoppingList({ items, loading, onToggle, onDelete, onUpdateQty }) {
  if (loading) {
    return (
      <div className="space-y-2">
        {[0, 1, 2].map(i => (
          <div
            key={i}
            className="h-16 rounded-2xl animate-pulse"
            style={{ background: 'var(--card)', border: '1px solid var(--border)' }}
          />
        ))}
      </div>
    );
  }

  if (!items || items.length === 0) {
    return (
      <div
        className="rounded-2xl px-5 py-8 text-center"
        style={{ background: 'var(--card)', border: '1px dashed var(--border)' }}
      >
        <p className="font-display text-base font-medium" style={{ color: 'var(--ink)' }}>
          Your list is empty
        </p>
        <p className="text-sm mt-1" style={{ color: 'var(--ink-soft)' }}>
          Tap the mic below and say "add milk" to get started.
        </p>
      </div>
    );
  }

  return (
    <ul className="space-y-2">
      {items.map(item => (
        <li
          key={item.id}
          className="rise-in flex items-center gap-3 rounded-2xl px-4 py-3"
          style={{
            background: item.purchased ? 'var(--sage-pale)' : 'var(--card)',
            border: `1px solid ${item.purchased ? '#CFDFC2' : 'var(--border)'}`,
          }}
        >
          <button
            onClick={() => onToggle(item)}
            aria-label={item.purchased ? 'Mark as not purchased' : 'Mark as purchased'}
            className="flex-shrink-0 rounded-full flex items-center justify-center transition-colors"
            style={{
              width: 26,
              height: 26,
              border: `2px solid ${item.purchased ? 'var(--sage)' : 'var(--turmeric-deep)'}`,
              background: item.purchased ? 'var(--sage)' : 'transparent',
            }}
          >
            {item.purchased && (
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none">
                <path d="M5 13l4 4L19 7" stroke="white" strokeWidth="3" strokeLinecap="round" strokeLinejoin="round" />
              </svg>
            )}
          </button>

          <div className="flex-1 min-w-0">
            <p
              className="text-sm font-medium truncate"
              style={{
                color: item.purchased ? 'var(--ink-soft)' : 'var(--ink)',
                textDecoration: item.purchased ? 'line-through' : 'none',
              }}
            >
              {item.name}
            </p>
          </div>

          <div className="flex items-center gap-1.5 flex-shrink-0">
            <button
              onClick={() => onUpdateQty(item, Math.max(1, (item.quantity || 1) - 1))}
              aria-label="Decrease quantity"
              className="w-7 h-7 rounded-full flex items-center justify-center text-sm font-mono"
              style={{ background: 'var(--turmeric-pale)', color: 'var(--turmeric-deep)' }}
            >
              −
            </button>
            <span className="font-mono text-sm w-5 text-center" style={{ color: 'var(--ink)' }}>
              {item.quantity || 1}
            </span>
            <button
              onClick={() => onUpdateQty(item, (item.quantity || 1) + 1)}
              aria-label="Increase quantity"
              className="w-7 h-7 rounded-full flex items-center justify-center text-sm font-mono"
              style={{ background: 'var(--turmeric-pale)', color: 'var(--turmeric-deep)' }}
            >
              +
            </button>
          </div>

          <button
            onClick={() => onDelete(item.id)}
            aria-label="Remove item"
            className="flex-shrink-0 w-8 h-8 rounded-full flex items-center justify-center transition-colors"
            style={{ color: 'var(--clay)' }}
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
              <path d="M6 6l12 12M18 6L6 18" stroke="currentColor" strokeWidth="2" strokeLinecap="round" />
            </svg>
          </button>
        </li>
      ))}
    </ul>
  );
}