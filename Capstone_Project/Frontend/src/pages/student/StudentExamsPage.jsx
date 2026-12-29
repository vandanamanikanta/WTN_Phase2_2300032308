import { useEffect, useState } from 'react'
import { useNavigate, useSearchParams, Link } from 'react-router-dom'
import { Clock, ClipboardList, PlayCircle, CheckCircle2, AlertTriangle, Eye } from 'lucide-react'
import DashboardLayout from '../../components/layout/DashboardLayout'
import { Spinner, EmptyState, Badge, Modal, formatDateTime, statusBadgeVariant } from '../../components/ui/Common'
import api, { extractError } from '../../api/client'
import { useToast } from '../../context/ToastContext'

export default function StudentExamsPage() {
  const navigate = useNavigate()
  const toast = useToast()
  const [searchParams, setSearchParams] = useSearchParams()
  const [exams, setExams] = useState([])
  const [attempts, setAttempts] = useState([])
  const [results, setResults] = useState([])
  const [tab, setTab] = useState('ALL')
  const [loading, setLoading] = useState(true)
  const [selectedExam, setSelectedExam] = useState(null)
  const [starting, setStarting] = useState(false)

  useEffect(() => {
    async function load() {
      try {
        const [eRes, aRes, rRes] = await Promise.all([
          api.get('/api/exams'),
          api.get('/api/attempts/my'),
          api.get('/api/results/my'),
        ])
        const examList = eRes.data.data || []
        setExams(examList)
        setAttempts(aRes.data.data || [])
        setResults(rRes.data.data || [])
        const startId = searchParams.get('start')
        if (startId) {
          const found = examList.find((e) => String(e.id) === startId)
          if (found) setSelectedExam(found)
          setSearchParams({})
        }
      } catch (err) {
        toast.error(extractError(err))
      } finally {
        setLoading(false)
      }
    }
    load()
  }, [searchParams, setSearchParams, toast])

  const attemptByExam = new Map(attempts.map((a) => [a.examId, a]))
  const resultByExam = new Map(results.map((r) => [r.examId, r]))

  const startExam = async (exam) => {
    setStarting(true)
    try {
      const { data } = await api.post(`/api/attempts/start/${exam.id}`)
      const attemptId = data.data.attemptId
      navigate(`/exam/${attemptId}`)
    } catch (err) {
      toast.error(extractError(err))
    } finally {
      setStarting(false)
    }
  }

  const filtered = exams.filter((ex) => {
    const att = attemptByExam.get(ex.id)
    const completed = att?.status === 'SUBMITTED' || att?.status === 'AUTO_SUBMITTED'
    if (tab === 'AVAILABLE') return ex.availability === 'AVAILABLE' && !completed
    if (tab === 'UPCOMING') return ex.availability === 'UPCOMING'
    if (tab === 'COMPLETED') return completed
    return true
  })

  return (
    <DashboardLayout title="Examinations">
      <div className="mb-6 flex flex-wrap gap-2">
        {[
          ['ALL', 'All Exams'],
          ['AVAILABLE', 'Available Now'],
          ['UPCOMING', 'Upcoming'],
          ['COMPLETED', 'Completed'],
        ].map(([key, label]) => (
          <button
            key={key}
            onClick={() => setTab(key)}
            className={`rounded-lg px-4 py-2 text-xs font-semibold transition ${
              tab === key
                ? 'bg-navy-700 text-white shadow-sm'
                : 'border border-slate-200 bg-white text-slate-600 hover:bg-slate-50'
            }`}
          >
            {label}
          </button>
        ))}
      </div>

      {loading ? (
        <Spinner />
      ) : filtered.length === 0 ? (
        <EmptyState icon={ClipboardList} title="No examinations in this category" description="Check back later or switch tabs to browse other examinations." />
      ) : (
        <div className="grid gap-4 lg:grid-cols-2">
          {filtered.map((ex) => {
            const att = attemptByExam.get(ex.id)
            const res = resultByExam.get(ex.id)
            const completed = att?.status === 'SUBMITTED' || att?.status === 'AUTO_SUBMITTED'
            const inProgress = att?.status === 'IN_PROGRESS'

            return (
              <div key={ex.id} className="card flex flex-col justify-between p-6">
                <div>
                  <div className="flex flex-wrap items-center gap-2">
                    <Badge variant="navy">{ex.subject}</Badge>
                    {completed ? (
                      <Badge variant="green">Completed</Badge>
                    ) : inProgress ? (
                      <Badge variant="amber">In Progress</Badge>
                    ) : (
                      <Badge variant={statusBadgeVariant(ex.availability)}>{ex.availability}</Badge>
                    )}
                  </div>
                  <h3 className="mt-2.5 text-lg font-bold text-slate-900">{ex.title}</h3>
                  {ex.description && <p className="mt-1.5 text-sm text-slate-600">{ex.description}</p>}

                  <div className="mt-4 grid grid-cols-3 gap-2 rounded-xl bg-slate-50 p-3 text-center text-xs">
                    <div>
                      <p className="text-slate-500">Duration</p>
                      <p className="mt-0.5 font-bold text-slate-900">{ex.durationMinutes} min</p>
                    </div>
                    <div>
                      <p className="text-slate-500">Questions</p>
                      <p className="mt-0.5 font-bold text-slate-900">{ex.questionCount}</p>
                    </div>
                    <div>
                      <p className="text-slate-500">Total Marks</p>
                      <p className="mt-0.5 font-bold text-slate-900">{ex.totalMarks}</p>
                    </div>
                  </div>
                  <p className="mt-3 text-xs text-slate-500">
                    Window: {formatDateTime(ex.startTime)} → {formatDateTime(ex.endTime)}
                  </p>
                </div>

                <div className="mt-5 flex items-center justify-between border-t border-slate-100 pt-4">
                  <span className="text-xs text-slate-500">Pass criteria: {ex.passingPercentage}%</span>
                  {completed && res ? (
                    <Link to={`/results/${res.id}`} className="btn-secondary px-4 py-2 text-xs">
                      <Eye className="h-4 w-4" /> View Result ({res.percentage}%)
                    </Link>
                  ) : ex.availability === 'AVAILABLE' || inProgress ? (
                    <button onClick={() => setSelectedExam(ex)} className="btn-primary px-4 py-2 text-xs">
                      <PlayCircle className="h-4 w-4" /> {inProgress ? 'Resume Exam' : 'View Instructions & Start'}
                    </button>
                  ) : ex.availability === 'UPCOMING' ? (
                    <span className="text-xs font-semibold text-amber-700">Opens soon</span>
                  ) : (
                    <span className="text-xs font-semibold text-slate-400">Window Closed</span>
                  )}
                </div>
              </div>
            )
          })}
        </div>
      )}

      {/* Instructions Modal */}
      <Modal open={Boolean(selectedExam)} onClose={() => setSelectedExam(null)} title={selectedExam?.title || 'Examination Instructions'}>
        {selectedExam && (
          <div className="space-y-5">
            <div className="grid grid-cols-3 gap-3 rounded-xl bg-slate-50 p-4 text-center text-sm">
              <div>
                <p className="text-xs text-slate-500">Duration</p>
                <p className="mt-0.5 flex items-center justify-center gap-1 font-bold text-navy-700">
                  <Clock className="h-4 w-4" /> {selectedExam.durationMinutes} min
                </p>
              </div>
              <div>
                <p className="text-xs text-slate-500">Total Marks</p>
                <p className="mt-0.5 font-bold text-slate-900">{selectedExam.totalMarks}</p>
              </div>
              <div>
                <p className="text-xs text-slate-500">Pass %</p>
                <p className="mt-0.5 font-bold text-emerald-700">{selectedExam.passingPercentage}%</p>
              </div>
            </div>

            <div>
              <h4 className="mb-2 text-sm font-bold text-slate-900">Examination Instructions</h4>
              <div className="whitespace-pre-line rounded-xl border border-slate-200 bg-white p-4 text-sm leading-relaxed text-slate-700">
                {selectedExam.instructions || 'Read each question carefully. The exam will automatically submit when the countdown timer expires.'}
              </div>
            </div>

            <div className="flex items-start gap-2.5 rounded-xl border border-amber-200 bg-amber-50 p-3.5 text-xs text-amber-900">
              <AlertTriangle className="mt-0.5 h-4 w-4 shrink-0 text-amber-600" />
              <span>
                The countdown timer is validated by the server. Once started, you must complete the exam before the timer reaches 00:00. Duplicate submissions are prevented.
              </span>
            </div>

            <div className="flex justify-end gap-3 border-t border-slate-100 pt-4">
              <button onClick={() => setSelectedExam(null)} className="btn-secondary">Cancel</button>
              <button onClick={() => startExam(selectedExam)} disabled={starting} className="btn-primary">
                <CheckCircle2 className="h-4 w-4" />
                {starting ? 'Starting...' : 'I Agree — Start Examination'}
              </button>
            </div>
          </div>
        )}
      </Modal>
    </DashboardLayout>
  )
}
