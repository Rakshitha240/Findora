import { ClipboardList, LogOut, PackageSearch, PlusCircle, Shield } from 'lucide-react'
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'

const navLink = ({ isActive }: { isActive: boolean }) =>
  `inline-flex items-center gap-2 rounded-lg px-3 py-2 text-sm font-medium transition ${
    isActive ? 'bg-indigo-100 text-indigo-700' : 'text-slate-600 hover:bg-slate-100'
  }`

export function Layout() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  return (
    <div className="min-h-screen">
      <header className="sticky top-0 z-10 border-b border-slate-200 bg-white/90 backdrop-blur">
        <div className="mx-auto flex max-w-6xl flex-wrap items-center justify-between gap-3 px-4 py-3">
          <Link to="/" className="flex items-center gap-2">
            <span className="grid h-9 w-9 place-items-center rounded-lg bg-indigo-600 text-white">
              <PackageSearch size={20} />
            </span>
            <span>
              <span className="block text-base font-bold leading-tight">Findora</span>
              <span className="block text-xs text-slate-500">Campus Lost &amp; Found</span>
            </span>
          </Link>

          <nav className="flex flex-wrap items-center gap-1">
            <NavLink to="/" end className={navLink}>
              <PackageSearch size={16} /> Browse
            </NavLink>
            <NavLink to="/report" className={navLink}>
              <PlusCircle size={16} /> Report item
            </NavLink>
            <NavLink to="/claims" className={navLink}>
              <ClipboardList size={16} /> My claims
            </NavLink>
            {user?.role === 'ADMIN' && (
              <NavLink to="/admin" className={navLink}>
                <Shield size={16} /> Admin
              </NavLink>
            )}
          </nav>

          <div className="flex items-center gap-3">
            <div className="text-right">
              <p className="text-sm font-semibold leading-tight">{user?.fullName}</p>
              <p className="text-xs uppercase tracking-wide text-slate-500">{user?.role}</p>
            </div>
            <button type="button" onClick={handleLogout} className="button-secondary px-3 py-2">
              <LogOut size={16} /> Logout
            </button>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-6xl px-4 py-8">
        <Outlet />
      </main>
    </div>
  )
}
