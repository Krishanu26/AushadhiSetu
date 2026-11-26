import { useCallback, useEffect, useMemo, useState, type FormEvent } from 'react';
import {
  Activity as ActivityIcon, ArrowDownLeft, ArrowRight, ArrowUpRight, Bell,
  Boxes, Check, CheckCircle2, Clock3, FileClock, HeartPulse, LayoutDashboard,
  LogOut, MapPin, Menu, Package, Plus, RefreshCw, Search, ShieldCheck, ShoppingBag,
  Sparkles, Stethoscope, Users, X, AlertTriangle, Pill,
} from 'lucide-react';
import { api, clearToken, getToken, setToken } from './api';
import type { Activity, DashboardSummary, InventoryItem, Medicine, Reservation, ReservationStatus, Role, User } from './types';

type Page = 'overview' | 'discover' | 'reservations' | 'inventory' | 'workqueue' | 'activity';

function formatDate(value: string) {
  return new Intl.DateTimeFormat('en-IN', { day: '2-digit', month: 'short', year: 'numeric' }).format(new Date(value));
}
function formatDateTime(value: string) {
  return new Intl.DateTimeFormat('en-IN', { day: '2-digit', month: 'short', hour: '2-digit', minute: '2-digit' }).format(new Date(value));
}
function money(value: number) { return new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 2 }).format(value); }
function titleCase(value: string) { return value.toLowerCase().replaceAll('_', ' ').replace(/\b\w/g, (c) => c.toUpperCase()); }

export default function App() {
  const [user, setUser] = useState<User | null>(null);
  const [booting, setBooting] = useState(true);
  const [page, setPage] = useState<Page>('overview');
  const [mobileNav, setMobileNav] = useState(false);
  const [refreshKey, setRefreshKey] = useState(0);
  const [toast, setToast] = useState<{ kind: 'success' | 'error'; message: string } | null>(null);

  useEffect(() => {
    let live = true;
    if (!getToken()) { setBooting(false); return; }
    api.me().then((value) => { if (live) setUser(value); })
      .catch(() => { clearToken(); if (live) setUser(null); })
      .finally(() => { if (live) setBooting(false); });
    return () => { live = false; };
  }, []);

  const notify = useCallback((message: string, kind: 'success' | 'error' = 'success') => {
    setToast({ message, kind });
    window.setTimeout(() => setToast(null), 4200);
  }, []);

  const signIn = (auth: { token: string; user: User }) => {
    setToken(auth.token); setUser(auth.user); setPage('overview');
  };
  const signOut = () => { clearToken(); setUser(null); setPage('overview'); };

  if (booting) return <div className="boot-screen"><div className="brand-mark"><HeartPulse size={24}/></div><div className="loader-line"/><span>Preparing your workspace</span></div>;
  if (!user) return <AuthScreen onSuccess={signIn} notify={notify}/>;

  const navItems: { id: Page; label: string; icon: typeof LayoutDashboard }[] = [
    { id: 'overview', label: 'Overview', icon: LayoutDashboard },
    ...(user.role === 'PATIENT' ? [
      { id: 'discover' as Page, label: 'Find medicines', icon: Search },
      { id: 'reservations' as Page, label: 'My reservations', icon: ShoppingBag },
    ] : []),
    ...(user.role === 'PHARMACY' ? [
      { id: 'inventory' as Page, label: 'Inventory', icon: Boxes },
      { id: 'workqueue' as Page, label: 'Reservation queue', icon: Package },
    ] : []),
    ...(user.role === 'ADMIN' ? [{ id: 'activity' as Page, label: 'System activity', icon: ActivityIcon }] : []),
  ];

  return (
    <div className="app-shell">
      <aside className={`sidebar ${mobileNav ? 'sidebar-open' : ''}`}>
        <div className="sidebar-brand">
          <div className="brand-mark"><HeartPulse size={22}/></div>
          <div><div className="brand-name">Aushadhi<span>Setu</span></div><div className="brand-caption">MEDICINE ACCESS NETWORK</div></div>
          <button className="icon-button mobile-close" onClick={() => setMobileNav(false)} aria-label="Close menu"><X size={18}/></button>
        </div>
        <div className="workspace-label">WORKSPACE</div>
        <div className="nav-list">
          {navItems.map((item) => {
            const Icon = item.icon;
            return <button key={item.id} className={`nav-item ${page === item.id ? 'active' : ''}`} onClick={() => { setPage(item.id); setMobileNav(false); }}>
              <Icon size={18}/><span>{item.label}</span>{item.id === 'workqueue' && <span className="nav-dot"/>}
            </button>;
          })}
        </div>
        <div className="sidebar-bottom">
          <div className="help-card"><div className="help-icon"><ShieldCheck size={17}/></div><div><strong>Built for trust</strong><p>Stock updates are timestamped and reservations are traceable.</p></div></div>
          <div className="profile-row">
            <div className="avatar">{user.name.split(' ').map((part) => part[0]).slice(0, 2).join('').toUpperCase()}</div>
            <div className="profile-meta"><strong>{user.name}</strong><span>{titleCase(user.role)} account</span></div>
            <button className="icon-button logout-button" onClick={signOut} aria-label="Sign out" title="Sign out"><LogOut size={17}/></button>
          </div>
        </div>
      </aside>
      {mobileNav && <button className="mobile-scrim" onClick={() => setMobileNav(false)} aria-label="Close navigation"/>}
      <main className="main-area">
        <header className="topbar">
          <div className="topbar-left"><button className="icon-button mobile-menu" onClick={() => setMobileNav(true)} aria-label="Open menu"><Menu size={20}/></button><div className="breadcrumb">Workspace <span>/</span> <strong>{navItems.find((item) => item.id === page)?.label ?? 'Overview'}</strong></div></div>
          <div className="topbar-right"><span className="environment-pill"><span/> DEMO ENVIRONMENT</span><button className="icon-button" onClick={() => setRefreshKey((x) => x + 1)} title="Refresh data" aria-label="Refresh data"><RefreshCw size={17}/></button><div className="topbar-avatar">{user.name.charAt(0).toUpperCase()}</div></div>
        </header>
        <div className="page-wrap">
          {page === 'overview' && <Overview user={user} refreshKey={refreshKey} onNavigate={setPage} notify={notify}/>}
          {page === 'discover' && user.role === 'PATIENT' && <Discover notify={notify} onChanged={() => setRefreshKey((x) => x + 1)}/>}
          {page === 'reservations' && user.role === 'PATIENT' && <PatientReservations refreshKey={refreshKey} notify={notify} onChanged={() => setRefreshKey((x) => x + 1)}/>}
          {page === 'inventory' && user.role === 'PHARMACY' && <Inventory notify={notify} refreshKey={refreshKey}/>}
          {page === 'workqueue' && user.role === 'PHARMACY' && <WorkQueue notify={notify} refreshKey={refreshKey}/>}
          {page === 'activity' && user.role === 'ADMIN' && <ActivityPage refreshKey={refreshKey}/>}
        </div>
        <footer className="app-footer"><span>© 2026 AushadhiSetu</span><span>Illustrative demo data · Not a pharmacy or medical advice service</span><span className="footer-status"><span/> API-connected workspace</span></footer>
      </main>
      {toast && <div className={`toast toast-${toast.kind}`}><span>{toast.kind === 'success' ? <CheckCircle2 size={18}/> : <AlertTriangle size={18}/>}</span>{toast.message}<button onClick={() => setToast(null)} aria-label="Dismiss"><X size={16}/></button></div>}
    </div>
  );
}

