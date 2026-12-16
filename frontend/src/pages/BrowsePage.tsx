import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { CalendarDays, Eye, HandCoins, MapPin, Search, Sparkles } from 'lucide-react'
import { useState } from 'react'
import { api, errorMessage } from '../api/client'
import type { Category, Claim, Item, Match } from '../api/types'
import { ItemImage } from '../components/ItemImage'
import { StatusBadge } from '../components/StatusBadge'

interface Filters {
  q: string
  type: string
  status: string
  categoryId: string
  location: string
}

const EMPTY_FILTERS: Filters = { q: '', type: '', status: '', categoryId: '', location: '' }

export function BrowsePage() {
  const [filters, setFilters] = useState<Filters>(EMPTY_FILTERS)
  const [selected, setSelected] = useState<Item | null>(null)
  const [claimMessage, setClaimMessage] = useState('')
  const [claimError, setClaimError] = useState('')
  const [claimSuccess, setClaimSuccess] = useState('')
  const [matchItem, setMatchItem] = useState<Item | null>(null)
  const [detailItem, setDetailItem] = useState<Item | null>(null)
  const queryClient = useQueryClient()

  const categoriesQuery = useQuery({
    queryKey: ['categories'],
    queryFn: async () => (await api.get<Category[]>('/categories')).data,
  })

  const itemsQuery = useQuery({
    queryKey: ['items', filters],
    queryFn: async () => {
      const params: Record<string, string> = {}
      if (filters.q.trim()) params.q = filters.q.trim()
      if (filters.type) params.type = filters.type
      if (filters.status) params.status = filters.status
      if (filters.categoryId) params.categoryId = filters.categoryId
      if (filters.location.trim()) params.location = filters.location.trim()
      return (await api.get<Item[]>('/items', { params })).data
    },
  })

  const matchesQuery = useQuery({
    queryKey: ['matches', matchItem?.id],
    queryFn: async () => {
      if (!matchItem) return [] as Match[]
      return (await api.get<Match[]>(`/items/${matchItem.id}/matches`)).data
    },
    enabled: matchItem !== null,
  })

  const claimMutation = useMutation({
    mutationFn: async () => {
      if (!selected) throw new Error('No item selected')
      return (
        await api.post<Claim>('/claims', {
          foundItemId: selected.id,
          message: claimMessage.trim() || undefined,
        })
      ).data
    },
    onSuccess: () => {
      setClaimSuccess('Claim submitted. Track its progress under "My claims".')
      setClaimMessage('')
      setClaimError('')
      setSelected(null)
      queryClient.invalidateQueries({ queryKey: ['items'] })
      queryClient.invalidateQueries({ queryKey: ['my-claims'] })
    },
    onError: (error) => setClaimError(errorMessage(error)),
  })

  const updateFilter = (key: keyof Filters, value: string) => {
    setFilters((current) => ({ ...current, [key]: value }))
  }

  const items = itemsQuery.data ?? []

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold">Browse campus items</h1>
          <p className="text-sm text-slate-500">
            Search reported lost and found belongings and check smart match suggestions.
          </p>
        </div>
        <button type="button" className="button-secondary" onClick={() => setFilters(EMPTY_FILTERS)}>
          Reset filters
        </button>
      </div>

      {claimSuccess && (
        <div className="rounded-lg border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-800">
          {claimSuccess}
        </div>
      )}

      <section className="card grid gap-3 md:grid-cols-2 lg:grid-cols-5">
        <div className="lg:col-span-2">
          <label htmlFor="q" className="label">
            Search
          </label>
          <div className="relative">
            <Search size={16} className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" />
            <input
              id="q"
              className="input pl-9"
              placeholder="Title or description"
              value={filters.q}
              onChange={(event) => updateFilter('q', event.target.value)}
            />
          </div>
        </div>

        <div>
          <label htmlFor="type" className="label">
            Type
          </label>
          <select
            id="type"
            className="input"
            value={filters.type}
            onChange={(event) => updateFilter('type', event.target.value)}
          >
            <option value="">All</option>
            <option value="LOST">Lost</option>
            <option value="FOUND">Found</option>
          </select>
        </div>

        <div>
          <label htmlFor="status" className="label">
            Status
          </label>
          <select
            id="status"
            className="input"
            value={filters.status}
            onChange={(event) => updateFilter('status', event.target.value)}
          >
            <option value="">All</option>
            <option value="ACTIVE">Active</option>
            <option value="PENDING_CLAIM">Pending claim</option>
            <option value="RETURNED">Returned</option>
            <option value="CLOSED">Closed</option>
          </select>
        </div>

        <div>
          <label htmlFor="category" className="label">
            Category
          </label>
          <select
            id="category"
            className="input"
            value={filters.categoryId}
            onChange={(event) => updateFilter('categoryId', event.target.value)}
          >
            <option value="">All</option>
            {(categoriesQuery.data ?? []).map((category) => (
              <option key={category.id} value={category.id}>
                {category.name}
              </option>
            ))}
          </select>
        </div>

        <div className="lg:col-span-2">
          <label htmlFor="location" className="label">
            Location
          </label>
          <input
            id="location"
            className="input"
            placeholder="Library, block A..."
            value={filters.location}
            onChange={(event) => updateFilter('location', event.target.value)}
          />
        </div>
      </section>

      {itemsQuery.isLoading && <p className="text-sm text-slate-500">Loading items...</p>}
      {itemsQuery.isError && (
        <p className="rounded-lg bg-rose-50 px-4 py-3 text-sm text-rose-700">
          {errorMessage(itemsQuery.error)}
        </p>
      )}
      {!itemsQuery.isLoading && items.length === 0 && (
        <div className="card text-center text-sm text-slate-500">No items match these filters.</div>
      )}

      <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
        {items.map((item) => (
          <article key={item.id} className="card flex flex-col gap-3">
            <ItemImage path={item.imagePath} alt={item.title} className="h-40 w-full" />
            <div className="flex items-start justify-between gap-3">
              <div>
                <p className="text-xs font-semibold uppercase tracking-wide text-indigo-600">
                  {item.itemType}
                </p>
                <h2 className="text-lg font-semibold leading-tight">{item.title}</h2>
              </div>
              <StatusBadge status={item.status} />
            </div>

            <p className="line-clamp-3 text-sm text-slate-600">
              {item.description || 'No description provided.'}
            </p>

            <div className="mt-auto space-y-1 text-xs text-slate-500">
              <p className="flex items-center gap-1.5">
                <MapPin size={13} /> {item.location}
              </p>
              <p className="flex items-center gap-1.5">
                <CalendarDays size={13} /> {new Date(item.dateReported).toLocaleDateString()}
              </p>
              <p>
                {item.categoryName} &middot; reported by {item.reporterName}
              </p>
            </div>

            <div className="flex flex-wrap gap-2 pt-1">
              <button
                type="button"
                className="button-secondary px-3 py-1.5 text-xs"
                onClick={() => setDetailItem(item)}
              >
                <Eye size={14} /> View
              </button>
              <button
                type="button"
                className="button-secondary px-3 py-1.5 text-xs"
                onClick={() => {
                  setMatchItem(item)
                  setClaimError('')
                }}
              >
                <Sparkles size={14} /> Find matches
              </button>
              {item.itemType === 'FOUND' && (item.status === 'ACTIVE' || item.status === 'PENDING_CLAIM') && (
                <button
                  type="button"
                  className="button px-3 py-1.5 text-xs"
                  onClick={() => {
                    setSelected(item)
                    setClaimError('')
                    setClaimMessage('')
                  }}
                >
                  <HandCoins size={14} /> Claim
                </button>
              )}
            </div>
          </article>
        ))}
      </div>

      {detailItem && (
        <div className="fixed inset-0 z-20 flex items-center justify-center bg-slate-900/50 p-4">
          <div className="max-h-[90vh] w-full max-w-2xl overflow-y-auto rounded-xl bg-white p-6 shadow-xl">
            <div className="flex items-start justify-between gap-4">
              <div>
                <p className="text-xs font-semibold uppercase tracking-wide text-indigo-600">
                  {detailItem.itemType}
                </p>
                <h2 className="text-xl font-bold">{detailItem.title}</h2>
              </div>
              <button type="button" className="button-secondary px-3 py-1.5" onClick={() => setDetailItem(null)}>
                Close
              </button>
            </div>
            <ItemImage
              path={detailItem.imagePath}
              alt={detailItem.title}
              fit="contain"
              className="mt-4 max-h-[55vh] w-full bg-slate-50"
            />
            <p className="mt-4 text-sm text-slate-600">
              {detailItem.description || 'No description provided.'}
            </p>
            <div className="mt-3 space-y-1 text-sm text-slate-500">
              <p className="flex items-center gap-1.5"><MapPin size={14} /> {detailItem.location}</p>
              <p className="flex items-center gap-1.5">
                <CalendarDays size={14} /> {new Date(detailItem.dateReported).toLocaleDateString()}
              </p>
              <p>{detailItem.categoryName} &middot; reported by {detailItem.reporterName}</p>
            </div>
            <div className="mt-4"><StatusBadge status={detailItem.status} /></div>
          </div>
        </div>
      )}

      {selected && (
        <div className="fixed inset-0 z-20 flex items-center justify-center bg-slate-900/50 p-4">
          <div className="w-full max-w-lg rounded-xl bg-white p-6 shadow-xl">
            <h2 className="text-xl font-bold">Claim: {selected.title}</h2>
            <p className="mt-1 text-sm text-slate-500">
              Describe an identifying detail so an administrator can verify your claim.
            </p>
            <textarea
              className="input mt-4 min-h-28"
              placeholder="Example: black wallet with a student ID inside..."
              value={claimMessage}
              onChange={(event) => setClaimMessage(event.target.value)}
            />
            {claimError && <p className="mt-2 text-sm text-rose-600">{claimError}</p>}
            <div className="mt-4 flex justify-end gap-2">
              <button type="button" className="button-secondary" onClick={() => setSelected(null)}>
                Cancel
              </button>
              <button
                type="button"
                className="button"
                disabled={claimMutation.isPending}
                onClick={() => claimMutation.mutate()}
              >
                {claimMutation.isPending ? 'Submitting...' : 'Submit claim'}
              </button>
            </div>
          </div>
        </div>
      )}

      {matchItem && (
        <div className="fixed inset-0 z-20 flex items-center justify-center bg-slate-900/50 p-4">
          <div className="max-h-[85vh] w-full max-w-2xl overflow-y-auto rounded-xl bg-white p-6 shadow-xl">
            <div className="flex items-start justify-between gap-4">
              <div>
                <h2 className="text-xl font-bold">Possible matches</h2>
                <p className="text-sm text-slate-500">For: {matchItem.title}</p>
              </div>
              <button type="button" className="button-secondary px-3 py-1.5" onClick={() => setMatchItem(null)}>
                Close
              </button>
            </div>

            {matchesQuery.isLoading && <p className="mt-4 text-sm text-slate-500">Scoring candidates...</p>}
            {!matchesQuery.isLoading && (matchesQuery.data ?? []).length === 0 && (
              <p className="mt-4 text-sm text-slate-500">No matches above the confidence threshold yet.</p>
            )}

            <div className="mt-4 space-y-3">
              {(matchesQuery.data ?? []).map((match) => (
                <div key={`${match.lostItemId}-${match.foundItemId}`} className="rounded-lg border border-slate-200 p-4">
                  <div className="grid grid-cols-2 gap-3">
                    <div>
                      <p className="mb-1 text-xs font-semibold text-slate-500">Lost photo</p>
                      <ItemImage path={match.lostImagePath} alt={`Lost item ${match.lostItemId}`} className="h-28 w-full" />
                    </div>
                    <div>
                      <p className="mb-1 text-xs font-semibold text-slate-500">Found photo</p>
                      <ItemImage path={match.foundImagePath} alt={`Found item ${match.foundItemId}`} className="h-28 w-full" />
                    </div>
                  </div>
                  <div className="mt-3 flex items-center justify-between gap-3">
                    <p className="font-semibold">{match.title}</p>
                    <span className="rounded-full bg-indigo-100 px-2.5 py-0.5 text-xs font-bold text-indigo-700">
                      {Math.round(match.score * 100)}%
                    </span>
                  </div>
                  <p className="mt-1 text-sm text-slate-600">{match.description || 'No description'}</p>
                  <p className="mt-1 text-xs text-slate-500">
                    {match.categoryName} &middot; {match.location} &middot;{' '}
                    {new Date(match.dateReported).toLocaleDateString()}
                  </p>
                  <div className="mt-2 grid grid-cols-2 gap-1 text-xs text-slate-500 sm:grid-cols-5">
                    {Object.entries(match.factors).map(([factor, value]) => (
                      <span key={factor}>
                        {factor}: {value}
                      </span>
                    ))}
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
