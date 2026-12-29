import { useEffect, useState, useCallback } from 'react'
import { Plus, Search, Pencil, Trash2, BookOpen, Code2, CheckCircle2 } from 'lucide-react'
import DashboardLayout from '../../components/layout/DashboardLayout'
import { Spinner, EmptyState, Badge, Modal, statusBadgeVariant } from '../../components/ui/Common'
import api, { extractError } from '../../api/client'
import { useToast } from '../../context/ToastContext'

const DEFAULT_OPTIONS = [
  { optionKey: 'A', optionText: '' },
  { optionKey: 'B', optionText: '' },
  { optionKey: 'C', optionText: '' },
  { optionKey: 'D', optionText: '' },
]

const EMPTY_FORM = {
  questionText: '',
  subject: '',
  topic: '',
  difficulty: 'MEDIUM',
  questionType: 'MCQ',
  marks: 2,
  correctOptionKey: 'A',
  starterCode: '',
  expectedOutput: '',
  programmingLanguage: 'Java',
  explanation: '',
  options: DEFAULT_OPTIONS,
}

export default function QuestionBankPage() {
  const toast = useToast()
  const [questions, setQuestions] = useState([])
  const [subjects, setSubjects] = useState([])
  const [loading, setLoading] = useState(true)
  const [search, setSearch] = useState('')
  const [subjectFilter, setSubjectFilter] = useState('ALL')
  const [difficultyFilter, setDifficultyFilter] = useState('ALL')
  const [typeFilter, setTypeFilter] = useState('ALL')
  const [modalOpen, setModalOpen] = useState(false)
  const [editing, setEditing] = useState(null)
  const [form, setForm] = useState(EMPTY_FORM)
  const [saving, setSaving] = useState(false)

  const load = useCallback(async () => {
    setLoading(true)
    try {
      const params = {}
      if (search.trim()) params.q = search.trim()
      if (subjectFilter !== 'ALL') params.subject = subjectFilter
      if (difficultyFilter !== 'ALL') params.difficulty = difficultyFilter
      if (typeFilter !== 'ALL') params.type = typeFilter
      const [qRes, sRes] = await Promise.all([
        api.get('/api/questions', { params }),
        api.get('/api/questions/subjects'),
      ])
      setQuestions(qRes.data.data || [])
      setSubjects(sRes.data.data || [])
    } catch (err) {
      toast.error(extractError(err))
    } finally {
      setLoading(false)
    }
  }, [search, subjectFilter, difficultyFilter, typeFilter, toast])

  useEffect(() => {
    const t = setTimeout(load, 250)
    return () => clearTimeout(t)
  }, [load])

  const openCreate = () => {
    setEditing(null)
    setForm({ ...EMPTY_FORM, options: DEFAULT_OPTIONS.map((o) => ({ ...o })) })
    setModalOpen(true)
  }

  const openEdit = (q) => {
    setEditing(q)
    const opts = ['A', 'B', 'C', 'D'].map((k) => {
      const found = q.options?.find((o) => o.optionKey === k)
      return { optionKey: k, optionText: found ? found.optionText : '' }
    })
    setForm({
      questionText: q.questionText,
      subject: q.subject,
      topic: q.topic,
      difficulty: q.difficulty,
      questionType: q.questionType,
      marks: q.marks,
      correctOptionKey: q.correctOptionKey || 'A',
      starterCode: q.starterCode || '',
      expectedOutput: q.expectedOutput || '',
      programmingLanguage: q.programmingLanguage || 'Java',
      explanation: q.explanation || '',
      options: opts,
    })
    setModalOpen(true)
  }

  const handleSave = async (e) => {
    e.preventDefault()
    setSaving(true)
    try {
      const payload = {
        ...form,
        marks: Number(form.marks),
        options: form.questionType === 'MCQ'
          ? form.options.filter((o) => o.optionText.trim() !== '')
          : [],
      }
      if (editing) {
        await api.put(`/api/questions/${editing.id}`, payload)
        toast.success('Question updated successfully')
      } else {
        await api.post('/api/questions', payload)
        toast.success('Question added to bank')
      }
      setModalOpen(false)
      load()
    } catch (err) {
      toast.error(extractError(err))
    } finally {
      setSaving(false)
    }
  }

  const handleDelete = async (q) => {
    if (!window.confirm('Delete this question from the question bank?')) return
    try {
      await api.delete(`/api/questions/${q.id}`)
      toast.success('Question deleted')
      load()
    } catch (err) {
      toast.error(extractError(err))
    }
  }

  const updateOption = (idx, text) => {
    setForm((prev) => ({
      ...prev,
      options: prev.options.map((o, i) => (i === idx ? { ...o, optionText: text } : o)),
    }))
  }

  return (
    <DashboardLayout title="Question Bank Management">
      <div className="mb-6 flex flex-col gap-3 lg:flex-row lg:items-center lg:justify-between">
        <div className="flex flex-1 flex-wrap items-center gap-3">
          <div className="relative flex-1 min-w-[220px] max-w-sm">
            <Search className="pointer-events-none absolute left-3 top-3 h-4 w-4 text-slate-400" />
            <input
              className="input-field pl-9"
              placeholder="Search question text or topic..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </div>
          <select className="input-field w-auto" value={subjectFilter} onChange={(e) => setSubjectFilter(e.target.value)}>
            <option value="ALL">All Subjects</option>
            {subjects.map((s) => <option key={s} value={s}>{s}</option>)}
          </select>
          <select className="input-field w-auto" value={difficultyFilter} onChange={(e) => setDifficultyFilter(e.target.value)}>
            <option value="ALL">All Difficulties</option>
            <option value="EASY">Easy</option>
            <option value="MEDIUM">Medium</option>
            <option value="HARD">Hard</option>
          </select>
          <select className="input-field w-auto" value={typeFilter} onChange={(e) => setTypeFilter(e.target.value)}>
            <option value="ALL">All Types</option>
            <option value="MCQ">MCQ</option>
            <option value="PROGRAMMING">Programming</option>
          </select>
        </div>
        <button onClick={openCreate} className="btn-primary shrink-0">
          <Plus className="h-4 w-4" /> Add Question
        </button>
      </div>

      {loading ? (
        <Spinner />
      ) : questions.length === 0 ? (
        <EmptyState
          icon={BookOpen}
          title="No questions found"
          description="Create MCQ or programming questions to start building examinations."
          action={<button onClick={openCreate} className="btn-primary"><Plus className="h-4 w-4" /> Add First Question</button>}
        />
      ) : (
        <div className="space-y-4">
          {questions.map((q) => (
            <div key={q.id} className="card p-5">
              <div className="flex flex-col gap-3 sm:flex-row sm:items-start sm:justify-between">
                <div className="space-y-2">
                  <div className="flex flex-wrap items-center gap-2">
                    <Badge variant="navy">{q.subject}</Badge>
                    <Badge variant="slate">{q.topic}</Badge>
                    <Badge variant={statusBadgeVariant(q.difficulty)}>{q.difficulty}</Badge>
                    <Badge variant={q.questionType === 'PROGRAMMING' ? 'purple' : 'blue'}>
                      {q.questionType === 'PROGRAMMING' ? <span className="flex items-center gap-1"><Code2 className="h-3 w-3" /> Programming</span> : 'MCQ'}
                    </Badge>
                    <Badge variant="slate">{q.marks} mark{Number(q.marks) !== 1 ? 's' : ''}</Badge>
                  </div>
                  <p className="text-sm font-semibold text-slate-900">{q.questionText}</p>
                </div>
                <div className="flex shrink-0 items-center gap-2">
                  <button onClick={() => openEdit(q)} className="rounded-lg border border-slate-200 p-2 text-slate-600 hover:bg-slate-100" title="Edit">
                    <Pencil className="h-4 w-4" />
                  </button>
                  <button onClick={() => handleDelete(q)} className="rounded-lg border border-red-200 p-2 text-red-600 hover:bg-red-50" title="Delete">
                    <Trash2 className="h-4 w-4" />
                  </button>
                </div>
              </div>

              {q.questionType === 'MCQ' && q.options?.length > 0 && (
                <div className="mt-4 grid gap-2 sm:grid-cols-2">
                  {q.options.map((opt) => {
                    const correct = opt.optionKey === q.correctOptionKey
                    return (
                      <div
                        key={opt.optionKey}
                        className={`flex items-center gap-2.5 rounded-lg border px-3 py-2 text-xs ${
                          correct
                            ? 'border-emerald-300 bg-emerald-50 font-semibold text-emerald-900'
                            : 'border-slate-200 bg-slate-50 text-slate-600'
                        }`}
                      >
                        <span className={`flex h-5 w-5 shrink-0 items-center justify-center rounded-full text-[11px] font-bold ${correct ? 'bg-emerald-600 text-white' : 'bg-white text-slate-600 border border-slate-300'}`}>
                          {opt.optionKey}
                        </span>
                        <span className="flex-1">{opt.optionText}</span>
                        {correct && <CheckCircle2 className="h-4 w-4 text-emerald-600" />}
                      </div>
                    )
                  })}
                </div>
              )}

              {q.questionType === 'PROGRAMMING' && q.starterCode && (
                <pre className="mt-3 overflow-x-auto rounded-lg bg-slate-900 p-3 text-xs text-slate-100">
                  {q.starterCode}
                </pre>
              )}
            </div>
          ))}
        </div>
      )}

      <Modal open={modalOpen} onClose={() => setModalOpen(false)} title={editing ? 'Edit Question' : 'Add New Question'}>
        <form onSubmit={handleSave} className="space-y-4">
          <div className="grid gap-4 sm:grid-cols-2">
            <div>
              <label className="label-text">Question Type</label>
              <select className="input-field" value={form.questionType} onChange={(e) => setForm({ ...form, questionType: e.target.value })}>
                <option value="MCQ">Multiple Choice (MCQ)</option>
                <option value="PROGRAMMING">Programming Record</option>
              </select>
            </div>
            <div>
              <label className="label-text">Difficulty</label>
              <select className="input-field" value={form.difficulty} onChange={(e) => setForm({ ...form, difficulty: e.target.value })}>
                <option value="EASY">Easy</option>
                <option value="MEDIUM">Medium</option>
                <option value="HARD">Hard</option>
              </select>
            </div>
            <div>
              <label className="label-text">Subject *</label>
              <input className="input-field" placeholder="e.g., Data Structures" value={form.subject} onChange={(e) => setForm({ ...form, subject: e.target.value })} required />
            </div>
            <div>
              <label className="label-text">Topic *</label>
              <input className="input-field" placeholder="e.g., Trees" value={form.topic} onChange={(e) => setForm({ ...form, topic: e.target.value })} required />
            </div>
            <div className="sm:col-span-2">
              <label className="label-text">Question Text *</label>
              <textarea rows={3} className="input-field" placeholder="Enter the complete question..." value={form.questionText} onChange={(e) => setForm({ ...form, questionText: e.target.value })} required />
            </div>
            <div>
              <label className="label-text">Marks *</label>
              <input type="number" step="0.5" min="0.5" className="input-field" value={form.marks} onChange={(e) => setForm({ ...form, marks: e.target.value })} required />
            </div>
            {form.questionType === 'MCQ' ? (
              <div>
                <label className="label-text">Correct Option *</label>
                <select className="input-field" value={form.correctOptionKey} onChange={(e) => setForm({ ...form, correctOptionKey: e.target.value })}>
                  {['A', 'B', 'C', 'D'].map((k) => <option key={k} value={k}>Option {k}</option>)}
                </select>
              </div>
            ) : (
              <div>
                <label className="label-text">Language</label>
                <input className="input-field" placeholder="Java / Python / C++" value={form.programmingLanguage} onChange={(e) => setForm({ ...form, programmingLanguage: e.target.value })} />
              </div>
            )}
          </div>

          {form.questionType === 'MCQ' ? (
            <div className="space-y-2.5 rounded-xl border border-slate-200 bg-slate-50 p-4">
              <p className="text-xs font-bold uppercase tracking-wider text-slate-600">Answer Options (A–D)</p>
              {form.options.map((opt, idx) => (
                <div key={opt.optionKey} className="flex items-center gap-2.5">
                  <span className="flex h-8 w-8 shrink-0 items-center justify-center rounded-lg bg-navy-700 text-xs font-bold text-white">
                    {opt.optionKey}
                  </span>
                  <input
                    className="input-field"
                    placeholder={`Option ${opt.optionKey} text...`}
                    value={opt.optionText}
                    onChange={(e) => updateOption(idx, e.target.value)}
                    required={idx < 2}
                  />
                </div>
              ))}
            </div>
          ) : (
            <div className="space-y-3">
              <div>
                <label className="label-text">Starter Code</label>
                <textarea rows={4} className="input-field font-mono text-xs" value={form.starterCode} onChange={(e) => setForm({ ...form, starterCode: e.target.value })} />
              </div>
              <div>
                <label className="label-text">Expected Output / Test Case</label>
                <input className="input-field" value={form.expectedOutput} onChange={(e) => setForm({ ...form, expectedOutput: e.target.value })} />
              </div>
            </div>
          )}

          <div>
            <label className="label-text">Explanation (shown to students after submission)</label>
            <textarea rows={2} className="input-field" placeholder="Optional explanation..." value={form.explanation} onChange={(e) => setForm({ ...form, explanation: e.target.value })} />
          </div>

          <div className="flex justify-end gap-3 border-t border-slate-100 pt-4">
            <button type="button" onClick={() => setModalOpen(false)} className="btn-secondary">Cancel</button>
            <button type="submit" disabled={saving} className="btn-primary">
              {saving ? 'Saving...' : editing ? 'Update Question' : 'Add Question'}
            </button>
          </div>
        </form>
      </Modal>
    </DashboardLayout>
  )
}
