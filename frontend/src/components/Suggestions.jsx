export default function Suggestions({ smart, seasonal, onAdd }) {
  const hasSmart = smart && smart.length > 0;

  if (!hasSmart && !seasonal) return null;

  return (
    <div className="space-y-4">
      {seasonal && (
        <div
          className="rounded-2xl px-4 py-3 flex items-center gap-3 rise-in"
          style={{ background: 'linear-gradient(120deg, var(--turmeric-pale), var(--paper))', border: '1px solid var(--turmeric-pale)' }}
        >
          <span className="text-xl">🌾</span>
          <div className="min-w-0">
            <p className="text-xs font-semibold uppercase tracking-wide" style={{ color: 'var(--turmeric-deep)' }}>
              In season
            </p>
            <p className="text-sm truncate" style={{ color: 'var(--ink)' }}>
              {seasonal.message || seasonal.name}
            </p>
          </div>
        </div>
      )}

      {hasSmart && (
        <div>
          <h2 className="font-display text-sm font-semibold uppercase tracking-widest mb-3" style={{ color: 'var(--turmeric-deep)' }}>
            You usually need
          </h2>
          <div className="flex flex-wrap gap-2">
            {smart.map((s, i) => {
              const label = typeof s === 'string' ? s : s.item;
              return (
                <button
                  key={label || i}
                  onClick={() => onAdd(label)}
                  title={typeof s === 'object' ? s.message : undefined}
                  className="chip rounded-full px-3.5 py-2 text-sm font-medium flex items-center gap-1.5"
                  style={{ color: 'var(--ink)' }}
                >
                  <span style={{ color: 'var(--turmeric-deep)', fontSize: '0.85em' }}>+</span>
                  {label}
                </button>
              );
            })}
          </div>
        </div>
      )}
    </div>
  );
}