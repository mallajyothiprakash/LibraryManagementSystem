import { useState } from 'react'
import { NavLink, Route, Routes, useLocation } from 'react-router-dom'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Activity, ArrowDownRight, ArrowRight, ArrowUpRight, Bell, BookOpen, ChevronDown, ChevronLeft, ChevronRight, CircleHelp, Clock3, Command, LayoutDashboard, LibraryBig, Plus, Search, Settings2, UsersRound, X } from 'lucide-react'
import { api, type Book, type Loan, type Member, type Page } from './api'

type Notice = { text: string; error?: boolean }
const money = (value: number) => new Intl.NumberFormat('en-US').format(value)
const date = (value?: string) => value ? new Date(`${value}T00:00:00`).toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' }) : '—'
const todayLabel = new Intl.DateTimeFormat('en-US', { weekday: 'long', month: 'long', day: 'numeric', year: 'numeric' }).format(new Date()).toUpperCase()

export default function App() {
  const location = useLocation()
  const title = location.pathname.includes('books') ? 'Book collection' : location.pathname.includes('members') ? 'Members' : location.pathname.includes('loans') ? 'Circulation' : location.pathname.includes('settings') ? 'Settings' : 'Overview'
  const [notice, setNotice] = useState<Notice | null>(null)
  const [dialog, setDialog] = useState<{ kind: 'book' | 'member' | 'checkout' | 'editBook'; book?: Book } | null>(null)
  const client = useQueryClient()
  const dismiss = () => setNotice(null)
  const invalidate = () => client.invalidateQueries()
  const mutation = useMutation({ mutationFn: async (form: FormData) => {
    const kind = form.get('_kind')
    if (kind === 'book') return api.addBook({ title: String(form.get('title')), author: String(form.get('author')) })
    if (kind === 'editBook') return api.updateBook(Number(form.get('id')), { title: String(form.get('title')), author: String(form.get('author')) })
    if (kind === 'member') return api.addMember({ fullName: String(form.get('fullName')), email: String(form.get('email')), phone: String(form.get('phone')) })
    return api.checkout(Number(form.get('bookId')), Number(form.get('memberId')))
  }, onSuccess: () => { invalidate(); setDialog(null); setNotice({ text: 'Changes saved successfully.' }) }, onError: (e: Error) => setNotice({ text: e.message, error: true }) })
  const returnMutation = useMutation({ mutationFn: api.returnLoan, onSuccess: () => { invalidate(); setNotice({ text: 'Book marked as returned.' }) }, onError: (e: Error) => setNotice({ text: e.message, error: true }) })

  return <div className="app-shell">
    <aside className="sidebar">
      <div className="brand"><span className="brand-mark"><LibraryBig size={20} /></span><span>Hearthside<span className="brand-sub">LIBRARY SYSTEM</span></span><button className="icon-button collapse" aria-label="Collapse navigation"><Command size={17} /></button></div>
      <div className="workspace"><div className="workspace-icon">M</div><div><strong>Maplewood Library</strong><small>Central branch</small></div><ChevronDown size={15} /></div>
      <p className="nav-label">WORKSPACE</p>
      <nav className="nav-links" aria-label="Main navigation">
        <NavLink to="/" end><LayoutDashboard size={18} />Overview</NavLink>
        <NavLink to="/books"><BookOpen size={18} />Books</NavLink>
        <NavLink to="/members"><UsersRound size={18} />Members</NavLink>
        <NavLink to="/loans"><Activity size={18} />Circulation</NavLink>
      </nav>
      <div className="sidebar-bottom"><div className="help-card"><span className="help-icon"><CircleHelp size={18} /></span><div><strong>Need a hand?</strong><small>Visit the help center</small></div><ArrowRight size={15} /></div><NavLink to="/settings" className="settings-link"><Settings2 size={18} />Settings</NavLink><div className="profile"><div className="avatar">JD</div><div><strong>Jordan Davis</strong><small>Library administrator</small></div><ChevronDown size={15} /></div></div>
    </aside>
    <main className="main-area">
      <header className="topbar"><div className="breadcrumbs"><span>Library</span><span className="crumb-slash">/</span><strong>{title}</strong></div><div className="topbar-right"><div className="global-search"><Search size={16} /><span>Search anything...</span><kbd>⌘ K</kbd></div><button className="icon-button notification" aria-label="Notifications"><Bell size={18} /><i /></button><div className="top-avatar">JD</div></div></header>
      {notice && <div className={`toast ${notice.error ? 'toast-error' : ''}`} role="status"><span>{notice.text}</span><button className="icon-button" onClick={dismiss} aria-label="Dismiss notification"><X size={16} /></button></div>}
      <div className="page-content"><Routes>
        <Route path="/" element={<Dashboard onAdd={() => setDialog({ kind: 'book' })} />} />
        <Route path="/books" element={<Books onAdd={() => setDialog({ kind: 'book' })} onEdit={book => setDialog({ kind: 'editBook', book })} onNotice={setNotice} />} />
        <Route path="/members" element={<Members onAdd={() => setDialog({ kind: 'member' })} />} />
        <Route path="/loans" element={<Loans onCheckout={() => setDialog({ kind: 'checkout' })} onReturn={id => returnMutation.mutate(id)} returning={returnMutation.isPending} />} />
        <Route path="/settings" element={<SettingsPage />} />
      </Routes></div>
      {dialog && <EntryDialog kind={dialog.kind} book={dialog.book} busy={mutation.isPending} onClose={() => setDialog(null)} onSubmit={data => mutation.mutate(data)} />}
    </main>
  </div>
}