function AuthScreen({ onSuccess, notify }: { onSuccess: (auth: { token: string; user: User }) => void; notify: (message: string, kind?: 'success' | 'error') => void }) {
  const [mode, setMode] = useState<'login' | 'register'>('login');
  const [name, setName] = useState('');
  const [email, setEmail] = useState('patient@aushadhi.in');
  const [password, setPassword] = useState('Patient@123');
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const submit = async (event: FormEvent) => {
    event.preventDefault(); setBusy(true); setError('');
    try {
      const result = mode === 'login' ? await api.login(email, password) : await api.register(name, email, password);
      onSuccess(result); notify(mode === 'login' ? 'Welcome back. Your workspace is ready.' : 'Your patient account has been created.');
    } catch (e) { setError(e instanceof Error ? e.message : 'Unable to sign in'); }
    finally { setBusy(false); }
  };
  const selectDemo = (role: Role) => {
    setMode('login'); setPassword(role === 'PATIENT' ? 'Patient@123' : role === 'PHARMACY' ? 'Pharmacy@123' : 'Admin@123');
    setEmail(role === 'PATIENT' ? 'patient@aushadhi.in' : role === 'PHARMACY' ? 'pharmacy@aushadhi.in' : 'admin@aushadhi.in');
  };
  return <div className="auth-layout">
    <section className="auth-showcase">
      <div className="auth-brand"><div className="brand-mark"><HeartPulse size={22}/></div><span>Aushadhi<strong>Setu</strong></span></div>
      <div className="showcase-content"><div className="eyebrow"><Sparkles size={14}/> CONNECTING LOCAL HEALTHCARE</div><h1>Medicine access,<br/><em>made simpler.</em></h1><p>A connected network that helps people find pharmacy-confirmed stock while giving independent pharmacies better inventory visibility.</p>
        <div className="showcase-points"><div><span className="point-icon"><MapPin size={17}/></span><span><b>Find local stock</b><small>Search by medicine and city</small></span></div><div><span className="point-icon"><Package size={17}/></span><span><b>Know what is available</b><small>View the last stock update</small></span></div><div><span className="point-icon"><ShieldCheck size={17}/></span><span><b>Track every reservation</b><small>Transparent status history</small></span></div></div>
      </div>
      <div className="showcase-foot"><span>DESIGNED FOR INDIA</span><span>DEMO DATA · SILIGURI, WEST BENGAL</span></div>
      <div className="decor-circle circle-one"/><div className="decor-circle circle-two"/>
    </section>
    <section className="auth-panel"><div className="auth-form-wrap"><div className="mobile-auth-brand"><div className="brand-mark"><HeartPulse size={20}/></div><span>Aushadhi<strong>Setu</strong></span></div>
      <div className="auth-heading"><span className="section-kicker">YOUR WORKSPACE</span><h2>{mode === 'login' ? 'Welcome back' : 'Create your account'}</h2><p>{mode === 'login' ? 'Sign in to continue to AushadhiSetu.' : 'Create a patient account to search and reserve stock.'}</p></div>
      <form className="auth-form" onSubmit={submit}>
        {mode === 'register' && <label>Full name<input value={name} onChange={(e) => setName(e.target.value)} placeholder="Enter your name" required maxLength={100}/></label>}
        <label>Email address<input type="email" value={email} onChange={(e) => setEmail(e.target.value)} placeholder="you@example.com" required autoComplete="email"/></label>
        <label>Password<input type="password" value={password} onChange={(e) => setPassword(e.target.value)} placeholder="At least 8 characters" required minLength={8} autoComplete={mode === 'login' ? 'current-password' : 'new-password'}/></label>
        {error && <div className="inline-error"><AlertTriangle size={16}/>{error}</div>}
        <button className="primary-button auth-submit" disabled={busy}>{busy ? 'Please wait…' : mode === 'login' ? 'Sign in to workspace' : 'Create patient account'}<ArrowRight size={17}/></button>
      </form>
      <div className="auth-switch">{mode === 'login' ? <>New to AushadhiSetu? <button onClick={() => { setMode('register'); setError(''); }}>Create an account</button></> : <>Already registered? <button onClick={() => { setMode('login'); setError(''); }}>Sign in</button></>}</div>
      <div className="demo-access"><div className="demo-head"><span>DEMO ACCESS</span><span className="demo-badge">SAMPLE ACCOUNTS</span></div><p>Explore the connected experience with seeded demo accounts.</p><div className="demo-users">
        <button onClick={() => selectDemo('PATIENT')}><span className="demo-role-icon patient-icon"><Users size={15}/></span><span><b>Patient</b><small>patient@aushadhi.in</small></span><ArrowRight size={14}/></button>
        <button onClick={() => selectDemo('PHARMACY')}><span className="demo-role-icon pharmacy-icon"><Stethoscope size={15}/></span><span><b>Pharmacy</b><small>pharmacy@aushadhi.in</small></span><ArrowRight size={14}/></button>
        <button onClick={() => selectDemo('ADMIN')}><span className="demo-role-icon admin-icon"><ShieldCheck size={15}/></span><span><b>Administrator</b><small>admin@aushadhi.in</small></span><ArrowRight size={14}/></button>
      </div></div>
      <div className="auth-legal">By continuing, you agree to use this demonstration responsibly. Never enter real patient or prescription information.</div>
    </div></section>
  </div>;
}

