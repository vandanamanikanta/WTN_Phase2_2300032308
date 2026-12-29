import { useEffect, useState } from 'react'
import { useSearchParams, Link } from 'react-router-dom'
import { Award, Users, TrendingUp, BarChart3, Eye } from 'lucide-react'
import DashboardLayout from '../../components/layout/DashboardLayout'
import { Spinner, StatCard, EmptyState, Badge, formatDateTime, statusBadgeVariant } from '../../components/ui/Common'
import api, { extractError } from '../../api/client'
import { useToast } from '../../context/ToastContext'

export default function ExamAnalyticsPage() {
  const toast = useToast()
  const [searchParams, setSearchParams] = useSearchParams()
  const [exams, setExams] = useState([])
  const [selectedExamId, setSelectedExamId] = useState(searchParams.get('examId') || '')
  const [analytics, setAnalytics] = useState(null)
  const [loading, setLoading] = useState(true)
  const [analyticsLoading, setAnalyticsLoading] = useState(false)

  useEffect(() => {
    async function loadExams() {
      try {
        const { data } = await api.get('/api/exams')
        const list = data.data || []
        setExams(list)
        if (!selectedExamId && list.length > 0) {
          const published = list.find((e) => e.status === 'PUBLISHED') || list[0]
          setSelectedExamId(String(published.id))
        }
      } catch (err) {
        toast.error(extractError(err))
      } finally {
        setLoading(false)
      }
    }
    loadExams()
  }, [selectedExamId, toast])

  useEffect(() => {
    if (!selectedExamId) return
    async function loadAnalytics() {
      setAnalyticsLoading(true)
      try {
        const { data } = await api.get(`/api/results/exam/${selectedExamId}/analytics`)
        setAnalytics(data.data)
      } catch (err) {
        toast.error(extractError(err))
        setAnalytics(null)
      } finally {
        setAnalyticsLoading(false)
      }
    }
    loadAnalytics()
  }, [selectedExamId, toast])

  const handleSelect = (id) => {
    setSelectedExamId(id)
    setSearchParams({ examId: id })
  }

  const maxBucket = analytics
    ? Math.max(1, ...Object.values(analytics.scoreDistribution || {}))
    : 1

  return (
    <DashboardLayout title="Results & Performance Analytics">
      {loading ? (
        <Spinner />
      ) : exams.length === 0 ? (
        <EmptyState icon={BarChart3} title="No examinations available" description="Create and publish an examination to view student performance analytics." />
      ) : (
        <div className="space-y-6">
          <div className="card flex flex-col gap-3 p-5 sm:flex-row sm:items-center sm:justify-between">
            <div>
              <h2 className="text-sm font-bold text-slate-900">Select Examination</h2>
              <p className="text-xs text-slate-500">Analyze student scores, pass rate, and distribution</p>
            </div>
            <select
              className="input-field max-w-md"
              value={selectedExamId}
              onChange={(e) => handleSelect(e.target.value)}
            >
              {exams.map((ex) => (
                <option key={ex.id} value={ex.id}>
                  {ex.title} ({ex.status})
                </option>
              ))}
            </select>
          </div>

          {analyticsLoading ? (
            <Spinner />
          ) : analytics && (
            <>
              <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
                <StatCard label="Submissions" value={analytics.totalSubmissions} icon={Users} accent="navy" helper={`${analytics.passCount} passed · ${analytics.failCount} failed`} />
                <StatCard label="Pass Percentage" value={`${analytics.passPercentage}%`} icon={Award} accent="green" />
                <StatCard label="Highest Marks" value={`${analytics.highestMarks} / ${analytics.totalMarks}`} icon={TrendingUp} accent="blue" />
                <StatCard label="Average Marks" value={`${analytics.averageMarks} (${analytics.averagePercentage}%)`} icon={BarChart3} accent="purple" helper={`Lowest: ${analytics.lowestMarks}`} />
              </div>

              {/* Score Distribution */}
              <div className="card p-6">
                <h3 className="text-base font-bold text-slate-900">Score Distribution</h3>
                <div className="mt-5 grid grid-cols-2 gap-4 sm:grid-cols-4">
                  {Object.entries(analytics.scoreDistribution || {}).map(([bucket, count]) => (
                    <div key={bucket} className="rounded-xl bg-slate-50 p-4">
                      <div className="mb-2 flex h-24 items-end">
                        <div
                          className="w-full rounded-t-lg bg-navy-600 transition-all"
                          style={{ height: `${Math.max(8, (count / maxBucket) * 100)}%` }}
                        />
                      </div>
                      <p className="text-sm font-bold text-slate-900">{count} student{count !== 1 ? 's' : ''}</p>
                      <p className="text-xs text-slate-500">{bucket}</p>
                    </div>
                  ))}
                </div>
              </div>

              {/* Student Results Table */}
              <div className="card overflow-hidden">
                <div className="border-b border-slate-200 px-6 py-4">
                  <h3 className="text-base font-bold text-slate-900">Student-Wise Results</h3>
                </div>
                {analytics.results?.length === 0 ? (
                  <p className="py-10 text-center text-sm text-slate-500">No students have submitted this examination yet.</p>
                ) : (
                  <div className="overflow-x-auto">
                    <table className="w-full text-left text-sm">
                      <thead className="bg-slate-50 text-xs font-semibold uppercase tracking-wider text-slate-500">
                        <tr>
                          <th className="px-6 py-3">Student</th>
                          <th className="px-6 py-3">Roll No.</th>
                          <th className="px-6 py-3">Obtained / Total</th>
                          <th className="px-6 py-3">Percentage</th>
                          <th className="px-6 py-3">Status</th>
                          <th className="px-6 py-3">Evaluated At</th>
                          <th className="px-6 py-3 text-right">Details</th>
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-slate-100">
                        {analytics.results.map((r) => (
                          <tr key={r.id} className="hover:bg-slate-50/70">
                            <td className="px-6 py-3.5">
                              <p className="font-semibold text-slate-900">{r.studentName}</p>
                              <p className="text-xs text-slate-500">{r.studentEmail}</p>
                            </td>
                            <td className="px-6 py-3.5 font-mono text-xs text-slate-600">{r.rollNumber || '—'}</td>
                            <td className="px-6 py-3.5 font-semibold text-slate-900">{r.obtainedMarks} / {r.totalMarks}</td>
                            <td className="px-6 py-3.5 font-bold text-navy-700">{r.percentage}%</td>
                            <td className="px-6 py-3.5"><Badge variant={statusBadgeVariant(r.status)}>{r.status}</Badge></td>
                            <td className="px-6 py-3.5 text-xs text-slate-500">{formatDateTime(r.evaluatedAt)}</td>
                            <td className="px-6 py-3.5 text-right">
                              <Link to={`/results/${r.id}`} className="inline-flex items-center gap-1 text-xs font-semibold text-navy-700 hover:underline">
                                <Eye className="h-3.5 w-3.5" /> Review
                              </Link>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </div>
            </>
          )}
        </div>
      )}
    </DashboardLayout>
  )
}
