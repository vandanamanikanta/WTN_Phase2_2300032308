import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import {
  Users,
  UserCheck,
  ClipboardList,
  BookOpen,
  Award,
  Activity,
  ArrowRight,
  CheckCircle2,
} from 'lucide-react'
import DashboardLayout from '../../components/layout/DashboardLayout'
import { StatCard, Spinner, Badge, formatDateTime } from '../../components/ui/Common'
import api, { extractError } from '../../api/client'

export default function AdminDashboard() {
  const [stats, setStats] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    async function load() {
      try {
        const { data } = await api.get('/api/admin/stats')
        setStats(data.data)
      } catch (err) {
        setError(extractError(err))
      } finally {
        setLoading(false)
      }
    }
    load()
  }, [])

  return (
    <DashboardLayout title="Administrator Dashboard">
      {loading ? (
        <Spinner />
      ) : error ? (
        <div className="rounded-lg border border-red-200 bg-red-50 p-4 text-sm text-red-700">{error}</div>
      ) : (
        <div className="space-y-6">
          <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
            <StatCard
              label="Total Students"
              value={stats.totalStudents}
              icon={Users}
              accent="navy"
              helper={`${stats.activeUsers} active accounts overall`}
            />
            <StatCard
              label="Total Faculty"
              value={stats.totalFaculty}
              icon={UserCheck}
              accent="blue"
              helper={`${stats.totalAdmins} administrator(s)`}
            />
            <StatCard
              label="Total Examinations"
              value={stats.totalExams}
              icon={ClipboardList}
              accent="purple"
              helper={`${stats.publishedExams} published · ${stats.draftExams} draft`}
            />
            <StatCard
              label="Total Questions"
              value={stats.totalQuestions}
              icon={BookOpen}
              accent="green"
              helper={`${stats.totalAttempts} exam attempt(s)`}
            />
          </div>

          <div className="grid gap-6 lg:grid-cols-3">
            {/* Platform Examination Performance */}
            <div className="card p-6 lg:col-span-1">
              <div className="flex items-center justify-between">
                <h2 className="text-base font-bold text-slate-900">Examination Outcomes</h2>
                <Award className="h-5 w-5 text-navy-600" />
              </div>
              <div className="mt-5 space-y-4">
                <div>
                  <div className="flex justify-between text-sm">
                    <span className="font-medium text-slate-600">Overall Pass Rate</span>
                    <span className="font-bold text-emerald-700">{stats.passPercentage}%</span>
                  </div>
                  <div className="mt-2 h-2.5 overflow-hidden rounded-full bg-slate-100">
                    <div
                      className="h-full rounded-full bg-emerald-500 transition-all"
                      style={{ width: `${Math.min(100, stats.passPercentage || 0)}%` }}
                    />
                  </div>
                </div>
                <div>
                  <div className="flex justify-between text-sm">
                    <span className="font-medium text-slate-600">Average Score</span>
                    <span className="font-bold text-navy-700">{stats.averageScorePercentage}%</span>
                  </div>
                  <div className="mt-2 h-2.5 overflow-hidden rounded-full bg-slate-100">
                    <div
                      className="h-full rounded-full bg-navy-600 transition-all"
                      style={{ width: `${Math.min(100, stats.averageScorePercentage || 0)}%` }}
                    />
                  </div>
                </div>
                <div className="grid grid-cols-2 gap-3 border-t border-slate-100 pt-4">
                  <div className="rounded-lg bg-slate-50 p-3">
                    <p className="text-xs text-slate-500">Evaluated Results</p>
                    <p className="mt-1 text-xl font-bold text-slate-900">{stats.totalResults}</p>
                  </div>
                  <div className="rounded-lg bg-emerald-50 p-3">
                    <p className="text-xs text-emerald-700">Passed</p>
                    <p className="mt-1 text-xl font-bold text-emerald-800">{stats.passedResults}</p>
                  </div>
                </div>
                <Link to="/admin/users" className="btn-primary w-full">
                  Manage Users <ArrowRight className="h-4 w-4" />
                </Link>
              </div>
            </div>

            {/* Recent Platform Activities */}
            <div className="card p-6 lg:col-span-2">
              <div className="mb-4 flex items-center justify-between">
                <h2 className="flex items-center gap-2 text-base font-bold text-slate-900">
                  <Activity className="h-5 w-5 text-navy-600" /> Recent Platform Activity
                </h2>
                <Link to="/admin/reports" className="text-xs font-semibold text-navy-700 hover:underline">
                  View Full Log
                </Link>
              </div>
              {stats.recentActivities?.length ? (
                <div className="divide-y divide-slate-100">
                  {stats.recentActivities.slice(0, 8).map((act) => (
                    <div key={act.id} className="flex items-start justify-between gap-4 py-3">
                      <div className="flex items-start gap-3">
                        <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0 text-emerald-600" />
                        <div>
                          <div className="flex flex-wrap items-center gap-2">
                            <Badge variant="navy">{act.action}</Badge>
                            {act.userEmail && <span className="text-xs font-medium text-slate-600">{act.userEmail}</span>}
                          </div>
                          <p className="mt-1 text-sm text-slate-700">{act.details}</p>
                        </div>
                      </div>
                      <span className="shrink-0 text-xs text-slate-400">{formatDateTime(act.createdAt)}</span>
                    </div>
                  ))}
                </div>
              ) : (
                <p className="py-8 text-center text-sm text-slate-500">No platform activity recorded yet.</p>
              )}
            </div>
          </div>
        </div>
      )}
    </DashboardLayout>
  )
}
