const styles: Record<string, string> = {
  ACTIVE: 'bg-emerald-100 text-emerald-800',
  PENDING: 'bg-amber-100 text-amber-800',
  PENDING_CLAIM: 'bg-amber-100 text-amber-800',
  APPROVED: 'bg-emerald-100 text-emerald-800',
  REJECTED: 'bg-rose-100 text-rose-800',
  RETURNED: 'bg-sky-100 text-sky-800',
  CLOSED: 'bg-slate-200 text-slate-700',
  ARCHIVED: 'bg-slate-200 text-slate-600',
}

export function StatusBadge({ status }: { status: string }) {
  const style = styles[status] ?? 'bg-slate-100 text-slate-700'
  return (
    <span className={`inline-flex rounded-full px-2.5 py-0.5 text-xs font-semibold ${style}`}>
      {status.replaceAll('_', ' ')}
    </span>
  )
}
