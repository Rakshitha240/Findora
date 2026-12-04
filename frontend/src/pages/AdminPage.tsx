import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Check, RotateCcw, X } from 'lucide-react'
import { useState } from 'react'
import { api, errorMessage } from '../api/client'
import type { Claim, DashboardStats, Item, ItemStatus, UndoResult } from '../api/types'
import { StatusBadge } from '../components/StatusBadge'

type Tab = 'overview' | 'claims' | 'items'

const ITEM_STATUSES: ItemStatus[] = ['ACTIVE', 'PENDING_CLAIM', 'RETURNED', 'CLOSED', 'ARCHIVED']

export function AdminPage() {
  const [tab, setTab] = useState<Tab>('overview')
  const [notice, setNotice] = useState('')
  const [error, setError] = useState('')
  const queryClient = useQueryClient()

  const dashboardQuery = useQuery({
    queryKey: ['admin', 'dashboard'],
    queryFn: async () => (await api.get<DashboardStats>('/admin/dashboard')).data,
  })

  const pendingQuery = useQuery({
    queryKey: ['admin', 'claims'],
    queryFn: async () => (await api.get<Claim[]>('/admin/claims/pending')).data,
  })

  const itemsQuery = useQuery({
    queryKey: ['admin', 'items'],
    queryFn: async () => (await api.get<Item[]>('/admin/items')).data,
  })

  const undoAvailableQuery = useQuery({
    queryKey: ['admin', 'undo'],
    queryFn: async () => (await api.get<number>('/admin/undo/available')).data,
  })

  const refresh = () => {
    queryClient.invalidateQueries({ queryKey: ['admin'] })
    queryClient.invalidateQueries({ queryKey: ['items'] })
  }

  const decideMutation = useMutation({
    mutationFn: async (payload: { id: number; approved: boolean }) =>
      (await api.post(`/admin/claims/${payload.id}/decision`, { approved: payload.approved })).data,
    onSuccess: () => {
      setError('')
      setNotice('Claim decision saved.')
      refresh()
    },
    onError: (caught) => setError(errorMessage(caught)),
  })

  const statusMutation = useMutation({
    mutationFn: async (payload: { id: number; status: ItemStatus }) =>
      (await api.patch(`/admin/items/${payload.id}/status`, { status: payload.status })).data,
    onSuccess: () => {
      setError('')
      setNotice('Item status updated. It can be reverted with Undo.')
      refresh()
    },
    onError: (caught) => setError(errorMessage(caught)),
  })

  const undoMutation = useMutation({
    mutationFn: async () => (await api.post<UndoResult>('/admin/undo')).data,
    onSuccess: (result) => {
      setError('')
      setNotice(`Undone: ${result.description}`)
      refresh()
    },
    onError: (caught) => setError(errorMessage(caught)),
  })

  const stats = dashboardQuery.data

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold">Administration</h1>
          <p className="text-sm text-slate-500">
            Review claims, update recovery status and reverse recent operations.
          </p>
        </div>
        <button
          type="button"
          className="button-secondary"
          disabled={undoMutation.isPending}
          onClick={() => undoMutation.mutate()}
        >
          <RotateCcw size={16} />
          Undo last action ({undoAvailableQuery.data ?? 0})
        </button>
      </div>

      {notice && (
        <div className="rounded-lg border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-800">
          {notice}
        </div>
      )}
      {error && (
        <div className="rounded-lg border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700">
          {error}
        </div>
      )}

      <div className="flex gap-2 border-b border-slate-200 pb-2">
        {(['overview', 'claims', 'items'] as Tab[]).map((value) => (
          <button
            key={value}
            type="button"
            onClick={() => setTab(value)}
            className={`rounded-lg px-3 py-2 text-sm font-semibold capitalize transition ${
              tab === value ? 'bg-indigo-100 text-indigo-700' : 'text-slate-600 hover:bg-slate-100'
            }`}
          >
            {value}
          </button>
        ))}
      </div>

      {tab === 'overview' && (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {[
            ['Total items', stats?.totalItems],
            ['Active items', stats?.activeItems],
            ['Lost reports', stats?.lostItems],
            ['Found reports', stats?.foundItems],
            ['Pending claims', stats?.pendingClaims],
            ['Returned items', stats?.returnedItems],
            ['Approved claims', stats?.approvedClaims],
            ['Rejected claims', stats?.rejectedClaims],
            ['Registered users', stats?.totalUsers],
          ].map(([label, value]) => (
            <div key={String(label)} className="card">
              <p className="text-sm text-slate-500">{label}</p>
              <p className="mt-1 text-3xl font-bold">{value ?? '-'}</p>
            </div>
          ))}
        </div>
      )}

      {tab === 'claims' && (
        <div className="space-y-3">
          <p className="text-sm text-slate-500">
            Pending claims are processed in FIFO order, oldest first.
          </p>
          {pendingQuery.isLoading && <p className="text-sm text-slate-500">Loading claims...</p>}
          {!pendingQuery.isLoading && (pendingQuery.data ?? []).length === 0 && (
            <div className="card text-sm text-slate-500">No pending claim requests.</div>
          )}
          {(pendingQuery.data ?? []).map((claim) => (
            <article key={claim.id} className="card">
              <div className="flex flex-wrap items-start justify-between gap-3">
                <div>
                  <p className="text-xs font-semibold uppercase tracking-wide text-slate-500">
                    Claim #{claim.id} &middot; {claim.claimantName}
                  </p>
                  <h2 className="text-lg font-semibold">{claim.foundItemTitle}</h2>
                </div>
                <StatusBadge status={claim.status} />
              </div>
              {claim.message && <p className="mt-3 text-sm text-slate-600">{claim.message}</p>}
              <p className="mt-2 text-xs text-slate-500">
                Submitted {new Date(claim.createdAt).toLocaleString()}
              </p>
              <div className="mt-4 flex gap-2">
                <button
                  type="button"
                  className="button px-3 py-1.5 text-xs"
                  disabled={decideMutation.isPending}
                  onClick={() => decideMutation.mutate({ id: claim.id, approved: true })}
                >
                  <Check size={14} /> Approve
                </button>
                <button
                  type="button"
                  className="button-secondary px-3 py-1.5 text-xs"
                  disabled={decideMutation.isPending}
                  onClick={() => decideMutation.mutate({ id: claim.id, approved: false })}
                >
                  <X size={14} /> Reject
                </button>
              </div>
            </article>
          ))}
        </div>
      )}

      {tab === 'items' && (
        <div className="card overflow-x-auto">
          <table className="w-full min-w-[720px] text-left text-sm">
            <thead>
              <tr className="border-b border-slate-200 text-xs uppercase tracking-wide text-slate-500">
                <th className="px-3 py-2">Item</th>
                <th className="px-3 py-2">Type</th>
                <th className="px-3 py-2">Category</th>
                <th className="px-3 py-2">Reporter</th>
                <th className="px-3 py-2">Status</th>
                <th className="px-3 py-2">Change status</th>
              </tr>
            </thead>
            <tbody>
              {(itemsQuery.data ?? []).map((item) => (
                <tr key={item.id} className="border-b border-slate-100 last:border-0">
                  <td className="px-3 py-3 font-medium">{item.title}</td>
                  <td className="px-3 py-3">{item.itemType}</td>
                  <td className="px-3 py-3">{item.categoryName}</td>
                  <td className="px-3 py-3">{item.reporterName}</td>
                  <td className="px-3 py-3">
                    <StatusBadge status={item.status} />
                  </td>
                  <td className="px-3 py-3">
                    <select
                      className="input py-1 text-xs"
                      value={item.status}
                      disabled={statusMutation.isPending}
                      onChange={(event) =>
                        statusMutation.mutate({
                          id: item.id,
                          status: event.target.value as ItemStatus,
                        })
                      }
                    >
                      {ITEM_STATUSES.map((status) => (
                        <option key={status} value={status}>
                          {status.replaceAll('_', ' ')}
                        </option>
                      ))}
                    </select>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  )
}
