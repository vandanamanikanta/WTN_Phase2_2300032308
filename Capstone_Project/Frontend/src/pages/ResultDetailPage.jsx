import { useEffect, useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { ArrowLeft, Award, CheckCircle2, XCircle, MinusCircle, Info } from 'lucide-react'
import DashboardLayout from '../components/layout/DashboardLayout'
import { Spinner, Badge, formatDateTime } from '../components/ui/Common'
import api, { extractError } from '../api/client'

export default function ResultDetailPage() {
  const { resultId } = useParams()
  const navigate = useNavigate()
  const [result, setResult] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    async function load() {
      try {
        const { data } = await api.get(`/api/results/${resultId}`)
        setResult(data.data)
      } catch (err) {
        setError(extractError(err))
      } finally {
        setLoading(false)
      }
    }
    load()
  }, [resultId])

  return (
    <DashboardLayout title="Examination Result">
      <button onClick={() => navigate(-1)} className="btn-secondary mb-5 px-3 py-1.5 text-xs">
        <ArrowLeft className="h-4 w-4" /> Back
      </button>

      {loading ? (
        <Spinner />
      ) : error ? (
        <div className="rounded-lg border border-red-200 bg-red-50 p-4 text-sm text-red-700">{error}</div>
      ) : result && (
        <div className="space-y-6">
          {/* Hero Score Card */}
          <div
            className={`card overflow-hidden border-t-4 p-6 sm:p-8 ${
              result.status === 'PASS' ? 'border-t-emerald-500' : 'border-t-red-500'
            }`}
          >
            <div className="flex flex-col gap-6 sm:flex-row sm:items-center sm:justify-between">
              <div>
                <div className="flex flex-wrap items-center gap-2">
                  <Badge variant={result.status === 'PASS' ? 'green' : 'red'}>{result.status}</Badge>
                  {result.subject && <Badge variant="navy">{result.subject}</Badge>}
                </div>
                <h2 className="mt-2 text-2xl font-extrabold text-slate-900">{result.examTitle}</h2>
                <p className="mt-1 text-sm text-slate-500">
                  Student: <span className="font-semibold text-slate-700">{result.studentName}</span>
                  {result.rollNumber ? ` (${result.rollNumber})` : ''} · Evaluated {formatDateTime(result.evaluatedAt)}
                </p>
              </div>
              <div className="flex items-center gap-4 rounded-2xl bg-slate-50 px-6 py-4">
                <Award className={`h-10 w-10 ${result.status === 'PASS' ? 'text-emerald-600' : 'text-red-500'}`} />
                <div>
                  <p className="text-3xl font-extrabold text-slate-900">{result.percentage}%</p>
                  <p className="text-xs font-medium text-slate-500">
                    {result.obtainedMarks} / {result.totalMarks} marks (Pass: {result.passingPercentage}%)
                  </p>
                </div>
              </div>
            </div>

            <div className="mt-6 grid grid-cols-2 gap-3 border-t border-slate-100 pt-5 sm:grid-cols-4">
              <div className="rounded-xl bg-slate-50 p-3.5 text-center">
                <p className="text-xs text-slate-500">Total Questions</p>
                <p className="mt-1 text-xl font-bold text-slate-900">{result.totalQuestions}</p>
              </div>
              <div className="rounded-xl bg-blue-50 p-3.5 text-center">
                <p className="text-xs text-blue-700">Attempted</p>
                <p className="mt-1 text-xl font-bold text-blue-900">{result.attemptedQuestions}</p>
              </div>
              <div className="rounded-xl bg-emerald-50 p-3.5 text-center">
                <p className="text-xs text-emerald-700">Correct</p>
                <p className="mt-1 text-xl font-bold text-emerald-800">{result.correctAnswers}</p>
              </div>
              <div className="rounded-xl bg-red-50 p-3.5 text-center">
                <p className="text-xs text-red-700">Wrong</p>
                <p className="mt-1 text-xl font-bold text-red-800">{result.wrongAnswers}</p>
              </div>
            </div>
          </div>

          {/* Question-by-Question Review */}
          {result.review?.length > 0 && (
            <div className="space-y-4">
              <h3 className="text-lg font-bold text-slate-900">Question-by-Question Review</h3>
              {result.review.map((item, idx) => {
                const unanswered = !item.selectedOptionKey && !item.programmingAnswer
                return (
                  <div key={item.questionId} className="card p-5">
                    <div className="flex flex-wrap items-start justify-between gap-2">
                      <div className="flex flex-wrap items-center gap-2">
                        <span className="rounded bg-slate-100 px-2 py-0.5 text-xs font-bold text-slate-700">Q{idx + 1}</span>
                        <Badge variant="slate">{item.topic}</Badge>
                        {item.questionType === 'PROGRAMMING' ? (
                          <Badge variant="purple">Programming Record</Badge>
                        ) : item.isCorrect ? (
                          <Badge variant="green"><CheckCircle2 className="mr-1 h-3 w-3" /> Correct (+{item.marksAwarded})</Badge>
                        ) : unanswered ? (
                          <Badge variant="slate"><MinusCircle className="mr-1 h-3 w-3" /> Unanswered (0)</Badge>
                        ) : (
                          <Badge variant="red"><XCircle className="mr-1 h-3 w-3" /> Incorrect (0)</Badge>
                        )}
                      </div>
                      <span className="text-xs font-semibold text-slate-500">Max: {item.marks} mark(s)</span>
                    </div>

                    <p className="mt-3 text-sm font-semibold text-slate-900">{item.questionText}</p>

                    {item.questionType === 'MCQ' ? (
                      <div className="mt-3 grid gap-2 sm:grid-cols-2">
                        {(item.options || []).map((opt) => {
                          const isCorrectOpt = opt.optionKey === item.correctOptionKey
                          const isSelectedOpt = opt.optionKey === item.selectedOptionKey
                          let cls = 'border-slate-200 bg-white text-slate-600'
                          if (isCorrectOpt) cls = 'border-emerald-400 bg-emerald-50 font-semibold text-emerald-900'
                          else if (isSelectedOpt) cls = 'border-red-400 bg-red-50 font-semibold text-red-900'
                          return (
                            <div key={opt.optionKey} className={`flex items-center gap-2.5 rounded-lg border px-3 py-2 text-xs ${cls}`}>
                              <span className="font-bold">{opt.optionKey}.</span>
                              <span className="flex-1">{opt.optionText}</span>
                              {isCorrectOpt && <span className="text-[11px] font-bold text-emerald-700">Correct Answer</span>}
                              {isSelectedOpt && !isCorrectOpt && <span className="text-[11px] font-bold text-red-700">Your Answer</span>}
                            </div>
                          )
                        })}
                      </div>
                    ) : (
                      <pre className="mt-3 overflow-x-auto rounded-lg bg-slate-900 p-3 text-xs text-slate-100">
                        {item.programmingAnswer || '// No code submitted'}
                      </pre>
                    )}

                    {item.explanation && (
                      <div className="mt-3 flex items-start gap-2 rounded-lg bg-blue-50 px-3.5 py-2.5 text-xs text-blue-900">
                        <Info className="mt-0.5 h-4 w-4 shrink-0 text-blue-600" />
                        <span><strong>Explanation:</strong> {item.explanation}</span>
                      </div>
                    )}
                  </div>
                )
              })}
            </div>
          )}
        </div>
      )}
    </DashboardLayout>
  )
}
