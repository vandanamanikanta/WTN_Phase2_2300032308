import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { Award, Eye, History } from 'lucide-react'
import DashboardLayout from '../../components/layout/DashboardLayout'
import { Spinner, EmptyState, Badge, formatDateTime, statusBadgeVariant } from '../../components/ui/Common'
import api, { extractError } from '../../api/client'
import { useToast } from '../../context/ToastContext'

export default function StudentResultsPage() {
  const toast = useToast()
  const [results, setResults] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    async function load() {
      try {
        const { data } = await api.get('/api/results/my')
        setResults(data.data || [])
      } catch (err) {
        toast.error(extractError(err))
      } finally {
        setLoading(false)
      }
    }
    load()
  }, [toast])

  return (
    <DashboardLayout title="My Results & Examination History">
      {loading ? (
        <Spinner />
      ) : results.length === 0 ? (
        <EmptyState
          icon={History}
          title="No examination results yet"
          description="Your automatically evaluated examination scores will appear here right after submission."
          action={<Link to="/student/exams" className="btn-primary"><Award className="h-4 w-4" /> Browse Examinations</Link>}
        />
      ) : (
        <div className="card overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="bg-slate-50 text-xs font-semibold uppercase tracking-wider text-slate-500">
                <tr>
                  <th className="px-6 py-3.5">Examination</th>
                  <th className="px-6 py-3.5">Subject</th>
                  <th className="px-6 py-3.5">Obtained / Total</th>
                  <th className="px-6 py-3.5">Percentage</th>
                  <th className="px-6 py-3.5">Correct / Wrong</th>
                  <th className="px-6 py-3.5">Status</th>
                  <th className="px-6 py-3.5">Evaluated</th>
                  <th className="px-6 py-3.5 text-right">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {results.map((r) => (
                  <tr key={r.id} className="hover:bg-slate-50/70">
                    <td className="px-6 py-4 font-semibold text-slate-900">{r.examTitle}</td>
                    <td className="px-6 py-4 text-slate-600">{r.subject || '—'}</td>
                    <td className="px-6 py-4 font-bold text-slate-900">{r.obtainedMarks} / {r.totalMarks}</td>
                    <td className="px-6 py-4 font-bold text-navy-700">{r.percentage}%</td>
                    <td className="px-6 py-4 text-xs">
                      <span className="font-semibold text-emerald-700">{r.correctAnswers} ✓</span> ·{' '}
                      <span className="font-semibold text-red-600">{r.wrongAnswers} ✕</span>
                    </td>
                    <td className="px-6 py-4"><Badge variant={statusBadgeVariant(r.status)}>{r.status}</Badge></td>
                    <td className="px-6 py-4 text-xs text-slate-500">{formatDateTime(r.evaluatedAt)}</td>
                    <td className="px-6 py-4 text-right">
                      <Link to={`/results/${r.id}`} className="inline-flex items-center gap-1 text-xs font-semibold text-navy-700 hover:underline">
                        <Eye className="h-3.5 w-3.5" /> View Review
                      </Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </DashboardLayout>
  )
}