function Dashboard({ onAdd }: { onAdd: () => void }) {
  const summary = useQuery({ queryKey: ['summary'], queryFn: api.summary })
  const loans = useQuery({ queryKey: ['loans', 0, false], queryFn: () => api.loans(0, false) })
  const s = summary.data
  const cards = [
    { label: 'Books in collection', value: s?.totalBooks, note: 'Across all genres', icon: BookOpen, tone: 'blue', trend: '+4.8%', up: true },
    { label: 'Active members', value: s?.activeMembers, note: 'Registered readers', icon: UsersRound, tone: 'purple', trend: '+2.1%', up: true },
    { label: 'Books on loan', value: s?.activeLoans, note: 'Currently checked out', icon: Activity, tone: 'green', trend: 'Live', up: true },
    { label: 'Overdue returns', value: s?.overdueLoans, note: 'Needs attention', icon: Clock3, tone: 'orange', trend: s?.overdueLoans ? 'Action needed' : 'All clear', up: false },
  ]
  return <>
    <div className="page-heading"><div><p className="eyebrow">{todayLabel}</p><h1>Good morning, Jordan <span className="wave">✦</span></h1><p className="subtitle">Here’s what’s happening at your library today.</p></div><button className="button button-primary" onClick={onAdd}><Plus size={17} />Add a book</button></div>
    <section className="metric-grid" aria-label="Library metrics">{cards.map(({ label, value, note, icon: Icon, tone, trend, up }) => <article className="metric-card" key={label}><div className="metric-top"><span className={`metric-icon ${tone}`}><Icon size={19} /></span><span className={`trend ${up ? 'positive' : 'attention'}`}>{up ? <ArrowUpRight size={13} /> : <ArrowDownRight size={13} />}{trend}</span></div><p className="metric-label">{label}</p><strong className="metric-value">{summary.isLoading ? <span className="skeleton skeleton-value" /> : money(value ?? 0)}</strong><span className="metric-note">{note}</span></article>)}</section>
    <div className="dashboard-grid"><section className="panel activity-panel"><div className="panel-heading"><div><h2>Circulation activity</h2><p>Checkout and return activity over time</p></div><button className="select-button">Last 7 days <ChevronDown size={15} /></button></div><div className="chart-area"><div className="chart-y"><span>80</span><span>60</span><span>40</span><span>20</span><span>0</span></div><div className="chart"><div className="grid-lines"><i /><i /><i /><i /><i /></div><div className="bars">{[['Mon',42,27],['Tue',58,34],['Wed',47,38],['Thu',73,42],['Fri',63,34],['Sat',88,57],['Sun',54,30]].map(([day,a,b]) => <div className="bar-group" key={String(day)}><div className="bar-stack"><i style={{ height: `${a}%` }} /><i style={{ height: `${b}%` }} /></div><span>{day}</span></div>)}</div></div></div><div className="chart-legend"><span><i className="legend-blue" />Checkouts</span><span><i className="legend-mint" />Returns</span><small><ArrowUpRight size={14} /> 12.4% <em>vs. last week</em></small></div></section>
      <section className="panel availability-panel"><div className="panel-heading"><div><h2>Collection health</h2><p>Availability at a glance</p></div><button className="dots-button" aria-label="More options">···</button></div><div className="donut-wrap"><div className="donut" style={{ background: `conic-gradient(#4266e5 0 ${s ? (s.availableBooks / Math.max(1, s.totalBooks)) * 100 : 0}%, #c4d1fa 0 ${s ? ((s.availableBooks + s.activeLoans) / Math.max(1, s.totalBooks)) * 100 : 0}%, #f4bb75 0 100%)` }}><div><strong>{s ? Math.round((s.availableBooks / Math.max(1, s.totalBooks)) * 100) : 0}%</strong><span>available</span></div></div></div><div className="health-legend"><div><span><i className="dot dot-blue" />Available</span><strong>{money(s?.availableBooks ?? 0)}</strong></div><div><span><i className="dot dot-light" />On loan</span><strong>{money(s?.activeLoans ?? 0)}</strong></div><div><span><i className="dot dot-orange" />Overdue</span><strong>{money(s?.overdueLoans ?? 0)}</strong></div></div></section></div>
      <section className="panel recent-panel"><div className="panel-heading"><div><h2>Recent circulation</h2><p>Latest book activity across your library</p></div><NavLink className="text-link" to="/loans">View all activity <ArrowRight size={15} /></NavLink></div><LoanTable rows={loans.data?.content ?? []} compact /></section>
  </>
}

