export type Page<T> = { content: T[]; totalElements: number; totalPages: number; number: number; size: number }
export type Book = { id: number; title: string; author: string; status: string; borrowerName?: string; dueDate?: string }
export type Member = { id: number; fullName: string; email?: string; phone?: string; active: boolean; createdAt: string }
export type Loan = { id: number; bookId: number; bookTitle: string; memberId: number; memberName: string; issuedAt: string; dueDate: string; returnedAt?: string; overdue: boolean }
export type Summary = { totalBooks: number; availableBooks: number; activeLoans: number; overdueLoans: number; activeMembers: number }

async function request<T>(url: string, init?: RequestInit): Promise<T> {
  const response = await fetch(url, { ...init, headers: { 'Content-Type': 'application/json', ...init?.headers } })
  if (!response.ok) {
    const text = await response.text()
    let message = text
    try {
      const body: unknown = JSON.parse(text)
      if (typeof body === 'string') message = body
      else if (body && typeof body === 'object' && 'message' in body && typeof body.message === 'string') message = body.message
    } catch { /* Plain text error response. */ }
    throw new Error(message || `Request failed (${response.status})`)
  }
  return response.status === 204 ? undefined as T : response.json()
}
export const api = {
  books: (page = 0, search = '', status = '') => request<Page<Book>>(`/api/books?page=${page}&size=8&sort=title,asc&search=${encodeURIComponent(search)}&status=${encodeURIComponent(status)}`),
  members: (page = 0, search = '') => request<Page<Member>>(`/api/members?page=${page}&size=8&sort=fullName,asc&search=${encodeURIComponent(search)}`),
  loans: (page = 0, activeOnly = false) => request<Page<Loan>>(`/api/loans?page=${page}&size=8&sort=issuedAt,desc&activeOnly=${activeOnly}`),
  summary: () => request<Summary>('/api/dashboard/summary'),
  addBook: (data: { title: string; author: string }) => request<Book>('/api/books', { method: 'POST', body: JSON.stringify(data) }),
  updateBook: (id: number, data: { title: string; author: string }) => request<Book>(`/api/books/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
  addMember: (data: { fullName: string; email: string; phone: string }) => request<Member>('/api/members', { method: 'POST', body: JSON.stringify(data) }),
  checkout: (bookId: number, memberId: number) => request<Loan>('/api/loans', { method: 'POST', body: JSON.stringify({ bookId, memberId }) }),
  returnLoan: (id: number) => request<Loan>(`/api/loans/${id}/return`, { method: 'PUT' }),
  deleteBook: (id: number) => request<void>(`/api/books/${id}`, { method: 'DELETE' }),
}
