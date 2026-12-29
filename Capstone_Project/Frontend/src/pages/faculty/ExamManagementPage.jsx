import { useEffect, useState, useCallback } from 'react'
import { Link } from 'react-router-dom'
import {
  Plus,
  Pencil,
  Trash2,
  Send,
  ListChecks,
  Archive,
  Bell,
  Users,
  BarChart3,
  Clock,
  ClipboardList,
} from 'lucide-react'
import DashboardLayout from '../../components/layout/DashboardLayout'
import { Spinner, EmptyState, Badge, Modal, formatDateTime, statusBadgeVariant } from '../../components/ui/Common'
import api, { extractError } from '../../api/client'
import { useToast } from '../../context/ToastContext'
import { useAuth } from '../../context/AuthContext'

function toDateTimeLocal(date) {
  const pad = (n) => String(n).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}`
}

const createEmptyExam = () => {
  const start = new Date()
  const end = new Date(Date.now() + 7 * 24 * 3600 * 1000)
  return {
    title: '',
    description: '',
    subject: '',
    durationMinutes: 30,
    passingPercentage: 40,
    startTime: toDateTimeLocal(start),
    endTime: toDateTimeLocal(end),
    instructions: '1. Read each question carefully.\n2. You can mark questions for review.\n3. The exam auto-submits when time expires.',
  }
}

export default function ExamManagementPage() {
  const toast = useToast()
  const { user } = useAuth()
  const [exams, setExams] = useState([])
  const [loading, setLoading] = useState(true)
  const [statusFilter, setStatusFilter] = useState('ALL')

  const [examModal, setExamModal] = useState(false)
  const [editing, setEditing] = useState(null)
  const [form, setForm] = useState(createEmptyExam)
  const [saving, setSaving] = useState(false)

  const [assignModal, setAssignModal] = useState(false)
  const [activeExam, setActiveExam] = useState(null)
  const [allQuestions, setAllQuestions] = useState([])
  const [selectedIds, setSelectedIds] = useState([])
  const [assignSaving, setAssignSaving] = useState(false)

  const [subsModal, setSubsModal] = useState(false)
  const [submissions, setSubmissions] = useState([])
  const [subsLoading, setSubsLoading] = useState(false)

  const load = useCallback(async () => {
    setLoading(true)
    try {
      const params = statusFilter !== 'ALL' ? { status: statusFilter } : {}
      const { data } = await api.get('/api/exams', { params })
      setExams(data.data || [])
    } catch (err) {
      toast.error(extractError(err))
    } finally {
      setLoading(false)
    }
  }, [statusFilter, toast])

  useEffect(() => { load() }, [load])

  const openCreate = () => {
    setEditing(null)
    setForm(createEmptyExam())
    setExamModal(true)
  }

  const openEdit = (ex) => {
    setEditing(ex)
    setForm({
      title: ex.title,
      description: ex.description || '',
      subject: ex.subject,
      durationMinutes: ex.durationMinutes,
      passingPercentage: ex.passingPercentage,
      startTime: String(ex.startTime).slice(0, 16),
      endTime: String(ex.endTime).slice(0, 16),
      instructions: ex.instructions || '',
    })
    setExamModal(true)
  }

  const handleSave = async (e) => {
    e.preventDefault()
    setSaving(true)
    try {
      const payload = {
        ...form,
        durationMinutes: Number(form.durationMinutes),
        passingPercentage: Number(form.passingPercentage),
        startTime: form.startTime.length === 16 ? `${form.startTime}:00` : form.startTime,
        endTime: form.endTime.length === 16 ? `${form.endTime}:00` : form.endTime,
      }
      if (editing) {
        await api.put(`/api/exams/${editing.id}`, payload)
        toast.success('Examination updated')
      } else {
        await api.post('/api/exams', payload)
        toast.success('Draft examination created')
      }
      setExamModal(false)
      load()
    } catch (err) {
      toast.error(extractError(err))
    } finally {
      setSaving(false)
    }
  }

  const openAssign = async (ex) => {
    setActiveExam(ex)
    setAssignModal(true)
    try {
      const [detailRes, qRes] = await Promise.all([
        api.get(`/api/exams/${ex.id}`),
        api.get('/api/questions'),
      ])
      setAllQuestions(qRes.data.data || [])
      setSelectedIds((detailRes.data.data?.assignedQuestions || []).map((q) => q.questionId))
    } catch (err) {
      toast.error(extractError(err))
    }
  }

  const toggleSelect = (qId) => {
    setSelectedIds((prev) => (prev.includes(qId) ? prev.filter((id) => id !== qId) : [...prev, qId]))
  }

  const saveAssigned = async () => {
    setAssignSaving(true)
    try {
      const questions = selectedIds.map((id, idx) => ({ questionId: id, displayOrder: idx + 1 }))
      await api.post(`/api/exams/${activeExam.id}/questions`, { questions })
      toast.success(`Assigned ${selectedIds.length} question(s)`)
      setAssignModal(false)
      load()
    } catch (err) {
      toast.error(extractError(err))
    } finally {
      setAssignSaving(false)
    }
  }

  const handlePublish = async (ex) => {
    try {
      await api.post(`/api/exams/${ex.id}/publish`)
      toast.success(`Published "${ex.title}" and notified students!`)
      load()
    } catch (err) {
      toast.error(extractError(err))
    }
  }

  const handleArchive = async (ex) => {
    if (!window.confirm(`Archive "${ex.title}"?`)) return
    try {
      await api.post(`/api/exams/${ex.id}/archive`)
      toast.success('Examination archived')
      load()
    } catch (err) {
      toast.error(extractError(err))
    }
  }

  const handleDelete = async (ex) => {
    if (!window.confirm(`Delete draft examination "${ex.title}"?`)) return
    try {
      await api.delete(`/api/exams/${ex.id}`)
      toast.success('Draft deleted')
      load()
    } catch (err) {
      toast.error(extractError(err))
    }
  }

  const handleRemind = async (ex) => {
    try {
      const { data } = await api.post(`/api/notifications/remind/${ex.id}`)
      toast.success(data.message || 'Reminder sent')
    } catch (err) {
      toast.error(extractError(err))
    }
  }

  const openSubmissions = async (ex) => {
    setActiveExam(ex)
    setSubsModal(true)
    setSubsLoading(true)
    try {
      const { data } = await api.get(`/api/attempts/exam/${ex.id}`)
      setSubmissions(data.data || [])
    } catch (err) {
      toast.error(extractError(err))
    } finally {
      setSubsLoading(false)
    }
  }

  const selectedMarksSum = allQuestions
    .filter((q) => selectedIds.includes(q.id))
    .reduce((sum, q) => sum + Number(q.marks || 0), 0)

  return (
    <DashboardLayout title="Examination Management">
      <div className="mb-6 flex flex-wrap items-center justify-between gap-3">
        <div className="flex items-center gap-2">
          {['ALL', 'PUBLISHED', 'DRAFT', 'ARCHIVED'].map((st) => (
            <button
              key={st}
              onClick={() => setStatusFilter(st)}
              className={`rounded-lg px-3.5 py-2 text-xs font-semibold transition ${
                statusFilter === st
                  ? 'bg-navy-700 text-white shadow-sm'
                  : 'border border-slate-200 bg-white text-slate-600 hover:bg-slate-50'
              }`}
            >
              {st}
            </button>
          ))}
        </div>
        <button onClick={openCreate} className="btn-primary">
          <Plus className="h-4 w-4" /> Create Examination
        </button>
      </div>

      {loading ? (
        <Spinner />
      ) : exams.length === 0 ? (
        <EmptyState
          icon={ClipboardList}
          title="No examinations found"
          description="Create a draft examination, assign questions, and publish it for students."
          action={<button onClick={openCreate} className="btn-primary"><Plus className="h-4 w-4" /> Create Examination</button>}
        />
      ) : (
        <div className="grid gap-4 lg:grid-cols-2">
          {exams.map((ex) => (
            <div key={ex.id} className="card flex flex-col justify-between p-6">
              <div>
                <div className="flex flex-wrap items-start justify-between gap-2">
                  <div>
                    <div className="flex flex-wrap items-center gap-2">
                      <Badge variant={statusBadgeVariant(ex.status)}>{ex.status}</Badge>
                      {ex.status === 'PUBLISHED' && (
                        <Badge variant={statusBadgeVariant(ex.availability)}>{ex.availability}</Badge>
                      )}
                      <Badge variant="navy">{ex.subject}</Badge>
                    </div>
                    <h3 className="mt-2.5 text-lg font-bold text-slate-900">{ex.title}</h3>
                  </div>
                </div>
                {ex.description && <p className="mt-2 text-sm text-slate-600">{ex.description}</p>}

                <div className="mt-4 grid grid-cols-3 gap-2 rounded-xl bg-slate-50 p-3 text-center text-xs">
                  <div>
                    <p className="text-slate-500">Duration</p>
                    <p className="mt-0.5 flex items-center justify-center gap-1 font-bold text-slate-900">
                      <Clock className="h-3.5 w-3.5 text-navy-600" /> {ex.durationMinutes}m
                    </p>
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
                  Window: <span className="font-medium text-slate-700">{formatDateTime(ex.startTime)}</span> →{' '}
                  <span className="font-medium text-slate-700">{formatDateTime(ex.endTime)}</span>
                </p>
              </div>

              <div className="mt-5 flex flex-wrap items-center gap-2 border-t border-slate-100 pt-4">
                <button onClick={() => openAssign(ex)} className="btn-secondary px-3 py-1.5 text-xs">
                  <ListChecks className="h-3.5 w-3.5" /> Questions ({ex.questionCount})
                </button>
                <button onClick={() => openEdit(ex)} className="btn-secondary px-3 py-1.5 text-xs">
                  <Pencil className="h-3.5 w-3.5" /> Edit
                </button>
                {ex.status === 'DRAFT' && (
                  <>
                    <button onClick={() => handlePublish(ex)} className="btn-primary px-3 py-1.5 text-xs">
                      <Send className="h-3.5 w-3.5" /> Publish
                    </button>
                    <button onClick={() => handleDelete(ex)} className="btn-danger px-3 py-1.5 text-xs">
                      <Trash2 className="h-3.5 w-3.5" /> Delete
                    </button>
                  </>
                )}
                {ex.status === 'PUBLISHED' && (
                  <>
                    <button onClick={() => openSubmissions(ex)} className="btn-secondary px-3 py-1.5 text-xs">
                      <Users className="h-3.5 w-3.5" /> Submissions
                    </button>
                    <button onClick={() => handleRemind(ex)} className="btn-secondary px-3 py-1.5 text-xs">
                      <Bell className="h-3.5 w-3.5" /> Remind
                    </button>
                    {user?.role === 'ROLE_FACULTY' && (
                      <Link to={`/faculty/analytics?examId=${ex.id}`} className="btn-primary px-3 py-1.5 text-xs">
                        <BarChart3 className="h-3.5 w-3.5" /> Results
                      </Link>
                    )}
                    <button onClick={() => handleArchive(ex)} className="btn-secondary px-3 py-1.5 text-xs">
                      <Archive className="h-3.5 w-3.5" /> Archive
                    </button>
                  </>
                )}
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Create / Edit Exam Modal */}
      <Modal open={examModal} onClose={() => setExamModal(false)} title={editing ? 'Edit Examination' : 'Create New Examination'}>
        <form onSubmit={handleSave} className="space-y-4">
          <div className="grid gap-4 sm:grid-cols-2">
            <div className="sm:col-span-2">
              <label className="label-text">Examination Title *</label>
              <input className="input-field" placeholder="e.g., Data Structures Midterm" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} required />
            </div>
            <div>
              <label className="label-text">Subject *</label>
              <input className="input-field" placeholder="e.g., Computer Science" value={form.subject} onChange={(e) => setForm({ ...form, subject: e.target.value })} required />
            </div>
            <div className="grid grid-cols-2 gap-3">
              <div>
                <label className="label-text">Duration (min) *</label>
                <input type="number" min="1" className="input-field" value={form.durationMinutes} onChange={(e) => setForm({ ...form, durationMinutes: e.target.value })} required />
              </div>
              <div>
                <label className="label-text">Pass % *</label>
                <input type="number" min="1" max="100" className="input-field" value={form.passingPercentage} onChange={(e) => setForm({ ...form, passingPercentage: e.target.value })} required />
              </div>
            </div>
            <div>
              <label className="label-text">Start Time *</label>
              <input type="datetime-local" className="input-field" value={form.startTime} onChange={(e) => setForm({ ...form, startTime: e.target.value })} required />
            </div>
            <div>
              <label className="label-text">End Time *</label>
              <input type="datetime-local" className="input-field" value={form.endTime} onChange={(e) => setForm({ ...form, endTime: e.target.value })} required />
            </div>
            <div className="sm:col-span-2">
              <label className="label-text">Description</label>
              <textarea rows={2} className="input-field" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
            </div>
            <div className="sm:col-span-2">
              <label className="label-text">Instructions for Students</label>
              <textarea rows={3} className="input-field" value={form.instructions} onChange={(e) => setForm({ ...form, instructions: e.target.value })} />
            </div>
          </div>
          <div className="flex justify-end gap-3 border-t border-slate-100 pt-4">
            <button type="button" onClick={() => setExamModal(false)} className="btn-secondary">Cancel</button>
            <button type="submit" disabled={saving} className="btn-primary">{saving ? 'Saving...' : editing ? 'Save Changes' : 'Create Draft'}</button>
          </div>
        </form>
      </Modal>

      {/* Assign Questions Modal */}
      <Modal open={assignModal} onClose={() => setAssignModal(false)} title={`Assign Questions — ${activeExam?.title || ''}`} maxWidth="max-w-3xl">
        <div className="mb-4 flex items-center justify-between rounded-xl bg-navy-50 px-4 py-3 text-sm">
          <span className="font-semibold text-navy-900">Selected: {selectedIds.length} question(s)</span>
          <span className="font-bold text-navy-700">Total Marks: {selectedMarksSum.toFixed(2)}</span>
        </div>
        <div className="max-h-[50vh] space-y-2 overflow-y-auto pr-1">
          {allQuestions.map((q) => {
            const checked = selectedIds.includes(q.id)
            return (
              <label
                key={q.id}
                className={`flex cursor-pointer items-start gap-3 rounded-lg border p-3.5 transition ${
                  checked ? 'border-navy-600 bg-navy-50/40' : 'border-slate-200 hover:bg-slate-50'
                }`}
              >
                <input
                  type="checkbox"
                  checked={checked}
                  onChange={() => toggleSelect(q.id)}
                  className="mt-1 h-4 w-4 rounded border-slate-300 text-navy-700 focus:ring-navy-500"
                />
                <div className="flex-1 text-sm">
                  <div className="flex flex-wrap items-center gap-1.5">
                    <Badge variant="navy">{q.subject}</Badge>
                    <Badge variant={statusBadgeVariant(q.difficulty)}>{q.difficulty}</Badge>
                    <Badge variant="slate">{q.questionType}</Badge>
                    <span className="ml-auto text-xs font-bold text-slate-700">{q.marks} pts</span>
                  </div>
                  <p className="mt-1.5 font-medium text-slate-800">{q.questionText}</p>
                </div>
              </label>
            )
          })}
          {allQuestions.length === 0 && (
            <p className="py-8 text-center text-sm text-slate-500">No questions available in your bank yet.</p>
          )}
        </div>
        <div className="mt-5 flex justify-end gap-3 border-t border-slate-100 pt-4">
          <button type="button" onClick={() => setAssignModal(false)} className="btn-secondary">Cancel</button>
          <button type="button" onClick={saveAssigned} disabled={assignSaving} className="btn-primary">
            {assignSaving ? 'Saving...' : 'Save Question Assignment'}
          </button>
        </div>
      </Modal>

      {/* Submissions Modal */}
      <Modal open={subsModal} onClose={() => setSubsModal(false)} title={`Submissions — ${activeExam?.title || ''}`} maxWidth="max-w-3xl">
        {subsLoading ? (
          <Spinner />
        ) : submissions.length === 0 ? (
          <p className="py-8 text-center text-sm text-slate-500">No student submissions yet.</p>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="bg-slate-50 text-xs font-semibold uppercase text-slate-500">
                <tr>
                  <th className="px-4 py-3">Student</th>
                  <th className="px-4 py-3">Status</th>
                  <th className="px-4 py-3">Answered</th>
                  <th className="px-4 py-3">Started</th>
                  <th className="px-4 py-3">Submitted</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {submissions.map((s) => (
                  <tr key={s.attemptId}>
                    <td className="px-4 py-3">
                      <p className="font-semibold text-slate-900">{s.studentName}</p>
                      <p className="text-xs text-slate-500">{s.studentEmail}</p>
                    </td>
                    <td className="px-4 py-3"><Badge variant={statusBadgeVariant(s.status)}>{s.status}</Badge></td>
                    <td className="px-4 py-3">{s.answeredCount}</td>
                    <td className="px-4 py-3 text-xs text-slate-500">{formatDateTime(s.startedAt)}</td>
                    <td className="px-4 py-3 text-xs text-slate-500">{formatDateTime(s.submittedAt)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </Modal>
    </DashboardLayout>
  )
}
