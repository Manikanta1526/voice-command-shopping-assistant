import { useState, useEffect, useCallback } from 'react';
import { useSpeechRecognition } from './hooks/useSpeechRecognition';
import * as api from './api/client';
import MicButton from './components/MicButton';
import ShoppingList from './components/ShoppingList';
import Suggestions from './components/Suggestions';
import ProductResults from './components/ProductResults';
import Toast from './components/Toast';
import './App.css';

const LANGUAGES = [
  { code: 'en', label: 'English' },
  { code: 'hi', label: 'हिन्दी' },
  { code: 'te', label: 'తెలుగు' },
];

export default function App() {
  const [language, setLanguage] = useState('en');
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [processing, setProcessing] = useState(false);
  const [toast, setToast] = useState({ message: '', type: 'info' });
  const [smart, setSmart] = useState([]);
  const [seasonal, setSeasonal] = useState(null);
  const [searchResults, setSearchResults] = useState(null);

  const { isListening, transcript, interim, error: speechError, supported, start, stop, setTranscript } =
    useSpeechRecognition(language);

  const showToast = (message, type = 'info') => {
    setToast({ message, type });
    setTimeout(() => setToast({ message: '', type: 'info' }), 3500);
  };

  const loadItems = useCallback(async () => {
    try {
      const data = await api.getItems();
      setItems(data);
    } catch (e) {
      showToast('Failed to load list. Is backend running?', 'error');
    } finally {
      setLoading(false);
    }
  }, []);

  const loadSuggestions = useCallback(async () => {
    try {
      const [s, sea] = await Promise.all([api.getSuggestions(), api.getSeasonal()]);
      setSmart(s);
      setSeasonal(sea);
    } catch (_) {}
  }, []);

  useEffect(() => {
    loadItems();
    loadSuggestions();
  }, [loadItems, loadSuggestions]);

  // Process final transcript
  useEffect(() => {
    if (!transcript || processing) return;
    const text = transcript.trim();
    if (!text) return;

    (async () => {
      setProcessing(true);
      try {
        const res = await api.processCommand(text, language);
        showToast(res.message, res.success ? 'success' : 'error');
        if (res.products && res.products.length > 0) {
          setSearchResults(res.products);
        }
        await loadItems();
        await loadSuggestions();
      } catch (e) {
        showToast('Could not process command. Check backend.', 'error');
      } finally {
        setProcessing(false);
        setTranscript('');
      }
    })();
  }, [transcript, language, processing, loadItems, loadSuggestions, setTranscript]);

  useEffect(() => {
    if (speechError) showToast(speechError, 'error');
  }, [speechError]);

  const handleMic = () => {
    if (isListening) stop();
    else start();
  };

  const handleToggle = async (item) => {
    try {
      await api.updateItem(item.id, { purchased: !item.purchased });
      await loadItems();
      await loadSuggestions();
      showToast(item.purchased ? 'Marked as not purchased' : 'Marked as purchased', 'success');
    } catch {
      showToast('Update failed', 'error');
    }
  };

  const handleDelete = async (id) => {
    try {
      await api.deleteItem(id);
      await loadItems();
      showToast('Item removed', 'success');
    } catch {
      showToast('Delete failed', 'error');
    }
  };

  const handleUpdateQty = async (item, qty) => {
    try {
      await api.updateItem(item.id, { quantity: qty });
      await loadItems();
    } catch {
      showToast('Update failed', 'error');
    }
  };

  const handleAddSuggestion = async (name) => {
    try {
      await api.createItem({ name, quantity: 1 });
      await loadItems();
      await loadSuggestions();
      showToast(`Added ${name}`, 'success');
    } catch {
      showToast('Could not add item', 'error');
    }
  };

  return (
    <div className="min-h-screen" style={{ background: 'var(--ivory)' }}>
      {/* Header */}
      <header
        className="sticky top-0 z-30 backdrop-blur"
        style={{ background: 'rgba(255, 251, 242, 0.85)', borderBottom: '1px solid var(--border)' }}
      >
        <div className="max-w-lg mx-auto px-5 py-4 flex items-center justify-between">
          <div>
            <h1 className="font-display app-header-underline text-2xl font-semibold tracking-tight" style={{ color: 'var(--ink)' }}>
              Voice Shop
            </h1>
            <p className="text-xs mt-1" style={{ color: 'var(--ink-soft)' }}>Speak it, and it's on the list</p>
          </div>
          <select
            value={language}
            onChange={e => setLanguage(e.target.value)}
            className="text-sm rounded-full px-3 py-2 font-medium focus:outline-none"
            style={{
              border: '1.5px solid var(--border)',
              background: 'var(--card)',
              color: 'var(--ink)',
            }}
          >
            {LANGUAGES.map(l => (
              <option key={l.code} value={l.code}>{l.label}</option>
            ))}
          </select>
        </div>
      </header>

      <main className="max-w-lg mx-auto px-5 pb-36 pt-5 space-y-8">
        {/* Live transcript */}
        <div className="min-h-[52px] flex items-center justify-center">
          {(isListening || interim || processing) && (
            <div
              className="w-full text-center px-4 py-3 rounded-2xl fade-in"
              style={{ background: 'var(--card)', border: '1px solid var(--border)', boxShadow: 'var(--shadow-warm)' }}
            >
              {processing ? (
                <p className="text-sm font-medium" style={{ color: 'var(--turmeric-deep)' }}>Processing…</p>
              ) : (
                <p className="text-sm" style={{ color: 'var(--ink)' }}>
                  {interim || (isListening ? 'Listening…' : '')}
                  {isListening && (
                    <span
                      className="inline-block w-1.5 h-4 ml-1 align-middle rounded-sm"
                      style={{ background: 'var(--clay)', animation: 'pulse-ring 1.2s ease-in-out infinite' }}
                    />
                  )}
                </p>
              )}
            </div>
          )}
        </div>

        {!supported && (
          <div
            className="p-3 rounded-2xl text-sm"
            style={{ background: 'var(--clay-pale)', color: '#7A2E1B', border: '1px solid #E3B7A6' }}
          >
            Speech recognition is not supported in this browser. Use Chrome or Edge.
          </div>
        )}

        {/* Shopping list */}
        <section>
          <h2 className="font-display text-sm font-semibold uppercase tracking-widest mb-3" style={{ color: 'var(--turmeric-deep)' }}>
            Shopping List
          </h2>
          <ShoppingList
            items={items}
            loading={loading}
            onToggle={handleToggle}
            onDelete={handleDelete}
            onUpdateQty={handleUpdateQty}
          />
        </section>

        {/* Suggestions */}
        <section>
          <Suggestions smart={smart} seasonal={seasonal} onAdd={handleAddSuggestion} />
        </section>

        {/* Quick tips */}
        <section className="text-center text-xs pt-2 space-y-1" style={{ color: 'var(--ink-soft)' }}>
          <p>Try: "Add 2 bottles of water" · "Remove milk"</p>
          <p>"Find toothpaste under 200" · "Change milk quantity to 3"</p>
        </section>
      </main>

      {/* Fixed mic bar */}
      <div
        className="fixed bottom-0 left-0 right-0 z-40 py-5"
        style={{ background: 'rgba(255, 251, 242, 0.92)', borderTop: '1px solid var(--border)', backdropFilter: 'blur(8px)' }}
      >
        <div className="flex justify-center">
          <MicButton
            isListening={isListening}
            onClick={handleMic}
            disabled={!supported || processing}
          />
        </div>
        <p className="text-center text-xs mt-2 font-medium" style={{ color: 'var(--ink-soft)' }}>
          {isListening ? 'Tap to stop' : 'Tap to speak'}
        </p>
      </div>

      <ProductResults products={searchResults} onClose={() => setSearchResults(null)} />
      <Toast message={toast.message} type={toast.type} onClose={() => setToast({ message: '', type: 'info' })} />
    </div>
  );
}