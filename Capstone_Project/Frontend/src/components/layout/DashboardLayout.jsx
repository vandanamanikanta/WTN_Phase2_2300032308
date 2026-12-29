import { useEffect, useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import {
  Bell,
  BookOpen,
  ClipboardList,
  GraduationCap,
  LayoutDashboard,
  LogOut,
  Menu,
  Users,
  BarChart3,
  Activity,
  History,
  X,
} from 'lucide-react'
import { useAuth } from '../../context/AuthContext'
import api from '../../api/client'

const NAV_ITEMS = {
  ROLE_ADMIN: [
    { to: '/admin', label: 'Dashboard', icon: LayoutDashboard, exact: true },
    { to: '/admin/users', label: 'User Management', icon: Users },
    { to: '/admin/exams', label: 'Examinations', icon: ClipboardList },
    { to: '/admin/questions', label: 'Question Bank', icon: BookOpen },
    { to: '/admin/reports', label: 'Activity & Reports', icon: Activity },
  ],
  ROLE_FACULTY: [
    { to: '/faculty', label: 'Dashboard', icon: LayoutDashboard, exact: true },
    { to: '/faculty/questions', label: 'Question Bank', icon: BookOpen },
    { to: '/faculty/exams', label: 'Examinations', icon: ClipboardList },
    { to: '/faculty/analytics', label: 'Results & Analytics', icon: BarChart3 },
  ],
  ROLE_STUDENT: [
    { to: '/student', label: 'Dashboard', icon: LayoutDashboard, exact: true },
    { to: '/student/exams', label: 'Examinations', icon: ClipboardList },
    { to: '/student/results', label: 'Results & History', icon: History },
  ],
}

export default function DashboardLayout({ children, title }) {
  const { user, logout } = useAuth()
  const location = useLocation()
  const navigate = useNavigate()
  const [sidebarOpen, setSidebarOpen] = useState(false)
  const [unread, setUnread] = useState(0)

  const items = NAV_ITEMS[user?.role] || []

  useEffect(() => {
    let mounted = true
    async function fetchUnread() {
      try {
        const { data } = await api.get('/api/notifications/unread-count')
        if (mounted) setUnread(data?.data?.count || 0)
      } catch {
        // notification service may still be starting
      }
    }
    fetchUnread()
    const timer = setInterval(fetchUnread, 30000)
    return () => {
      mounted = false
      clearInterval(timer)
    }
  }, [location.pathname])

  const handleLogout = async () => {
    await logout()
    navigate('/login')
  }

  const roleLabel = user?.role?.replace('ROLE_', '') || 'USER'
  const notifPath =
    user?.role === 'ROLE_ADMIN'
      ? '/admin/notifications'
      : user?.role === 'ROLE_FACULTY'
      ? '/faculty/notifications'
      : '/student/notifications'

  const NavLinks = () => (
    <nav className="flex-1 space-y-1 px-3 py-4">
      {items.map((item) => {
        const active = item.exact
          ? location.pathname === item.to
          : location.pathname.startsWith(item.to)
        const Icon = item.icon
        return (
          <Link
            key={item.to}
            to={item.to}
            onClick={() => setSidebarOpen(false)}
            className={`flex items-center gap-3 rounded-lg px-3.5 py-2.5 text-sm font-medium transition ${
              active
                ? 'bg-navy-700 text-white shadow-sm'
                : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
            }`}
          >
            <Icon className="h-4 w-4 shrink-0" />
            <span>{item.label}</span>
          </Link>
        )
      })}
      <Link
        to={notifPath}
        onClick={() => setSidebarOpen(false)}
        className={`flex items-center justify-between rounded-lg px-3.5 py-2.5 text-sm font-medium transition ${
          location.pathname === notifPath
            ? 'bg-navy-700 text-white shadow-sm'
            : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
        }`}
      >
        <span className="flex items-center gap-3">
          <Bell className="h-4 w-4 shrink-0" />
          Notifications
        </span>
        {unread > 0 && (
          <span className="rounded-full bg-red-500 px-2 py-0.5 text-[11px] font-bold text-white">
            {unread}
          </span>
        )}
      </Link>
    </nav>
  )

  return (
    <div className="flex min-h-screen bg-slate-50">
      {/* Desktop Sidebar */}
      <aside className="hidden w-64 shrink-0 flex-col border-r border-slate-200 bg-white lg:flex">
        <div className="flex h-16 items-center gap-2.5 border-b border-slate-200 px-5">
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-navy-700 text-white">
            <GraduationCap className="h-5 w-5" />
          </div>
          <div>
            <p className="text-sm font-extrabold tracking-tight text-slate-900">ExamSphere</p>
            <p className="text-[11px] font-semibold uppercase tracking-wider text-navy-600">
              {roleLabel} Portal
            </p>
          </div>
        </div>
        <NavLinks />
        <div className="border-t border-slate-200 p-4">
          <div className="mb-3 rounded-lg bg-slate-50 p-3">
            <p className="truncate text-sm font-semibold text-slate-900">{user?.fullName}</p>
            <p className="truncate text-xs text-slate-500">{user?.email}</p>
          </div>
          <button
            onClick={handleLogout}
            className="flex w-full items-center justify-center gap-2 rounded-lg border border-slate-200 px-3 py-2 text-sm font-medium text-slate-700 transition hover:bg-red-50 hover:text-red-700 hover:border-red-200"
          >
            <LogOut className="h-4 w-4" />
            Sign Out
          </button>
        </div>
      </aside>

      {/* Mobile Drawer */}
      {sidebarOpen && (
        <div className="fixed inset-0 z-40 flex lg:hidden">
          <div className="fixed inset-0 bg-slate-900/50" onClick={() => setSidebarOpen(false)} />
          <aside className="relative z-50 flex w-72 flex-col bg-white shadow-xl">
            <div className="flex h-16 items-center justify-between border-b border-slate-200 px-5">
              <span className="flex items-center gap-2 font-extrabold text-slate-900">
                <GraduationCap className="h-5 w-5 text-navy-700" /> ExamSphere
              </span>
              <button onClick={() => setSidebarOpen(false)} className="p-1 text-slate-500">
                <X className="h-5 w-5" />
              </button>
            </div>
            <NavLinks />
            <div className="border-t border-slate-200 p-4">
              <button onClick={handleLogout} className="btn-secondary w-full">
                <LogOut className="h-4 w-4" /> Sign Out
              </button>
            </div>
          </aside>
        </div>
      )}

      {/* Main Content */}
      <div className="flex min-w-0 flex-1 flex-col">
        <header className="sticky top-0 z-20 flex h-16 items-center justify-between border-b border-slate-200 bg-white/95 px-4 backdrop-blur sm:px-6 lg:px-8">
          <div className="flex items-center gap-3">
            <button
              onClick={() => setSidebarOpen(true)}
              className="rounded-lg p-2 text-slate-600 hover:bg-slate-100 lg:hidden"
            >
              <Menu className="h-5 w-5" />
            </button>
            <h1 className="text-lg font-bold text-slate-900 sm:text-xl">{title}</h1>
          </div>
          <div className="flex items-center gap-3">
            <Link
              to={notifPath}
              className="relative rounded-lg p-2 text-slate-600 transition hover:bg-slate-100"
              aria-label="Notifications"
            >
              <Bell className="h-5 w-5" />
              {unread > 0 && (
                <span className="absolute right-1 top-1 flex h-4 w-4 items-center justify-center rounded-full bg-red-500 text-[10px] font-bold text-white">
                  {unread > 9 ? '9+' : unread}
                </span>
              )}
            </Link>
            <div className="hidden text-right sm:block">
              <p className="text-sm font-semibold text-slate-900">{user?.fullName}</p>
              <p className="text-xs text-slate-500">{user?.department || roleLabel}</p>
            </div>
          </div>
        </header>

        <main className="flex-1 p-4 sm:p-6 lg:p-8">{children}</main>
      </div>
    </div>
  )
}