function Overview({ user, refreshKey, onNavigate, notify }: { user: User; refreshKey: number; onNavigate: (page: Page) => void; notify: (message: string, kind?: 'success' | 'error') => void }) {
  const [summary, setSummary] = useState<DashboardSummary | null>(null);
  const [activity, setActivity] = useState<Activity[]>([]);
  const [loading, setLoading] = useState(true);
  useEffect(() => {
    let live = true; setLoading(true);
    Promise.all([api.dashboard(), user.role !== 'PATIENT' ? api.activity() : Promise.resolve([] as Activity[])])
      .then(([stats, events]) => { if (live) { setSummary(stats); setActivity(events); } })
      .catch((e) => { if (live) notify(e instanceof Error ? e.message : 'Could not load dashboard', 'error'); })
      .finally(() => { if (live) setLoading(false); });
    return () => { live = false; };
  }, [refreshKey, user.role, notify]);

  const cards = useMemo(() => {
    if (!summary) return [];
    if (user.role === 'PATIENT') return [
      { label: 'My reservations', value: summary.primaryCount, icon: ShoppingBag, tone: 'green', hint: 'All time' },
      { label: 'Active requests', value: summary.secondaryCount, icon: Clock3, tone: 'blue', hint: 'Awaiting pickup or confirmation' },
      { label: 'Collected', value: summary.tertiaryCount, icon: CheckCircle2, tone: 'violet', hint: 'Successfully fulfilled' },
    ];
    if (user.role === 'PHARMACY') return [
      { label: 'Medicine batches', value: summary.primaryCount, icon: Package, tone: 'green', hint: 'Across your inventory' },
      { label: 'Pending requests', value: summary.secondaryCount, icon: Clock3, tone: 'blue', hint: 'Needs your attention' },
      { label: 'Ready for pickup', value: summary.tertiaryCount, icon: CheckCircle2, tone: 'violet', hint: 'Awaiting collection' },
      { label: 'Stock units', value: summary.stockUnits, icon: Boxes, tone: 'amber', hint: 'Available across batches' },
    ];
    return [
      { label: 'Pending reservations', value: summary.primaryCount, icon: Clock3, tone: 'blue', hint: 'Across the network' },
      { label: 'Fulfilled reservations', value: summary.secondaryCount, icon: CheckCircle2, tone: 'green', hint: 'Completed transactions' },
      { label: 'Stock units', value: summary.stockUnits, icon: Boxes, tone: 'violet', hint: 'In participating demo pharmacies' },
      { label: 'Active pharmacies', value: summary.activePharmacies, icon: Stethoscope, tone: 'amber', hint: `${summary.registeredPatients} registered patients` },
    ];
  }, [summary, user.role]);

  return <div className="page-content">
    <div className="page-heading-row"><div><div className="section-kicker">{new Intl.DateTimeFormat('en-IN', { weekday: 'long', day: 'numeric', month: 'long' }).format(new Date())}</div><h1>{user.role === 'PATIENT' ? `Good day, ${user.name.split(' ')[0]}` : user.role === 'PHARMACY' ? 'Pharmacy overview' : 'Network overview'}</h1><p>{user.role === 'PATIENT' ? 'Find medicines in your city and keep your reservations in one place.' : user.role === 'PHARMACY' ? 'Keep your inventory accurate and stay on top of patient requests.' : 'A live operational view of the AushadhiSetu demonstration network.'}</p></div>
      <button className="secondary-button" onClick={() => onNavigate(user.role === 'PATIENT' ? 'discover' : user.role === 'PHARMACY' ? 'inventory' : 'activity')}>{user.role === 'PATIENT' ? <><Search size={16}/> Find medicine</> : user.role === 'PHARMACY' ? <><Plus size={16}/> Manage stock</> : <><ActivityIcon size={16}/> View activity</>}</button></div>
    {loading && !summary ? <div className="loading-card"><div className="loader-line"/>Loading your data…</div> : <>
      <div className={`stats-grid ${cards.length === 3 ? 'three-stats' : ''}`}>{cards.map((card) => { const Icon = card.icon; return <div className="stat-card" key={card.label}><div className="stat-top"><span>{card.label}</span><span className={`stat-icon ${card.tone}`}><Icon size={18}/></span></div><div className="stat-value">{card.value.toLocaleString('en-IN')}</div><div className="stat-hint">{card.hint}</div></div>; })}</div>
      {user.role === 'PATIENT' ? <div className="content-grid patient-grid"><div className="panel discover-panel"><div className="panel-heading"><div><span className="section-kicker">GET STARTED</span><h3>Find what you need</h3><p>Search medicine stock shared by participating pharmacies.</p></div><span className="panel-icon mint"><Search size={19}/></span></div><div className="search-preview"><div className="search-preview-icon"><Pill size={18}/></div><div><b>Search medicine availability</b><small>Try a name, brand, or strength</small></div><button className="primary-button small-button" onClick={() => onNavigate('discover')}>Search <ArrowRight size={15}/></button></div><div className="disclaimer-strip"><ShieldCheck size={16}/><span>Stock is indicative and based on the pharmacy's last update. Confirm availability before travelling.</span></div></div>
        <div className="panel side-panel"><div className="panel-heading"><div><span className="section-kicker">YOUR ACTIVITY</span><h3>Reservation tracking</h3></div><span className="panel-icon blue"><FileClock size={19}/></span></div><p className="panel-copy">Follow each request from pharmacy confirmation through collection.</p><button className="text-button" onClick={() => onNavigate('reservations')}>Open my reservations <ArrowRight size={15}/></button></div></div>
      : <div className="content-grid"><div className="panel"><div className="panel-heading"><div><span className="section-kicker">INVENTORY HEALTH</span><h3>Stock attention</h3><p>Items that may need review</p></div><span className="panel-icon amber"><AlertTriangle size={19}/></span></div><div className="attention-list"><div className="attention-row"><span className="attention-indicator warning"/><div><b>Low stock batches</b><small>10 units or fewer remaining</small></div><strong>{summary?.lowStockBatches ?? 0}</strong></div><div className="attention-row"><span className="attention-indicator danger"/><div><b>Expiring soon</b><small>Expiry within the next 90 days</small></div><strong>{summary?.expiringBatches ?? 0}</strong></div></div><button className="text-button" onClick={() => onNavigate(user.role === 'PHARMACY' ? 'inventory' : 'activity')}>{user.role === 'PHARMACY' ? 'Review inventory' : 'Review activity'} <ArrowRight size={15}/></button></div>
        <div className="panel"><div className="panel-heading"><div><span className="section-kicker">RECENT UPDATES</span><h3>Latest stock activity</h3></div><span className="panel-icon violet"><ActivityIcon size={19}/></span></div><div className="mini-activity">{activity.slice(0, 4).map((item) => <div className="mini-activity-row" key={item.id}><span className={`movement-dot ${item.quantityDelta >= 0 ? 'positive' : 'negative'}`}>{item.quantityDelta >= 0 ? <ArrowDownLeft size={13}/> : <ArrowUpRight size={13}/>}</span><div><b>{item.medicineName}</b><small>{item.pharmacyName} · {titleCase(item.type)}</small></div><strong className={item.quantityDelta >= 0 ? 'text-positive' : 'text-negative'}>{item.quantityDelta > 0 ? '+' : ''}{item.quantityDelta}</strong></div>)}{activity.length === 0 && <div className="empty-inline">No stock activity recorded yet.</div>}</div><button className="text-button" onClick={() => onNavigate(user.role === 'PHARMACY' ? 'inventory' : 'activity')}>View details <ArrowRight size={15}/></button></div></div>}
    </>}
  </div>;
}

