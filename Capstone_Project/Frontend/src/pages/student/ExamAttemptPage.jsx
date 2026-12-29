import { useEffect, useState, useRef, useCallback } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import {
  ChevronLeft,
  ChevronRight,
  Clock,
  Flag,
  Send,
  AlertTriangle,
  CheckCircle2,
  GraduationCap,
} from 'lucide-react'
import api, { extractError } from '../../api/client'
import { Spinner, Badge, Modal } from '../../components/ui/Common'
import { useToast } from '../../context/ToastContext'

function formatTimer(secs) {
  const s = Math.max(0, Math.floor(secs))
  const h = Math.floor(s / 3600)
  const m = Math.floor((s % 3600) / 60)
  const sec = s % 60
  const pad = (n) => String(n).padStart(2, '0')
  return h > 0 ? `${pad(h)}:${pad(m)}:${pad(sec)}` : `${pad(m)}:${pad(sec)}`
}

export default function ExamAttemptPage() {
  const { attemptId } = useParams()
  const navigate = useNavigate()
  const toast = useToast()

  const [session, setSession] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [currentIdx, setCurrentIdx] = useState(0)
  const [answersMap, setAnswersMap] = useState({})
  const [remainingSecs, setRemainingSecs] = useState(null)
  const [saving, setSaving] = useState(false)
  const [confirmOpen, setConfirmOpen] = useState(false)
  const [submitting, setSubmitting] = useState(false)
  const autoSubmitTriggered = useRef(false)

  useEffect(() => {
    async function loadSession() {
      try {
        const { data } = await api.get(`/api/attempts/${attemptId}`)
        const s = data.data
        if (s.status !== 'IN_PROGRESS') {
          toast.info('This examination has already been submitted.')
          navigate('/student/results', { replace: true })
          return
        }
        setSession(s)
        setCurrentIdx(Math.min(s.currentQuestionIndex || 0, Math.max(0, (s.questions?.length || 1) - 1)))
        setRemainingSecs(s.remainingSeconds)
        const map = {}
        for (const a of s.answers || []) {
          map[a.questionId] = {
            selectedOptionKey: a.selectedOptionKey || '',
            programmingAnswer: a.programmingAnswer || '',
            markedForReview: Boolean(a.markedForReview),
          }
        }
        setAnswersMap(map)
      } catch (err) {
        setError(extractError(err))
      } finally {
        setLoading(false)
      }
    }
    loadSession()
  }, [attemptId, navigate, toast])

  const submitExam = useCallback(async (isAuto = false) => {
    if (submitting) return
    setSubmitting(true)
    setConfirmOpen(false)
    try {
      const { data } = await api.post(`/api/attempts/${attemptId}/submit`, { autoSubmitted: isAuto })
      const result = data.data
      toast.success(isAuto ? 'Time expired! Examination auto-submitted.' : 'Examination submitted and evaluated!')
      if (result?.resultId) {
        navigate(`/results/${result.resultId}`, { replace: true })
      } else {
        navigate('/student/results', { replace: true })
      }
    } catch (err) {
      toast.error(extractError(err))
      setSubmitting(false)
    }
  }, [attemptId, navigate, submitting, toast])

  // Countdown timer driven by server remainingSeconds
  useEffect(() => {
    if (remainingSecs === null || !session) return
    if (remainingSecs <= 0) {
      if (!autoSubmitTriggered.current) {
        autoSubmitTriggered.current = true
        submitExam(true)
      }
      return
    }
    const timer = setInterval(() => {
      setRemainingSecs((prev) => (prev !== null ? Math.max(0, prev - 1) : 0))
    }, 1000)
    return () => clearInterval(timer)
  }, [remainingSecs, session, submitExam])

  const persistAnswer = async (questionId, patch, nextIndex = currentIdx) => {
    setAnswersMap((prev) => ({
      ...prev,
      [questionId]: {
        selectedOptionKey: prev[questionId]?.selectedOptionKey || '',
        programmingAnswer: prev[questionId]?.programmingAnswer || '',
        markedForReview: Boolean(prev[questionId]?.markedForReview),
        ...patch,
      },
    }))
    setSaving(true)
    try {
      const { data } = await api.put(`/api/attempts/${attemptId}/answers`, {
        questionId,
        ...patch,
        currentQuestionIndex: nextIndex,
      })
      if (typeof data?.data?.remainingSeconds === 'number') {
        setRemainingSecs(data.data.remainingSeconds)
      }
    } catch (err) {
      const msg = extractError(err)
      toast.error(msg)
      if (msg.toLowerCase().includes('expired') || msg.toLowerCase().includes('submitted')) {
        navigate('/student/results', { replace: true })
      }
    } finally {
      setSaving(false)
    }
  }

  if (loading) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-slate-50">
        <Spinner label="Preparing your examination..." />
      </div>
    )
  }

  if (error || !session) {
    return (
      <div className="flex min-h-screen flex-col items-center justify-center bg-slate-50 p-6 text-center">
        <div className="card max-w-md p-8">
          <AlertTriangle className="mx-auto h-10 w-10 text-red-500" />
          <h2 className="mt-3 text-lg font-bold text-slate-900">Unable to load examination</h2>
          <p className="mt-2 text-sm text-slate-600">{error}</p>
          <button onClick={() => navigate('/student/exams')} className="btn-primary mt-5">
            Back to Examinations
          </button>
        </div>
      </div>
    )
  }

  const questions = session.questions || []
  const q = questions[currentIdx]
  const currentAns = answersMap[q?.id] || { selectedOptionKey: '', programmingAnswer: '', markedForReview: false }

  const isAnswered = (qid) => {
    const a = answersMap[qid]
    return Boolean(a && ((a.selectedOptionKey && a.selectedOptionKey.trim()) || (a.programmingAnswer && a.programmingAnswer.trim())))
  }

  const answeredCount = questions.filter((item) => isAnswered(item.id)).length
  const markedCount = questions.filter((item) => answersMap[item.id]?.markedForReview).length
  const unansweredCount = questions.length - answeredCount
  const progressPct = questions.length ? Math.round((answeredCount / questions.length) * 100) : 0
  const lowTime = remainingSecs !== null && remainingSecs <= 120

  return (
    <div className="min-h-screen bg-slate-100">
      {/* Distraction-free Top Bar */}
      <header className="sticky top-0 z-30 border-b border-slate-200 bg-white shadow-sm">
        <div className="mx-auto flex h-16 max-w-7xl items-center justify-between gap-4 px-4 sm:px-6">
          <div className="flex min-w-0 items-center gap-3">
            <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-xl bg-navy-700 text-white">
              <GraduationCap className="h-5 w-5" />
            </div>
            <div className="min-w-0">
              <h1 className="truncate text-sm font-bold text-slate-900 sm:text-base">{session.examTitle}</h1>
              <p className="truncate text-xs text-slate-500">
                {session.subject} · {session.totalMarks} marks · {saving ? 'Saving...' : 'All changes saved'}
              </p>
            </div>
          </div>

          <div className="flex items-center gap-3">
            <div
              className={`flex items-center gap-2 rounded-xl px-4 py-2 font-mono text-sm font-extrabold shadow-sm sm:text-base ${
                lowTime ? 'animate-pulse bg-red-600 text-white' : 'bg-navy-900 text-white'
              }`}
            >
              <Clock className="h-4 w-4" />
              {formatTimer(remainingSecs ?? 0)}
            </div>
            <button
              onClick={() => setConfirmOpen(true)}
              disabled={submitting}
              className="btn-primary bg-emerald-600 hover:bg-emerald-700"
            >
              <Send className="h-4 w-4" />
              <span className="hidden sm:inline">Submit Exam</span>
            </button>
          </div>
        </div>
        {/* Progress bar */}
        <div className="h-1 w-full bg-slate-200">
          <div className="h-full bg-emerald-500 transition-all duration-300" style={{ width: `${progressPct}%` }} />
        </div>
      </header>

      <div className="mx-auto grid max-w-7xl gap-6 p-4 sm:p-6 lg:grid-cols-4">
        {/* Question Panel */}
        <div className="lg:col-span-3">
          {q && (
            <div className="card p-6 sm:p-8">
              <div className="flex flex-wrap items-center justify-between gap-3 border-b border-slate-100 pb-4">
                <div className="flex flex-wrap items-center gap-2">
                  <span className="rounded-lg bg-navy-700 px-3 py-1 text-xs font-bold text-white">
                    Question {currentIdx + 1} of {questions.length}
                  </span>
                  <Badge variant="slate">{q.topic}</Badge>
                  <Badge variant="blue">{q.marks} mark{Number(q.marks) !== 1 ? 's' : ''}</Badge>
                  {q.questionType === 'PROGRAMMING' && <Badge variant="purple">Programming</Badge>}
                </div>
                <button
                  onClick={() => persistAnswer(q.id, { markedForReview: !currentAns.markedForReview })}
                  className={`inline-flex items-center gap-1.5 rounded-lg border px-3 py-1.5 text-xs font-semibold transition ${
                    currentAns.markedForReview
                      ? 'border-amber-400 bg-amber-50 text-amber-800'
                      : 'border-slate-200 text-slate-600 hover:bg-slate-50'
                  }`}
                >
                  <Flag className="h-3.5 w-3.5" />
                  {currentAns.markedForReview ? 'Marked for Review' : 'Mark for Review'}
                </button>
              </div>

              <h2 className="mt-6 text-lg font-semibold leading-relaxed text-slate-900">
                {q.questionText}
              </h2>

              {q.questionType === 'MCQ' ? (
                <div className="mt-6 space-y-3">
                  {(q.options || []).map((opt) => {
                    const selected = currentAns.selectedOptionKey === opt.optionKey
                    return (
                      <button
                        key={opt.optionKey}
                        type="button"
                        onClick={() => persistAnswer(q.id, { selectedOptionKey: opt.optionKey })}
                        className={`flex w-full items-center gap-4 rounded-xl border-2 px-5 py-4 text-left text-sm transition ${
                          selected
                            ? 'border-navy-700 bg-navy-50 font-semibold text-navy-900 shadow-sm'
                            : 'border-slate-200 bg-white text-slate-700 hover:border-navy-300 hover:bg-slate-50'
                        }`}
                      >
                        <span
                          className={`flex h-8 w-8 shrink-0 items-center justify-center rounded-full text-xs font-bold ${
                            selected ? 'bg-navy-700 text-white' : 'bg-slate-100 text-slate-600'
                          }`}
                        >
                          {opt.optionKey}
                        </span>
                        <span className="flex-1">{opt.optionText}</span>
                        {selected && <CheckCircle2 className="h-5 w-5 text-navy-700" />}
                      </button>
                    )
                  })}
                  {currentAns.selectedOptionKey && (
                    <button
                      type="button"
                      onClick={() => persistAnswer(q.id, { selectedOptionKey: '' })}
                      className="mt-2 text-xs font-medium text-slate-500 hover:text-red-600"
                    >
                      Clear selection
                    </button>
                  )}
                </div>
              ) : (
                <div className="mt-6 space-y-3">
                  <p className="text-xs font-semibold uppercase tracking-wider text-slate-500">
                    Language: {q.programmingLanguage || 'Any'}
                  </p>
                  <textarea
                    rows={10}
                    className="input-field bg-slate-900 font-mono text-xs leading-relaxed text-slate-100"
                    placeholder={q.starterCode || 'Write your code solution here...'}
                    value={currentAns.programmingAnswer}
                    onChange={(e) =>
                      setAnswersMap((prev) => ({
                        ...prev,
                        [q.id]: { ...currentAns, programmingAnswer: e.target.value },
                      }))
                    }
                    onBlur={() => persistAnswer(q.id, { programmingAnswer: answersMap[q.id]?.programmingAnswer || '' })}
                  />
                  <button
                    type="button"
                    onClick={() => persistAnswer(q.id, { programmingAnswer: currentAns.programmingAnswer })}
                    className="btn-secondary text-xs"
                  >
                    Save Code Draft
                  </button>
                </div>
              )}

              {/* Bottom Navigation */}
              <div className="mt-8 flex items-center justify-between border-t border-slate-100 pt-5">
                <button
                  onClick={() => setCurrentIdx((i) => Math.max(0, i - 1))}
                  disabled={currentIdx === 0}
                  className="btn-secondary"
                >
                  <ChevronLeft className="h-4 w-4" /> Previous
                </button>
                <span className="text-xs font-medium text-slate-500">
                  {answeredCount} of {questions.length} answered ({progressPct}%)
                </span>
                {currentIdx < questions.length - 1 ? (
                  <button
                    onClick={() => setCurrentIdx((i) => Math.min(questions.length - 1, i + 1))}
                    className="btn-primary"
                  >
                    Next <ChevronRight className="h-4 w-4" />
                  </button>
                ) : (
                  <button onClick={() => setConfirmOpen(true)} className="btn-primary bg-emerald-600 hover:bg-emerald-700">
                    Finish &amp; Submit <Send className="h-4 w-4" />
                  </button>
                )}
              </div>
            </div>
          )}
        </div>

        {/* Question Navigator Panel */}
        <aside className="lg:col-span-1">
          <div className="card sticky top-24 p-5">
            <h3 className="text-sm font-bold text-slate-900">Question Palette</h3>
            <div className="mt-3 grid grid-cols-3 gap-2 text-center text-[11px] font-semibold">
              <div className="rounded-lg bg-emerald-50 py-2 text-emerald-800">
                <p className="text-base font-extrabold">{answeredCount}</p>
                Answered
              </div>
              <div className="rounded-lg bg-amber-50 py-2 text-amber-800">
                <p className="text-base font-extrabold">{markedCount}</p>
                Review
              </div>
              <div className="rounded-lg bg-slate-100 py-2 text-slate-700">
                <p className="text-base font-extrabold">{unansweredCount}</p>
                Left
              </div>
            </div>

            <div className="mt-4 grid grid-cols-5 gap-2">
              {questions.map((item, idx) => {
                const answered = isAnswered(item.id)
                const marked = answersMap[item.id]?.markedForReview
                const isCurrent = idx === currentIdx
                let cls = 'bg-slate-100 text-slate-700 hover:bg-slate-200'
                if (marked) cls = 'bg-amber-400 text-amber-950'
                else if (answered) cls = 'bg-emerald-600 text-white'
                if (isCurrent) cls += ' ring-2 ring-navy-700 ring-offset-2'

                return (
                  <button
                    key={item.id}
                    onClick={() => setCurrentIdx(idx)}
                    className={`flex h-10 w-full items-center justify-center rounded-lg text-xs font-bold transition ${cls}`}
                  >
                    {idx + 1}
                  </button>
                )
              })}
            </div>

            <div className="mt-5 space-y-1.5 border-t border-slate-100 pt-4 text-xs text-slate-600">
              <p className="flex items-center gap-2"><span className="h-3 w-3 rounded bg-emerald-600" /> Answered</p>
              <p className="flex items-center gap-2"><span className="h-3 w-3 rounded bg-amber-400" /> Marked for Review</p>
              <p className="flex items-center gap-2"><span className="h-3 w-3 rounded bg-slate-200" /> Unanswered</p>
            </div>
          </div>
        </aside>
      </div>

      {/* Confirm Submit Modal */}
      <Modal open={confirmOpen} onClose={() => setConfirmOpen(false)} title="Confirm Examination Submission" maxWidth="max-w-md">
        <div className="space-y-4">
          <div className="grid grid-cols-3 gap-2 rounded-xl bg-slate-50 p-3 text-center text-xs">
            <div><p className="text-slate-500">Answered</p><p className="text-lg font-bold text-emerald-700">{answeredCount}</p></div>
            <div><p className="text-slate-500">Unanswered</p><p className="text-lg font-bold text-red-600">{unansweredCount}</p></div>
            <div><p className="text-slate-500">Review Flag</p><p className="text-lg font-bold text-amber-600">{markedCount}</p></div>
          </div>
          {unansweredCount > 0 && (
            <div className="flex items-start gap-2 rounded-lg border border-amber-200 bg-amber-50 p-3 text-xs text-amber-900">
              <AlertTriangle className="mt-0.5 h-4 w-4 shrink-0 text-amber-600" />
              <span>You still have {unansweredCount} unanswered question(s).</span>
            </div>
          )}
          <p className="text-sm text-slate-600">
            Once submitted, your answers will be evaluated immediately and cannot be modified.
          </p>
          <div className="flex justify-end gap-3 pt-2">
            <button onClick={() => setConfirmOpen(false)} className="btn-secondary">Keep Reviewing</button>
            <button onClick={() => submitExam(false)} disabled={submitting} className="btn-primary bg-emerald-600 hover:bg-emerald-700">
              {submitting ? 'Submitting...' : 'Yes, Submit Now'}
            </button>
          </div>
        </div>
      </Modal>
    </div>
  )
}
