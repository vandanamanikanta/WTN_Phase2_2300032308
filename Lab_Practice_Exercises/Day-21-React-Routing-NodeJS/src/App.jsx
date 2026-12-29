import { BrowserRouter, Link, Outlet, Route, Routes, useParams } from 'react-router-dom'

const STUDENTS = [
  { id: '1', name: 'Aarav Patel', dept: 'CSE', marks: 88 },
  { id: '2', name: 'Diya Nair', dept: 'ECE', marks: 93 },
  { id: '3', name: 'Rohan Kulkarni', dept: 'IT', marks: 79 },
]

function StudentsLayout() {
  return (
    <div>
      <h2>Students (Nested Routing)</h2>
      <div style={{ display: 'flex', gap: 12, marginBottom: 12 }}>
        {STUDENTS.map((s) => <Link key={s.id} to={`/students/${s.id}`}>{s.name}</Link>)}
      </div>
      <Outlet />
    </div>
  )
}

function StudentDetail() {
  const { id } = useParams()
  const student = STUDENTS.find((s) => s.id === id)
  if (!student) return <p>Student #{id} not found.</p>
  return <div style={{ border: '1px solid #cbd5e1', borderRadius: 8, padding: 12 }}><h3>{student.name}</h3><p>Dept: {student.dept} | Marks: {student.marks}</p></div>
}

export default function App() {
  return (
    <BrowserRouter>
      <div style={{ maxWidth: 760, margin: '2rem auto', fontFamily: 'system-ui, sans-serif' }}>
        <h1>Day 21 – Nested/Dynamic Routing &amp; Node.js</h1>
        <nav style={{ display: 'flex', gap: 14, marginBottom: 16 }}>
          <Link to="/">Home</Link>
          <Link to="/students">Students</Link>
        </nav>
        <Routes>
          <Route path="/" element={<p>Open <strong>Students</strong> for nested &amp; dynamic routing, or run <code>npm run server</code> for the Node.js JSON server on port <code>3005</code>.</p>} />
          <Route path="/students" element={<StudentsLayout />}>
            <Route index element={<p>Select a student above.</p>} />
            <Route path=":id" element={<StudentDetail />} />
          </Route>
        </Routes>
      </div>
    </BrowserRouter>
  )
}
