import { useRef, useState } from 'react'

function StudentRegistrationForm({ onAdd }) {
  const [form, setForm] = useState({ name: '', rollNumber: '', email: '', department: 'CSE', gender: 'Female' })
  const [errors, setErrors] = useState({})

  const validate = () => {
    const e = {}
    if (!form.name.trim()) e.name = 'Student name is required'
    if (!/^[A-Z]{2}\d{4}-\d{3}$/i.test(form.rollNumber.trim())) e.rollNumber = 'Use format e.g. CS2026-001'
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email.trim())) e.email = 'Enter a valid email'
    setErrors(e)
    return Object.keys(e).length === 0
  }

  const submit = (ev) => {
    ev.preventDefault()
    if (!validate()) return
    onAdd({ ...form })
    setForm({ name: '', rollNumber: '', email: '', department: 'CSE', gender: 'Female' })
  }

  return (
    <form onSubmit={submit} style={{ display: 'grid', gap: 10, padding: 16, border: '1px solid #cbd5e1', borderRadius: 8 }}>
      <h3>Controlled Registration Form (with Validation)</h3>
      <input placeholder="Student Name" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
      {errors.name && <small style={{ color: 'red' }}>{errors.name}</small>}
      <input placeholder="Roll Number (CS2026-001)" value={form.rollNumber} onChange={(e) => setForm({ ...form, rollNumber: e.target.value })} />
      {errors.rollNumber && <small style={{ color: 'red' }}>{errors.rollNumber}</small>}
      <input placeholder="Email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
      {errors.email && <small style={{ color: 'red' }}>{errors.email}</small>}
      <select value={form.department} onChange={(e) => setForm({ ...form, department: e.target.value })}>
        <option>CSE</option><option>ECE</option><option>IT</option><option>EEE</option>
      </select>
      <div>
        {['Male', 'Female', 'Other'].map((g) => (
          <label key={g} style={{ marginRight: 12 }}>
            <input type="radio" name="gender" checked={form.gender === g} onChange={() => setForm({ ...form, gender: g })} /> {g}
          </label>
        ))}
      </div>
      <button type="submit">Register Student</button>
    </form>
  )
}

function UncontrolledNoteForm() {
  const nameRef = useRef()
  const [note, setNote] = useState('')
  const submit = (e) => {
    e.preventDefault()
    setNote(`Read directly from DOM ref: ${nameRef.current.value}`)
    nameRef.current.value = ''
  }
  return (
    <form onSubmit={submit} style={{ padding: 16, border: '1px dashed #94a3b8', borderRadius: 8 }}>
      <h3>Uncontrolled Component Demo (useRef)</h3>
      <input ref={nameRef} placeholder="Quick feedback..." /> <button type="submit">Read Value</button>
      {note && <p>{note}</p>}
    </form>
  )
}

export default function App() {
  const [students, setStudents] = useState([])
  return (
    <div style={{ maxWidth: 720, margin: '2rem auto', fontFamily: 'system-ui, sans-serif', display: 'grid', gap: 18 }}>
      <h1>Day 18 – Composable Components &amp; Form Handling</h1>
      <StudentRegistrationForm onAdd={(s) => setStudents((p) => [s, ...p])} />
      <UncontrolledNoteForm />
      {students.length > 0 && (
        <section style={{ padding: 16, background: '#f8fafc', borderRadius: 8 }}>
          <h3>Submitted Students ({students.length})</h3>
          <ul>
            {students.map((s, i) => (
              <li key={i}><strong>{s.name}</strong> ({s.rollNumber}) · {s.department} · {s.gender} · {s.email}</li>
            ))}
          </ul>
        </section>
      )}
    </div>
  )
}