function Books({ onAdd, onEdit, onNotice }: { onAdd: () => void; onEdit: (book: Book) => void; onNotice: (n: Notice) => void }) {
  const [search, setSearch] = useState(''); const [status, setStatus] = useState(''); const [page, setPage] = useState(0)
  const query = useQuery({ queryKey: ['books', page, search, status], queryFn: () => api.books(page, search, status), placeholderData: old => old })
  const client = useQueryClient()
  const remove = useMutation({ mutationFn: api.deleteBook, onSuccess: () => { client.invalidateQueries({ queryKey: ['books'] }); onNotice({ text: 'Book removed from the collection.' }) }, onError: (e: Error) => onNotice({ text: e.message, error: true }) })
  return <><div className="page-heading"><div><p className="eyebrow">COLLECTION</p><h1>Book collection</h1><p className="subtitle">Manage titles, availability, and your catalog.</p></div><button className="button button-primary" onClick={onAdd}><Plus size={17} />Add a book</button></div><section className="panel data-panel"><div className="toolbar"><div className="filter-search"><Search size={17} /><input placeholder="Search titles or authors" value={search} onChange={e => { setSearch(e.target.value); setPage(0) }} /></div><select className="filter-select" value={status} onChange={e => { setStatus(e.target.value); setPage(0) }}><option value="">All statuses</option><option>Available</option><option>Issued</option></select><span className="result-count">{query.data?.totalElements ?? 0} titles</span></div><BookTable page={query.data} loading={query.isLoading} onEdit={onEdit} onRemove={id => { if (window.confirm('Remove this book from the collection?')) remove.mutate(id) }} busy={remove.isPending} /><Pagination page={query.data} setPage={setPage} /></section></>
}

function Members({ onAdd }: { onAdd: () => void }) {
  const [search, setSearch] = useState(''); const [page, setPage] = useState(0)
  const query = useQuery({ queryKey: ['members', page, search], queryFn: () => api.members(page, search), placeholderData: old => old })
  return <><div className="page-heading"><div><p className="eyebrow">COMMUNITY</p><h1>Members</h1><p className="subtitle">Keep reader profiles and memberships up to date.</p></div><button className="button button-primary" onClick={onAdd}><Plus size={17} />Add a member</button></div><section className="panel data-panel"><div className="toolbar"><div className="filter-search"><Search size={17} /><input placeholder="Search members" value={search} onChange={e => { setSearch(e.target.value); setPage(0) }} /></div><span className="result-count">{query.data?.totalElements ?? 0} members</span></div><MemberTable page={query.data} loading={query.isLoading} /><Pagination page={query.data} setPage={setPage} /></section></>
}

function Loans({ onCheckout, onReturn, returning }: { onCheckout: () => void; onReturn: (id: number) => void; returning: boolean }) {
  const [page, setPage] = useState(0); const [active, setActive] = useState(true)
  const query = useQuery({ queryKey: ['loans', page, active], queryFn: () => api.loans(page, active), placeholderData: old => old })
  return <><div className="page-heading"><div><p className="eyebrow">LENDING DESK</p><h1>Circulation</h1><p className="subtitle">Track checkouts, due dates, and returns.</p></div><button className="button button-primary" onClick={onCheckout}><Plus size={17} />Check out a book</button></div><section className="panel data-panel"><div className="toolbar"><div className="segmented"><button className={active ? 'selected' : ''} onClick={() => { setActive(true); setPage(0) }}>Active loans</button><button className={!active ? 'selected' : ''} onClick={() => { setActive(false); setPage(0) }}>Loan history</button></div><span className="result-count">{query.data?.totalElements ?? 0} records</span></div><LoanTable rows={query.data?.content ?? []} loading={query.isLoading} onReturn={onReturn} returning={returning} /><Pagination page={query.data} setPage={setPage} /></section></>
}