function Discover({ notify, onChanged }: { notify: (message: string, kind?: 'success' | 'error') => void; onChanged: () => void }) {
  const [query, setQuery] = useState('');
  const [city, setCity] = useState('Siliguri');
  const [results, setResults] = useState<InventoryItem[]>([]);
  const [loading, setLoading] = useState(false);
  const [searched, setSearched] = useState(false);
  const [quantities, setQuantities] = useState<Record<string, number>>({});
  const [reserving, setReserving] = useState<string | null>(null);
  const runSearch = async (event?: FormEvent) => {
    event?.preventDefault(); setLoading(true); setSearched(true);
    try { setResults(await api.searchAvailability(query, city)); }
    catch (e) { notify(e instanceof Error ? e.message : 'Search failed', 'error'); }
    finally { setLoading(false); }
  };
  useEffect(() => { void runSearch(); /* initial search */ }, []);
  const reserve = async (item: InventoryItem) => {
    if (item.prescriptionRequired) { notify('Prescription-only items cannot be reserved in this demo. Please contact a licensed pharmacist.', 'error'); return; }
    const quantity = quantities[item.batchId] ?? 1;
    if (quantity < 1 || quantity > 20 || quantity > item.quantity) { notify('Choose a quantity within the available stock (maximum 20).', 'error'); return; }
    setReserving(item.batchId);
    try { await api.createReservation(item.batchId, quantity, 'Created from medicine search'); notify('Reservation submitted. Stock has been held for this request.'); await runSearch(); onChanged(); }
    catch (e) { notify(e instanceof Error ? e.message : 'Could not create reservation', 'error'); }
    finally { setReserving(null); }
  };
  return <div className="page-content"><div className="page-heading-row"><div><div className="section-kicker">PATIENT SERVICES</div><h1>Find medicines</h1><p>Search current stock reported by participating pharmacies.</p></div><div className="privacy-pill"><ShieldCheck size={15}/> Privacy-conscious search</div></div>
    <form className="search-toolbar" onSubmit={runSearch}><label className="search-input-wrap"><Search size={19}/><input value={query} onChange={(e) => setQuery(e.target.value)} placeholder="Search medicine, brand or strength…"/><kbd>ENTER</kbd></label><label className="city-input-wrap"><MapPin size={17}/><input value={city} onChange={(e) => setCity(e.target.value)} placeholder="City or pincode"/></label><button className="primary-button" disabled={loading}>{loading ? 'Searching…' : 'Search stock'} <ArrowRight size={16}/></button></form>
    <div className="results-toolbar"><div><b>{loading ? 'Searching inventory…' : `${results.length} stock ${results.length === 1 ? 'record' : 'records'} found`}</b><span> Sorted by medicine name · {city || 'All locations'}</span></div><button className="icon-text-button" onClick={() => void runSearch()}><RefreshCw size={15}/> Refresh availability</button></div>
    {loading ? <div className="loading-card"><div className="loader-line"/>Checking pharmacy inventory…</div> : results.length > 0 ? <div className="medicine-results">{results.map((item) => <div className="medicine-card" key={item.batchId}>
      <div className="medicine-card-top"><div className="medicine-symbol"><Pill size={21}/></div><div className="medicine-main"><div className="medicine-title-line"><h3>{item.medicineName}</h3>{item.prescriptionRequired && <span className="rx-pill">Prescription required</span>}</div><p>{item.brand} · {item.strength} · {item.dosageForm}</p></div><div className="price-block"><strong>{money(item.mrp)}</strong><small>Listed MRP / unit</small></div></div>
      <div className="pharmacy-info"><div className="pharmacy-pin"><MapPin size={16}/></div><div className="pharmacy-details"><b>{item.pharmacyName}</b><span>{item.address}, {item.city} · {item.pincode}</span></div><div className="stock-status"><span className="stock-dot"/> {item.quantity} available</div></div>
      <div className="medicine-card-bottom"><div className="batch-meta"><span>Batch {item.batchNumber}</span><span>Expiry {formatDate(item.expiryDate)}</span><span>Updated {formatDateTime(item.updatedAt)}</span></div><div className="reserve-controls"><select value={quantities[item.batchId] ?? 1} onChange={(e) => setQuantities((old) => ({ ...old, [item.batchId]: Number(e.target.value) }))} aria-label={`Quantity for ${item.medicineName}`}>{Array.from({ length: Math.min(item.quantity, 10) }, (_, index) => index + 1).map((n) => <option key={n} value={n}>{n}</option>)}</select><button className="primary-button small-button" disabled={reserving === item.batchId || item.quantity < 1 || item.prescriptionRequired} title={item.prescriptionRequired ? 'Prescription-only reservations are disabled in this demo' : 'Reserve this batch'} onClick={() => void reserve(item)}>{reserving === item.batchId ? 'Reserving…' : item.prescriptionRequired ? 'Contact pharmacy' : 'Reserve'} <ArrowRight size={15}/></button></div></div>
    </div>)}</div> : <div className="empty-state"><div className="empty-icon"><Search size={25}/></div><h3>{searched ? 'No matching stock found' : 'Search medicine availability'}</h3><p>Try another medicine name or a nearby city. Pharmacy stock can change, so check again before travelling.</p><button className="secondary-button" onClick={() => { setQuery(''); setCity('Siliguri'); void runSearch(); }}>Show Siliguri sample stock</button></div>}
    <div className="notice-card"><AlertTriangle size={17}/><p><b>Important:</b> This application demonstrates inventory visibility only. It does not provide medical advice, verify prescriptions, or guarantee stock at the time of visit. Confirm directly with the pharmacy and follow your prescriber's advice.</p></div>
  </div>;
}

