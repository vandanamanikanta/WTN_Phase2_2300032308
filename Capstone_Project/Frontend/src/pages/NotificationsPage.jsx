import { useEffect, useState } from 'react'
import { Bell, CheckCheck, CheckCircle2, Clock, Award, Megaphone } from 'lucide-react'
import DashboardLayout from '../components/layout/DashboardLayout'
import { Spinner, EmptyState, Badge, formatDateTime } from '../components/ui/Common'
import api, { extractError } from '../api/client'
import { useToast } from '../context/ToastContext'

const TYPE_META = {
  EXAM_PUBLISHED: { icon: Megaphone, label: 'Exam Published', variant: 'navy' },
  EXAM_REMINDER: { icon: Clock, label: 'Reminder', variant: 'amber' },
  EXAM_SUBMITTED: { icon: CheckCircle2, label: 'Submitted', variant: 'blue' },
  RESULT_GENERATED: { icon: Award, label: 'Result Published', variant: 'green' },
  SYSTEM: { icon: Bell, label: 'System', variant: 'slate' },
}

export default function NotificationsPage() {
  const toast = useToast()
  const [items, setItems] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const load = async () => {
    setLoading(true)
    try {
      const { data } = await api.get('/api/notifications')
      setItems(data.data || [])
    } catch (err) {
      setError(extractError(err))
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { load() }, [])

  const markRead = async (id) => {
    try {
      await api.patch(`/api/notifications/${id}/read`)
      setItems((prev) => prev.map((n) => (n.id === id ? { ...n, isRead: true } : n)))
    } catch (err) {
      toast.error(extractError(err))
    }
  }

  const markAllRead = async () => {
    try {
      await api.post('/api/notifications/read-all')
      setItems((prev) => prev.map((n) => ({ ...n, isRead: true })))
      toast.success('All notifications marked as read')
    } catch (err) {
      toast.error(extractError(err))
    }
  }

  const unreadCount = items.filter((n) => !n.isRead).length

  return (
    <DashboardLayout title="Notifications">
      <div className="mb-6 flex flex-wrap items-center justify-between gap-3">
        <p className="text-sm text-slate-600">
          {unreadCount > 0 ? `You have ${unreadCount} unread notification${unreadCount > 1 ? 's' : ''}.` : 'All caught up!'}
        </p>
        {unreadCount > 0 && (
          <button onClick={markAllRead} className="btn-secondary">
            <CheckCheck className="h-4 w-4" /> Mark All Read
          </button>
        )}
      </div>

      {loading ? (
        <Spinner />
      ) : error ? (
        <div className="rounded-lg border border-red-200 bg-red-50 p-4 text-sm text-red-700">{error}</div>
      ) : items.length === 0 ? (
        <EmptyState icon={Bell} title="No notifications yet" description="Announcements, reminders, submissions, and result alerts will appear here." />
      ) : (
        <div className="space-y-3">
          {items.map((n) => {
            const meta = TYPE_META[n.type] || TYPE_META.SYSTEM
            const Icon = meta.icon
            return (
              <div
                key={n.id}
                className={`card flex flex-col gap-3 p-5 transition sm:flex-row sm:items-center sm:justify-between ${
                  !n.isRead ? 'border-l-4 border-l-navy-700 bg-navy-50/30' : ''
                }`}
              >
                <div className="flex items-start gap-3.5">
                  <div className="mt-0.5 flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-slate-100 text-navy-700">
                    <Icon className="h-5 w-5" />
                  </div>
                  <div>
                    <div className="flex flex-wrap items-center gap-2">
                      <h3 className="text-sm font-bold text-slate-900">{n.title}</h3>
                      <Badge variant={meta.variant}>{meta.label}</Badge>
                      {!n.isRead && <Badge variant="red">New</Badge>}
                    </div>
                    <p className="mt-1 text-sm text-slate-600">{n.message}</p>
                    <p className="mt-1.5 text-xs text-slate-400">{formatDateTime(n.createdAt)}</p>
                  </div>
                </div>
                {!n.isRead && (
                  <button onClick={() => markRead(n.id)} className="btn-secondary shrink-0 px-3 py-1.5 text-xs">
                    Mark Read
                  </button>
                )}
              </div>
            )
          })}
        </div>
      )}
    </DashboardLayout>
  )
}