function SettingsPage() {
  return <><div className="page-heading"><div><p className="eyebrow">WORKSPACE</p><h1>Settings</h1><p className="subtitle">Library workspace and operational preferences.</p></div></div><section className="panel settings-panel"><div><span className="settings-symbol"><LibraryBig size={19} /></span><div><h2>Maplewood Library</h2><p>Central branch · Hearthside Library</p></div></div><dl><div><dt>Workspace</dt><dd>Maplewood Library</dd></div><div><dt>Branch</dt><dd>Central branch</dd></div><div><dt>Checkout period</dt><dd>14 days</dd></div><div><dt>Dashboard timezone</dt><dd>Local device time</dd></div></dl><p className="settings-note">Branch and circulation policies are managed by your system administrator.</p></section></>
}

function BookTable({ page, loading, onEdit, onRemove, busy }: { page?: Page<Book>; loading?: boolean; onEdit?: (book: Book) => void; onRemove?: (id: number) => void; busy?: boolean }) {
  return <div className="table-scroll"><table><thead><tr><th>BOOK TITLE</th><th>AUTHOR</th><th>STATUS</th><th>CHECKED OUT TO</th><th>DUE DATE</th><th /></tr></thead><tbody>{loading ? <LoadingRows /> : page?.content.length ? page.content.map(book => <tr key={book.id}><td><span className="book-cover"><BookOpen size={16} /></span><strong className="book-name">{book.title}</strong></td><td>{book.author}</td><td><Status available={book.status === 'Available'} label={book.status} /></td><td>{book.borrowerName ?? '—'}</td><td>{book.dueDate ? date(book.dueDate) : '—'}</td><td className="actions-cell"><button className="row-action edit-action" onClick={() => onEdit?.(book)} title="Edit title and author">Edit</button><button className="row-action" disabled={busy || book.status !== 'Available'} onClick={() => onRemove?.(book.id)} title="Remove available book"><X size={15} /></button></td></tr>) : <EmptyRow text="No books found. Try adjusting your search." />}</tbody></table></div>
}

function MemberTable({ page, loading }: { page?: Page<Member>; loading?: boolean }) {
  return <div className="table-scroll"><table><thead><tr><th>MEMBER</th><th>EMAIL</th><th>PHONE</th><th>MEMBER SINCE</th><th>STATUS</th></tr></thead><tbody>{loading ? <LoadingRows columns={5} /> : page?.content.length ? page.content.map((m, i) => <tr key={m.id}><td><span className={`member-avatar member-${i % 5}`}>{m.fullName.split(' ').map(x => x[0]).slice(0, 2).join('').toUpperCase()}</span><strong className="book-name">{m.fullName}</strong></td><td>{m.email || '—'}</td><td>{m.phone || '—'}</td><td>{date(m.createdAt?.slice(0, 10))}</td><td><Status available={m.active} label={m.active ? 'Active' : 'Inactive'} /></td></tr>) : <EmptyRow text="No members found." columns={5} />}</tbody></table></div>
}

function LoanTable({ rows, compact, loading, onReturn, returning }: { rows: Loan[]; compact?: boolean; loading?: boolean; onReturn?: (id: number) => void; returning?: boolean }) {
  return <div className="table-scroll"><table><thead><tr><th>BOOK</th><th>MEMBER</th><th>CHECKOUT</th><th>DUE DATE</th><th>STATUS</th>{!compact && <th />}</tr></thead><tbody>{loading ? <LoadingRows columns={compact ? 5 : 6} /> : rows.length ? rows.map(loan => <tr key={loan.id}><td><span className="book-cover"><BookOpen size={16} /></span><strong className="book-name">{loan.bookTitle}</strong></td><td>{loan.memberName}</td><td>{date(loan.issuedAt)}</td><td>{date(loan.dueDate)}</td><td><Status available={!loan.overdue && !loan.returnedAt} label={loan.returnedAt ? 'Returned' : loan.overdue ? 'Overdue' : 'On time'} /></td>{!compact && <td><button className="return-button" disabled={returning || !!loan.returnedAt} onClick={() => onReturn?.(loan.id)}>{loan.returnedAt ? 'Returned' : 'Mark returned'}</button></td>}</tr>) : <EmptyRow text="No circulation activity yet." columns={compact ? 5 : 6} />}</tbody></table></div>
}