function PatientReservations({ refreshKey, notify, onChanged }: { refreshKey: number; notify: (message: string, kind?: 'success' | 'error') => void; onChanged: () => void }) {
  const [items, setItems] = useState<Reservation[]>([]);
  const [loading, setLoading] = useState(true);
  const load = useCallback(async () => { setLoading(true); try { setItems(await api.myReservations()); } catch (e) { notify(e instanceof Error ? e.message : 'Could not load reservations', 'error'); } finally { setLoading(false); } }, [notify]);
  useEffect(() => { void load(); }, [load, refreshKey]);
  const cancel = async (item: Reservation) => {
    try { await api.updateReservation(item.id, 'CANCELLED'); notify('Reservation cancelled. The held quantity was returned to inventory.'); await load(); onChanged(); }
    catch (e) { notify(e instanceof Error ? e.message : 'Could not cancel reservation', 'error'); }
  };
  return <div className="page-content"><div className="page-heading-row"><div><div className="section-kicker">PATIENT SERVICES</div><h1>My reservations</h1><p>Track your medicine requests and pickup progress.</p></div><div className="privacy-pill"><FileClock size={15}/> Personal history</div></div>
    <div className="panel table-panel"><div className="table-panel-head"><div><h3>Reservation history</h3><p>Your requests across participating pharmacies</p></div><button className="icon-text-button" onClick={() => void load()}><RefreshCw size={15}/> Refresh</button></div>
      {loading ? <div className="loading-card"><div className="loader-line"/>Loading reservations…</div> : items.length ? <div className="table-scroll"><table><thead><tr><th>Medicine</th><th>Pharmacy</th><th>Quantity</th><th>Created</th><th>Status</th><th/></tr></thead><tbody>{items.map((item) => <tr key={item.id}><td><div className="table-primary">{item.medicineName}</div><div className="table-secondary">{item.strength} · #{item.id}</div></td><td>{item.pharmacyName}</td><td>{item.quantity}</td><td>{formatDate(item.createdAt)}</td><td><StatusBadge status={item.status}/></td><td>{['PENDING', 'CONFIRMED'].includes(item.status) && <button className="table-action danger-action" onClick={() => void cancel(item)}>Cancel</button>}</td></tr>)}</tbody></table></div> : <div className="empty-state compact-empty"><div className="empty-icon"><ShoppingBag size={24}/></div><h3>No reservations yet</h3><p>Find a medicine and reserve a quantity to see its progress here.</p></div>}
    </div><div className="notice-card"><Clock3 size={17}/><p>Reservations hold stock in the demo inventory. A pharmacy must confirm the request before pickup; call the pharmacy to verify details before travelling.</p></div>
  </div>;
}

function Inventory({ notify, refreshKey }: { notify: (message: string, kind?: 'success' | 'error') => void; refreshKey: number }) {
  const [items, setItems] = useState<InventoryItem[]>([]);
  const [medicines, setMedicines] = useState<Medicine[]>([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [medicineId, setMedicineId] = useState('');
  const [batchNumber, setBatchNumber] = useState('');
  const [expiryDate, setExpiryDate] = useState('2027-12-31');
  const [quantity, setQuantity] = useState('20');
  const [mrp, setMrp] = useState('35.00');
  const [saving, setSaving] = useState(false);
  const load = useCallback(async () => { setLoading(true); try { const [stock, catalogue] = await Promise.all([api.inventory(), api.medicines()]); setItems(stock); setMedicines(catalogue); if (!medicineId && catalogue[0]) setMedicineId(String(catalogue[0].id)); } catch (e) { notify(e instanceof Error ? e.message : 'Could not load inventory', 'error'); } finally { setLoading(false); } }, [notify, medicineId]);
  useEffect(() => { void load(); }, [load, refreshKey]);
  const addBatch = async (event: FormEvent) => {
    event.preventDefault(); setSaving(true);
    try { await api.addBatch({ medicineId, batchNumber, expiryDate, quantity: Number(quantity), mrp: Number(mrp) }); notify('New medicine batch added and stock movement recorded.'); setShowForm(false); setBatchNumber(''); await load(); }
    catch (e) { notify(e instanceof Error ? e.message : 'Could not add stock', 'error'); }
    finally { setSaving(false); }
  };
  const adjust = async (item: InventoryItem, delta: number) => {
    const note = delta > 0 ? 'Stock count increase' : 'Stock count correction';
    try { await api.adjustStock(item.batchId, delta, note); notify(`Stock updated for ${item.medicineName}.`); await load(); }
    catch (e) { notify(e instanceof Error ? e.message : 'Could not update stock', 'error'); }
  };
  const lowCount = items.filter((item) => item.quantity <= 10).length;
  const expiringCount = items.filter((item) => (new Date(item.expiryDate).getTime() - Date.now()) / 86400000 <= 90).length;
  return <div className="page-content"><div className="page-heading-row"><div><div className="section-kicker">PHARMACY OPERATIONS</div><h1>Inventory management</h1><p>Manage batches, keep counts accurate and monitor expiry dates.</p></div><button className="primary-button" onClick={() => setShowForm((v) => !v)}><Plus size={17}/> Add medicine batch</button></div>
    <div className="inventory-summary"><div><span>Total batches</span><strong>{items.length}</strong></div><div><span>Total units</span><strong>{items.reduce((sum, item) => sum + item.quantity, 0)}</strong></div><div><span>Low stock</span><strong className={lowCount ? 'value-warning' : ''}>{lowCount}</strong></div><div><span>Expiring ≤ 90 days</span><strong className={expiringCount ? 'value-danger' : ''}>{expiringCount}</strong></div></div>
    {showForm && <div className="panel add-batch-panel"><div className="table-panel-head"><div><h3>Add a batch</h3><p>Each batch is tracked separately by number and expiry.</p></div><button className="icon-button" onClick={() => setShowForm(false)} aria-label="Close"><X size={18}/></button></div><form className="batch-form" onSubmit={addBatch}><label>Medicine<select value={medicineId} onChange={(e) => setMedicineId(e.target.value)} required>{medicines.map((med) => <option key={med.id} value={med.id}>{med.name} · {med.strength} ({med.brand})</option>)}</select></label><label>Batch number<input value={batchNumber} onChange={(e) => setBatchNumber(e.target.value)} placeholder="e.g. PH-2026-041" required maxLength={60}/></label><label>Expiry date<input type="date" value={expiryDate} onChange={(e) => setExpiryDate(e.target.value)} required min={new Date().toISOString().slice(0, 10)}/></label><label>Opening quantity<input type="number" min="1" max="100000" value={quantity} onChange={(e) => setQuantity(e.target.value)} required/></label><label>MRP per unit (₹)<input type="number" min="0.01" step="0.01" value={mrp} onChange={(e) => setMrp(e.target.value)} required/></label><div className="form-actions"><button type="button" className="secondary-button" onClick={() => setShowForm(false)}>Cancel</button><button className="primary-button" disabled={saving || !medicines.length}>{saving ? 'Saving…' : 'Save batch'} <Check size={16}/></button></div></form></div>}
    <div className="panel table-panel"><div className="table-panel-head"><div><h3>Batch inventory</h3><p>Batch-level quantity and expiry tracking</p></div><button className="icon-text-button" onClick={() => void load()}><RefreshCw size={15}/> Refresh</button></div>
      {loading ? <div className="loading-card"><div className="loader-line"/>Loading inventory…</div> : items.length ? <div className="table-scroll"><table><thead><tr><th>Medicine</th><th>Batch</th><th>Expiry</th><th>MRP</th><th>Available</th><th>Stock adjustment</th></tr></thead><tbody>{items.map((item) => <tr key={item.batchId}><td><div className="table-primary">{item.medicineName}</div><div className="table-secondary">{item.strength} · {item.dosageForm}</div></td><td>{item.batchNumber}</td><td><span className={new Date(item.expiryDate).getTime() - Date.now() < 90 * 86400000 ? 'expiry-warning' : ''}>{formatDate(item.expiryDate)}</span></td><td>{money(item.mrp)}</td><td><span className={`quantity-pill ${item.quantity <= 10 ? 'quantity-low' : ''}`}>{item.quantity}</span></td><td><div className="adjust-controls"><button onClick={() => void adjust(item, -1)} disabled={item.quantity <= 0} aria-label="Reduce one unit">−</button><button onClick={() => void adjust(item, 1)} aria-label="Add one unit">+</button></div></td></tr>)}</tbody></table></div> : <div className="empty-state compact-empty"><div className="empty-icon"><Boxes size={24}/></div><h3>No inventory batches yet</h3><p>Add your first batch to start tracking pharmacy stock.</p></div>}
    </div><div className="notice-card"><ShieldCheck size={17}/><p>Every stock addition, adjustment and reservation is recorded in the stock movement history. Use this demo with sample data only.</p></div>
  </div>;
}

function WorkQueue({ notify, refreshKey }: { notify: (message: string, kind?: 'success' | 'error') => void; refreshKey: number }) {
  const [items, setItems] = useState<Reservation[]>([]);
  const [loading, setLoading] = useState(true);
  const load = useCallback(async () => { setLoading(true); try { setItems(await api.pharmacyReservations()); } catch (e) { notify(e instanceof Error ? e.message : 'Could not load reservation queue', 'error'); } finally { setLoading(false); } }, [notify]);
  useEffect(() => { void load(); }, [load, refreshKey]);
  const changeStatus = async (item: Reservation, status: ReservationStatus) => {
    try { await api.updateReservation(item.id, status); notify(`Reservation #${item.id} moved to ${titleCase(status)}.`); await load(); }
    catch (e) { notify(e instanceof Error ? e.message : 'Could not update request', 'error'); }
  };
  const active = items.filter((item) => !['FULFILLED', 'CANCELLED'].includes(item.status));
  return <div className="page-content"><div className="page-heading-row"><div><div className="section-kicker">PHARMACY OPERATIONS</div><h1>Reservation queue</h1><p>Review patient requests and update each pickup stage.</p></div><div className="privacy-pill"><Bell size={15}/> {active.length} active requests</div></div>
    <div className="queue-list">{loading ? <div className="loading-card"><div className="loader-line"/>Loading reservation queue…</div> : items.length ? items.map((item) => <div className="queue-card" key={item.id}><div className="queue-top"><div className="queue-number">REQ-{String(item.id).padStart(5, '0')}</div><StatusBadge status={item.status}/></div><div className="queue-main"><div className="queue-medicine"><div className="medicine-symbol"><Pill size={20}/></div><div><h3>{item.medicineName}</h3><p>{item.strength} · Batch {item.batchNumber}</p></div></div><div className="queue-qty"><span>Requested</span><strong>{item.quantity} units</strong></div><div className="queue-price"><span>Listed unit price</span><strong>{money(item.unitPrice)}</strong></div></div><div className="queue-bottom"><div className="queue-patient"><Users size={15}/><span>{item.patientName}</span><i>·</i><span>{formatDateTime(item.createdAt)}</span></div><div className="queue-actions">{item.status === 'PENDING' && <button className="primary-button small-button" onClick={() => void changeStatus(item, 'CONFIRMED')}>Confirm request <Check size={15}/></button>}{item.status === 'CONFIRMED' && <button className="primary-button small-button" onClick={() => void changeStatus(item, 'READY_FOR_PICKUP')}>Mark ready <ArrowRight size={15}/></button>}{item.status === 'READY_FOR_PICKUP' && <button className="secondary-button small-button" onClick={() => void changeStatus(item, 'FULFILLED')}>Mark collected <CheckCircle2 size={15}/></button>}{['PENDING', 'CONFIRMED'].includes(item.status) && <button className="table-action danger-action" onClick={() => void changeStatus(item, 'CANCELLED')}>Cancel</button>}</div></div></div>) : <div className="empty-state"><div className="empty-icon"><Package size={24}/></div><h3>No reservations received</h3><p>Patient requests will appear here after they reserve available medicine.</p></div>}</div>
    <div className="notice-card"><Clock3 size={17}/><p>Workflow: Pending → Confirmed → Ready for pickup → Fulfilled. Cancelling a request releases its held quantity back into inventory.</p></div>
  </div>;
}

function ActivityPage({ refreshKey }: { refreshKey: number }) {
  const [items, setItems] = useState<Activity[]>([]);
  const [loading, setLoading] = useState(true);
  useEffect(() => { let live = true; setLoading(true); api.activity().then((data) => { if (live) setItems(data); }).catch(() => { if (live) setItems([]); }).finally(() => { if (live) setLoading(false); }); return () => { live = false; }; }, [refreshKey]);
  return <div className="page-content"><div className="page-heading-row"><div><div className="section-kicker">ADMINISTRATION</div><h1>System activity</h1><p>Recent stock movement events recorded by the platform.</p></div><div className="privacy-pill"><ShieldCheck size={15}/> Auditable events</div></div>
    <div className="panel table-panel"><div className="table-panel-head"><div><h3>Stock movement log</h3><p>Latest 12 recorded events across the demo network</p></div></div>
      {loading ? <div className="loading-card"><div className="loader-line"/>Loading system activity…</div> : items.length ? <div className="table-scroll"><table><thead><tr><th>Medicine</th><th>Pharmacy</th><th>Event</th><th>Quantity Δ</th><th>Actor</th><th>Timestamp</th></tr></thead><tbody>{items.map((item) => <tr key={item.id}><td><div className="table-primary">{item.medicineName}</div><div className="table-secondary">{item.note}</div></td><td>{item.pharmacyName}</td><td>{titleCase(item.type)}</td><td><span className={item.quantityDelta >= 0 ? 'text-positive' : 'text-negative'}>{item.quantityDelta > 0 ? '+' : ''}{item.quantityDelta}</span></td><td>{item.actor}</td><td>{formatDateTime(item.createdAt)}</td></tr>)}</tbody></table></div> : <div className="empty-state compact-empty"><div className="empty-icon"><ActivityIcon size={24}/></div><h3>No activity yet</h3><p>Stock movements will be recorded as pharmacies add, adjust or reserve stock.</p></div>}
    </div>
    <div className="notice-card"><ShieldCheck size={17}/><p>Audit logs are designed for operational accountability. This demonstration stores the account email that performed an action; do not use real personal or medical data.</p></div>
  </div>;
}

function StatusBadge({ status }: { status: ReservationStatus }) {
  const tone = status === 'FULFILLED' ? 'success' : status === 'CANCELLED' ? 'muted' : status === 'READY_FOR_PICKUP' ? 'violet' : status === 'CONFIRMED' ? 'blue' : 'warning';
  return <span className={`status-badge ${tone}`}><span/>{titleCase(status)}</span>;
}
