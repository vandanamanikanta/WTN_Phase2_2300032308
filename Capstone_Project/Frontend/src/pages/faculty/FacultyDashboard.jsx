import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { BookOpen, ClipboardList, CheckCircle2, FileEdit, Plus, BarChart3, ArrowRight } from 'lucide-react'
import DashboardLayout from '../../components/layout/DashboardLayout'
import { StatCard, Spinner, Badge, formatDateTime, statusBadgeVariant } from '../../components/ui/Common'
import api, { extractError } from '../../api/client'
import { useAuth } from '../../context/AuthContext'

export default function FacultyDashboard() {
  const { user } = useAuth()
  const [examStats, setExamStats] = useState({ totalExams: 0, publishedExams: 0, draftExams: 0, archivedExams: 0 })
  const [qStats, setQStats] = useState({ totalQuestions: 0, subjects: [] })
  const [exams, setExams] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    async function load() {
      try {
        const [es, qs, exList] = await Promise.all([
          api.get('/api/exams/stats'),
          api.get('/api/questions/stats'),
          api.get('/api/exams'),
        ])
        setExamStats(es.data.data || {})
        setQStats(qs.data.data || {})
        setExams(exList.data.data || [])
      } catch (err) {
        setError(extractError(err))
      } finally {
        setLoading(false)
      }
    }
    load()
  }, [])

  return (
    <DashboardLayout title="Faculty Dashboard">
      {loading ? (
        <Spinner />
      ) : error ? (
        <div className="rounded-lg border border-red-200 bg-red-50 p-4 text-sm text-red-700">{error}</div>
      ) : (
        <div className="space-y-6">
          <div className="card flex flex-col gap-4 bg-gradient-to-r from-navy-800 to-navy-700 p-6 text-white sm:flex-row sm:items-center sm:justify-between">
            <div>
              <h2 className="text-xl font-bold">Welcome, {user?.fullName}</h2>
              <p className="mt-1 text-sm text-blue-100">
                Manage your question bank, schedule assessments, and analyze student performance.
              </p>
            </div>
            <div className="flex flex-wrap gap-2.5">
              <Link to="/faculty/questions" className="inline-flex items-center gap-2 rounded-lg bg-white/15 px-4 py-2 text-sm font-semibold text-white transition hover:bg-white/25">
                <Plus className="h-4 w-4" /> Add Question
              </Link>
              <Link to="/faculty/exams" className="inline-flex items-center gap-2 rounded-lg bg-white px-4 py-2 text-sm font-semibold text-navy-800 transition hover:bg-slate-100">
                <Plus className="h-4 w-4" /> Create Exam
              </Link>
            </div>
          </div>

          <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
            <StatCard label="Total Examinations" value={examStats.totalExams} icon={ClipboardList} accent="navy" />
            <StatCard label="Published Exams" value={examStats.publishedExams} icon={CheckCircle2} accent="green" />
            <StatCard label="Draft Exams" value={examStats.draftExams} icon={FileEdit} accent="amber" />
            <StatCard
              label="Total Questions"
              value={qStats.totalQuestions}
              icon={BookOpen}
              accent="blue"
              helper={`${qStats.subjects?.length || 0} subject(s)`}
            />
          </div>

          <div className="card overflow-hidden">
            <div className="flex items-center justify-between border-b border-slate-200 px-6 py-4">
              <h3 className="text-base font-bold text-slate-900">Recent Examinations</h3>
              <Link to="/faculty/exams" className="flex items-center gap-1 text-xs font-semibold text-navy-700 hover:underline">
                Manage All <ArrowRight className="h-3.5 w-3.5" />
              </Link>
            </div>
            {exams.length === 0 ? (
              <p className="py-10 text-center text-sm text-slate-500">
                No examinations created yet. Click &ldquo;Create Exam&rdquo; to get started.
              </p>
            ) : (
              <div className="overflow-x-auto">
                <table className="w-full text-left text-sm">
                  <thead className="bg-slate-50 text-xs font-semibold uppercase tracking-wider text-slate-500">
                    <tr>
                      <th className="px-6 py-3">Examination</th>
                      <th className="px-6 py-3">Subject</th>
                      <th className="px-6 py-3">Questions</th>
                      <th className="px-6 py-3">Marks</th>
                      <th className="px-6 py-3">Schedule</th>
                      <th className="px-6 py-3">Status</th>
                      <th className="px-6 py-3 text-right">Analytics</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100">
                    {exams.slice(0, 6).map((ex) => (
                      <tr key={ex.id} className="hover:bg-slate-50/70">
                        <td className="px-6 py-3.5 font-semibold text-slate-900">{ex.title}</td>
                        <td className="px-6 py-3.5 text-slate-600">{ex.subject}</td>
                        <td className="px-6 py-3.5 text-slate-600">{ex.questionCount}</td>
                        <td className="px-6 py-3.5 font-medium text-slate-700">{ex.totalMarks}</td>
                        <td className="px-6 py-3.5 text-xs text-slate-500">{formatDateTime(ex.startTime)}</td>
                        <td className="px-6 py-3.5">
                          <Badge variant={statusBadgeVariant(ex.status)}>{ex.status}</Badge>
                        </td>
                        <td className="px-6 py-3.5 text-right">
                          <Link to={`/faculty/analytics?examId=${ex.id}`} className="inline-flex items-center gap-1 text-xs font-semibold text-navy-700 hover:underline">
                            <BarChart3 className="h-3.5 w-3.5" /> View
                          </Link>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </div>
      )}
    </DashboardLayout>
  )
}