function Status({ available, label }: { available: boolean; label: string }) { return <span className={`status ${available ? 'status-good' : label === 'Overdue' ? 'status-late' : 'status-neutral'}`}><i />{label}</span> }
function EmptyRow({ text, columns = 6 }: { text: string; columns?: number }) { return <tr><td className="empty-row" colSpan={columns}>{text}</td></tr> }
function LoadingRows({ columns = 6 }: { columns?: number }) { return <>{[0, 1, 2, 3].map(i => <tr key={i}>{Array.from({ length: columns }, (_, j) => <td key={j}><span className="skeleton skeleton-line" /></td>)}</tr>)}</> }
function Pagination({ page, setPage }: { page?: Page<unknown>; setPage: (n: number) => void }) { if (!page) return <div className="pagination"><span>Loading results…</span></div>; const start = page.totalElements ? page.number * page.size + 1 : 0; const end = Math.min((page.number + 1) * page.size, page.totalElements); return <div className="pagination"><span>Showing <strong>{start}–{end}</strong> of <strong>{page.totalElements}</strong></span><div><button aria-label="Previous page" disabled={page.number <= 0} onClick={() => setPage(page.number - 1)}><ChevronLeft size={16} /></button><span>Page {page.number + 1} of {Math.max(page.totalPages, 1)}</span><button aria-label="Next page" disabled={page.number + 1 >= page.totalPages} onClick={() => setPage(page.number + 1)}><ChevronRight size={16} /></button></div></div> }

function EntryDialog({ kind, book, busy, onClose, onSubmit }: { kind: 'book' | 'member' | 'checkout' | 'editBook'; book?: Book; busy: boolean; onClose: () => void; onSubmit: (data: FormData) => void }) {
  const books = useQuery({ queryKey: ['books', 'available'], queryFn: () => api.books(0, '', 'Available'), enabled: kind === 'checkout' })
  const members = useQuery({ queryKey: ['members', 'all'], queryFn: () => api.members(0, ''), enabled: kind === 'checkout' })
  const heading = kind === 'book' ? 'Add a book' : kind === 'editBook' ? 'Edit book' : kind === 'member' ? 'Add a member' : 'Check out a book'
  return <div className="modal-backdrop" role="presentation" onMouseDown={e => { if (e.target === e.currentTarget) onClose() }}><section className="modal" role="dialog" aria-modal="true" aria-labelledby="modal-title"><div className="modal-heading"><div><p className="eyebrow">LIBRARY RECORD</p><h2 id="modal-title">{heading}</h2></div><button className="icon-button" onClick={onClose} aria-label="Close dialog"><X size={18} /></button></div><form onSubmit={e => { e.preventDefault(); onSubmit(new FormData(e.currentTarget)) }}><input type="hidden" name="_kind" value={kind} />{kind === 'editBook' && <input type="hidden" name="id" value={book?.id} />}{(kind === 'book' || kind === 'editBook') && <><label>Book title<input name="title" required maxLength={200} autoFocus defaultValue={book?.title} placeholder="e.g. The Midnight Library" /></label><label>Author<input name="author" required maxLength={120} defaultValue={book?.author} placeholder="e.g. Matt Haig" /></label></>}{kind === 'member' && <><label>Full name<input name="fullName" required maxLength={120} autoFocus placeholder="Reader's full name" /></label><label>Email address<input name="email" type="email" maxLength={254} placeholder="name@example.com" /></label><label>Phone number<input name="phone" maxLength={30} placeholder="Optional" /></label></>}{kind === 'checkout' && <><label>Choose a book<select name="bookId" required defaultValue=""><option value="" disabled>Select available title</option>{books.data?.content.map(b => <option key={b.id} value={b.id}>{b.title} — {b.author}</option>)}</select></label><label>Choose a member<select name="memberId" required defaultValue=""><option value="" disabled>Select member</option>{members.data?.content.filter(m => m.active).map(m => <option key={m.id} value={m.id}>{m.fullName}</option>)}</select></label>{books.isLoading || members.isLoading ? <p className="form-hint">Loading records…</p> : null}</>}<div className="modal-actions"><button type="button" className="button button-quiet" onClick={onClose}>Cancel</button><button type="submit" className="button button-primary" disabled={busy}>{busy ? 'Saving…' : kind === 'checkout' ? 'Confirm checkout' : 'Save record'}</button></div></form></section></div>
}
