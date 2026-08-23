export default function MicButton({ isListening, onClick, disabled }) {
  return (
    <div className="relative flex items-center justify-center" style={{ width: 96, height: 96 }}>
      {isListening && (
        <>
          <span
            className="mic-ripple absolute inset-0 rounded-full"
            style={{ background: 'var(--turmeric)' }}
          />
          <span
            className="mic-ripple delay-1 absolute inset-0 rounded-full"
            style={{ background: 'var(--turmeric)' }}
          />
          <span
            className="mic-ripple delay-2 absolute inset-0 rounded-full"
            style={{ background: 'var(--turmeric)' }}
          />
        </>
      )}

      <button
        onClick={onClick}
        disabled={disabled}
        aria-label={isListening ? 'Stop listening' : 'Start listening'}
        aria-pressed={isListening}
        className="relative z-10 rounded-full flex items-center justify-center transition-transform duration-200 active:scale-95 disabled:cursor-not-allowed disabled:opacity-40"
        style={{
          width: 72,
          height: 72,
          background: isListening
            ? 'linear-gradient(160deg, var(--clay), #8f331f)'
            : 'linear-gradient(160deg, var(--turmeric), var(--turmeric-deep))',
          boxShadow: isListening
            ? '0 10px 26px -8px rgba(180, 67, 42, 0.55)'
            : '0 10px 26px -8px rgba(184, 117, 3, 0.55)',
        }}
      >
        {isListening ? (
          <svg width="26" height="26" viewBox="0 0 24 24" fill="none">
            <rect x="6" y="6" width="12" height="12" rx="2.5" fill="white" />
          </svg>
        ) : (
          <svg width="26" height="26" viewBox="0 0 24 24" fill="none">
            <path
              d="M12 15a3 3 0 0 0 3-3V6a3 3 0 0 0-6 0v6a3 3 0 0 0 3 3Z"
              fill="white"
            />
            <path
              d="M19 11a1 1 0 0 0-2 0 5 5 0 0 1-10 0 1 1 0 0 0-2 0 7 7 0 0 0 6 6.92V20H9a1 1 0 0 0 0 2h6a1 1 0 0 0 0-2h-2v-2.08A7 7 0 0 0 19 11Z"
              fill="white"
            />
          </svg>
        )}
      </button>
    </div>
  );
}