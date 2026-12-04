import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { api, errorMessage } from '../api/client'
import type { Claim } from '../api/types'
import { StatusBadge } from '../components/StatusBadge'

export function MyClaimsPage() {
  const claimsQuery = useQuery({
    queryKey: ['my-claims'],
    queryFn: async () => (await api.get<Claim[]>('/claims/mine')).data,
  })

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-end justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold">My claims</h1>
          <p className="text-sm text-slate-500">Track the status of every claim you have submitted.</p>
        </div>
        <Link to="/" className="button-secondary">
          Browse items
        </Link>
      </div>

      {claimsQuery.isLoading && <p className="text-sm text-slate-500">Loading claims...</p>}
      {claimsQuery.isError && (
        <p className="rounded-lg bg-rose-50 px-4 py-3 text-sm text-rose-700">
          {errorMessage(claimsQuery.error)}
        </p>
      )}

      {!claimsQuery.isLoading && (claimsQuery.data ?? []).length === 0 && (
        <div className="card text-sm text-slate-500">
          You have not submitted any claims yet. Find a matching found item and submit a claim.
        </div>
      )}

      <div className="space-y-3">
        {(claimsQuery.data ?? []).map((claim) => (
          <article key={claim.id} className="card">
            <div className="flex flex-wrap items-start justify-between gap-3">
              <div>
                <p className="text-xs font-semibold uppercase tracking-wide text-slate-500">
                  Claim #{claim.id}
                </p>
                <h2 className="text-lg font-semibold">{claim.foundItemTitle}</h2>
              </div>
              <StatusBadge status={claim.status} />
            </div>

            {claim.message && <p className="mt-3 text-sm text-slate-600">{claim.message}</p>}

            <div className="mt-3 flex flex-wrap gap-4 text-xs text-slate-500">
              <span>Submitted {new Date(claim.createdAt).toLocaleString()}</span>
              {claim.decidedAt && <span>Decided {new Date(claim.decidedAt).toLocaleString()}</span>}
            </div>

            {claim.decisionNote && (
              <p className="mt-2 rounded-lg bg-slate-50 px-3 py-2 text-sm text-slate-600">
                Admin note: {claim.decisionNote}
              </p>
            )}
          </article>
        ))}
      </div>
    </div>
  )
}
