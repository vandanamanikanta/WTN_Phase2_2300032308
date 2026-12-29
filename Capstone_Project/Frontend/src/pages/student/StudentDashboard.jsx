import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { ClipboardList, Clock, CheckCircle2, Award, ArrowRight, Calendar } from 'lucide-react'
import DashboardLayout from '../../components/layout/DashboardLayout'
import { StatCard, Spinner, Badge, formatDateTime, statusBadgeVariant } from '../../components/ui/Common'
import api, { extractError } from '../../api/client'
import { useAuth } from '../../context/AuthContext'

export default function StudentDashboard() {
  const { user } = useAuth()
  const [exams, setExams] = useState([])
  const [attempts, setAttempts] = useState([])
  const [results, setResults] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    async function load() {
      try {
        const [eRes, aRes, rRes] = await Promise.all([
          api.get('/api/exams'),
          api.get('/api/attempts/my'),
          api.get('/api/results/my'),
        ])
        setExams(eRes.data.data || [])
        setAttempts(aRes.data.data || [])
        setResults(rRes.data.data || [])
      } catch (err) {
        setError(extractError(err))
      } finally {
        setLoading(false)
      }
    }
    load()
  }, [])

  const attemptByExam = new Map(attempts.map((a) => [a.examId, a]))
  const availableExams = exams.filter((e) => e.availability === 'AVAILABLE' && attemptByExam.get(e.id)?.status !== 'SUBMITTED' && attemptByExam.get(e.id)?.status !== 'AUTO_SUBMITTED')
  const upcomingExams = exams.filter((e) => e.availability === 'UPCOMING')
  const avgPct = results.length
    ? (results.reduce((sum, r) => sum + Number(r.percentage || 0), 0) / results.length).toFixed(1)
    : '0.0'

  return (
    <DashboardLayout title="Student Dashboard">
      {loading ? (
        <Spinner />
      ) : error ? (
        <div className="rounded-lg border border-red-200 bg-red-50 p-4 text-sm text-red-700">{error}</div>
      ) : (
        <div className="space-y-6">
          <div className="card bg-gradient-to-r from-navy-800 to-navy-700 p-6 text-white">
            <h2 className="text-xl font-bold">Welcome back, {user?.fullName}</h2>
            <p className="mt-1 text-sm text-blue-100">
              {user?.department ? `${user.department} · ` : ''}{user?.rollNumber ? `Roll No: ${user.rollNumber}` : 'Ready for your next assessment'}
            </p>
          </div>

          <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
            <StatCard label="Available Now" value={availableExams.length} icon={ClipboardList} accent="green" />
            <StatCard label="Upcoming Exams" value={upcomingExams.length} icon={Calendar} accent="amber" />
            <StatCard label="Completed Exams" value={results.length} icon={CheckCircle2} accent="navy" />
            <StatCard label="Average Score" value={`${avgPct}%`} icon={Award} accent="blue" />
          </div>

          <div className="grid gap-6 lg:grid-cols-2">
            {/* Available Examinations */}
            <div className="card p-6">
              <div className="mb-4 flex items-center justify-between">
                <h3 className="text-base font-bold text-slate-900">Available Examinations</h3>
                <Link to="/student/exams" className="text-xs font-semibold text-navy-700 hover:underline">View All</Link>
              </div>
              {availableExams.length === 0 ? (
                <p className="py-8 text-center text-sm text-slate-500">No examinations are open right now.</p>
              ) : (
                <div className="space-y-3">
                  {availableExams.slice(0, 4).map((ex) => {
                    const existing = attemptByExam.get(ex.id)
                    return (
                      <div key={ex.id} className="flex flex-col gap-3 rounded-xl border border-slate-200 p-4 sm:flex-row sm:items-center sm:justify-between">
                        <div>
                          <div className="flex items-center gap-2">
                            <Badge variant="navy">{ex.subject}</Badge>
                            {existing?.status === 'IN_PROGRESS' && <Badge variant="amber">In Progress</Badge>}
                          </div>
                          <h4 className="mt-1.5 text-sm font-bold text-slate-900">{ex.title}</h4>
                          <p className="mt-0.5 flex items-center gap-3 text-xs text-slate-500">
                            <span className="flex items-center gap-1"><Clock className="h-3.5 w-3.5" /> {ex.durationMinutes} min</span>
                            <span>{ex.questionCount} questions</span>
                            <span>{ex.totalMarks} marks</span>
                          </p>
                        </div>
                        <Link to={`/student/exams?start=${ex.id}`} className="btn-primary shrink-0 px-4 py-2 text-xs">
                          {existing?.status === 'IN_PROGRESS' ? 'Resume' : 'Start Exam'} <ArrowRight className="h-3.5 w-3.5" />
                        </Link>
                      </div>
                    )
                  })}
                </div>
              )}
            </div>

            {/* Recent Results */}
            <div className="card p-6">
              <div className="mb-4 flex items-center justify-between">
                <h3 className="text-base font-bold text-slate-900">Recent Results</h3>
                <Link to="/student/results" className="text-xs font-semibold text-navy-700 hover:underline">Full History</Link>
              </div>
              {results.length === 0 ? (
                <p className="py-8 text-center text-sm text-slate-500">Complete an examination to view your results here.</p>
              ) : (
                <div className="divide-y divide-slate-100">
                  {results.slice(0, 5).map((r) => (
                    <Link
                      key={r.id}
                      to={`/results/${r.id}`}
                      className="flex items-center justify-between gap-3 py-3 transition hover:bg-slate-50 px-2 rounded-lg"
                    >
                      <div>
                        <p className="text-sm font-semibold text-slate-900">{r.examTitle}</p>
                        <p className="text-xs text-slate-500">{formatDateTime(r.evaluatedAt)}</p>
                      </div>
                      <div className="text-right">
                        <p className="text-sm font-bold text-slate-900">{r.obtainedMarks}/{r.totalMarks} ({r.percentage}%)</p>
                        <Badge variant={statusBadgeVariant(r.status)}>{r.status}</Badge>
                      </div>
                    </Link>
                  ))}
                </div>
              )}
            </div>
          </div>

          {upcomingExams.length > 0 && (
            <div className="card p-6">
              <h3 className="mb-3 text-base font-bold text-slate-900">Upcoming Examinations</h3>
              <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
                {upcomingExams.map((ex) => (
                  <div key={ex.id} className="rounded-xl border border-slate-200 bg-slate-50 p-4">
                    <Badge variant="amber">Upcoming</Badge>
                    <h4 className="mt-2 text-sm font-bold text-slate-900">{ex.title}</h4>
                    <p className="mt-1 text-xs text-slate-500">Starts: {formatDateTime(ex.startTime)}</p>
                    <p className="text-xs text-slate-500">{ex.durationMinutes} min · {ex.totalMarks} marks</p>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>
      )}
    </DashboardLayout>
  )
}
