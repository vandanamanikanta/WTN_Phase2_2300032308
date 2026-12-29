import { useEffect, useState } from 'react'
import axios from 'axios'

const API = '/students'
const EMPTY = { studentName: '', department: 'CSE', email: '', marks: '' }

export default function App() {
  const [students, setStudents] = useState([])
  const [form, setForm] = useState(EMPTY)
  const [editingId, setEditingId] = useState(null)
  const [search, setSearch] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const load = async () => {
    setLoading(true)
    setError('')
    try {
      const { data } = await axios.get(API)
      setStudents(Array.isArray(data) ? data : [])
    } catch (err) {
      setError(`Could not reach Spring Boot API (${err.message}). Start Day-01 (port 8089) or Day-02.`)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { load() }, [])

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    const payload = { ...form, marks: Number(form.marks) }
    try {
      if (editingId) {
        await axios.put(`${API}/${editingId}`, payload)
      } else {
        await axios.post(API, payload)
      }
      setForm(EMPTY)
      setEditingId(null)
      load()
    } catch (err) {
      setError(err.response?.data?.message || err.message)
    }
  }

  const handleEdit = (s) => {
    setEditingId(s.studentId)
    setForm({ studentName: s.studentName, department: s.department, email: s.email, marks: s.marks })
  }

  const handleDelete = async (id) => {
    try {
      await axios.delete(`${API}/${id}`)
      load()
    } catch (err) {
      setError(err.message)
    }
  }

  const filtered = students.filter((s) =>
    `${s.studentName} ${s.department} ${s.email}`.toLowerCase().includes(search.toLowerCase())
  )

  return (
    <div style={{ maxWidth: 880, margin: '2rem auto', fontFamily: 'system-ui, sans-serif', display: 'grid', gap: 18 }}>
      <h1>Day 22 – ReactJS Evaluation &amp; Backend Integration</h1>
      {error && <div style={{ padding: 12, background: '#fee2e2', color: '#991b1b', borderRadius: 6 }}>{error}</div>}

      <form onSubmit={handleSubmit} style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr) auto', gap: 8 }}>
        <input placeholder="Name" value={form.studentName} onChange={(e) => setForm({ ...form, studentName: e.target.value })} required />
        <input placeholder="Department" value={form.department} onChange={(e) => setForm({ ...form, department: e.target.value })} required />
        <input placeholder="Email" type="email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} required />
        <input placeholder="Marks" type="number" value={form.marks} onChange={(e) => setForm({ ...form, marks: e.target.value })} required />
        <button type="submit">{editingId ? 'Update' : 'Add'}</button>
      </form>

      <input placeholder="Search students..." value={search} onChange={(e) => setSearch(e.target.value)} style={{ padding: 8 }} />

      {loading ? <p>Loading students...</p> : (
        <table border="1" cellPadding="8" style={{ borderCollapse: 'collapse', width: '100%' }}>
          <thead><tr><th>ID</th><th>Name</th><th>Dept</th><th>Email</th><th>Marks</th><th>Actions</th></tr></thead>
          <tbody>
            {filtered.map((s) => (
              <tr key={s.studentId}>
                <td>{s.studentId}</td><td>{s.studentName}</td><td>{s.department}</td><td>{s.email}</td><td>{s.marks}</td>
                <td>
                  <button onClick={() => handleEdit(s)}>Edit</button>{' '}
                  <button onClick={() => handleDelete(s.studentId)}>Delete</button>
                </td>
              </tr>
            ))}
            {filtered.length === 0 && <tr><td colSpan="6" align="center">No students found.</td></tr>}
          </tbody>
        </table>
      )}
    </div>
  )
}
