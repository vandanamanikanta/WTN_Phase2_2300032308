import { useEffect, useState } from 'react'
import { Activity, Award, Users, ClipboardList } from 'lucide-react'
import DashboardLayout from '../../components/layout/DashboardLayout'
import { Spinner, StatCard, Badge, formatDateTime } from '../../components/ui/Common'
import api, { extractError } from '../../api/client'

export default function AdminReportsPage() {
  const [stats, setStats] = useState(null)
  const [logs, setLogs] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    async function load() {
      try {
        const [sRes, lRes] = await Promise.all([
          api.get('/api/admin/stats'),
          api.get('/api/admin/audit-logs'),
        ])
        setStats(sRes.data.data)
        setLogs(lRes.data.data || [])
      } catch (err) {
        setError(extractError(err))
      } finally {
        setLoading(false)
      }
    }
    load()
  }, [])

  return (
    <DashboardLayout title="System Reports & Activity Logs">
      {loading ? (
        <Spinner />
      ) : error ? (
        <div className="rounded-lg border border-red-200 bg-red-50 p-4 text-sm text-red-700">{error}</div>
      ) : (
        <div className="space-y-6">
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
            <StatCard label="Total Accounts" value={stats.totalUsers} icon={Users} accent="navy" helper={`${stats.inactiveUsers} inactive`} />
            <StatCard label="Total Attempts" value={stats.totalAttempts} icon={ClipboardList} accent="blue" />
            <StatCard label="Avg Score" value={`${stats.averageScorePercentage}%`} icon={Award} accent="purple" />
            <StatCard label="Pass Percentage" value={`${stats.passPercentage}%`} icon={Activity} accent="green" />
          </div>

          <div className="card overflow-hidden">
            <div className="border-b border-slate-200 px-6 py-4">
              <h2 className="text-base font-bold text-slate-900">Recent Audit Log Events</h2>
              <p className="text-xs text-slate-500">Live platform activity persisted in MySQL `audit_logs`</p>
            </div>
            <div className="overflow-x-auto">
              <table className="w-full text-left text-sm">
                <thead className="bg-slate-50 text-xs font-semibold uppercase tracking-wider text-slate-500">
                  <tr>
                    <th className="px-5 py-3">Action</th>
                    <th className="px-5 py-3">Actor</th>
                    <th className="px-5 py-3">Role</th>
                    <th className="px-5 py-3">Details</th>
                    <th className="px-5 py-3">Timestamp</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {logs.map((l) => (
                    <tr key={l.id} className="hover:bg-slate-50/70">
                      <td className="px-5 py-3"><Badge variant="navy">{l.action}</Badge></td>
                      <td className="px-5 py-3 text-slate-700">{l.userEmail || 'system'}</td>
                      <td className="px-5 py-3 text-xs text-slate-500">{l.userRole?.replace('ROLE_', '') || '—'}</td>
                      <td className="px-5 py-3 text-slate-600">{l.details}</td>
                      <td className="px-5 py-3 text-xs text-slate-400">{formatDateTime(l.createdAt)}</td>
                    </tr>
                  ))}
                  {logs.length === 0 && (
                    <tr><td colSpan={5} className="py-10 text-center text-slate-500">No audit logs recorded yet.</td></tr>
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}
    </DashboardLayout>
  )
}
