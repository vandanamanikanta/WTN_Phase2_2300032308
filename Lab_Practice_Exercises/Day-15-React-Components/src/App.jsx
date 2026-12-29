import { useState } from 'react'

const STUDENTS = [
  { id: 1, name: 'Aarav Patel', dept: 'CSE', email: 'aarav@college.edu', marks: 88 },
  { id: 2, name: 'Diya Nair', dept: 'ECE', email: 'diya@college.edu', marks: 93 },
  { id: 3, name: 'Rohan Kulkarni', dept: 'IT', email: 'rohan@college.edu', marks: 79 },
  { id: 4, name: 'Meera Iyer', dept: 'CSE', email: 'meera@college.edu', marks: 95 },
  { id: 5, name: 'Vikram Reddy', dept: 'EEE', email: 'vikram@college.edu', marks: 82 },
]

function Welcome({ studentName }) {
  return <p>Welcome, <strong>{studentName}</strong>! This React app is powered by Vite.</p>
}

function Header() {
  return <header className="header"><h1>Student Management – React Components &amp; JSX</h1><Welcome studentName="WTN Student" /></header>
}

function Footer() {
  return <footer className="footer">Wipro TalentNext Phase 2 · Day 15 React Setup, Components &amp; JSX</footer>
}

function StudentCard({ student, onSelect }) {
  return (
    <div className="card" onClick={() => onSelect(student)} style={{ cursor: 'pointer' }}>
      <span className="badge">{student.dept}</span>
      <h3>{student.name}</h3>
      <p>ID: {student.id} · Marks: <strong>{student.marks}</strong></p>
    </div>
  )
}

function StudentDetails({ student }) {
  if (!student) return <p>Click a student card to view full details.</p>
  return (
    <div className="card" style={{ marginTop: '1rem', borderLeft: '4px solid #1e3a8a' }}>
      <h3>Student Details</h3>
      <p><strong>ID:</strong> {student.id} | <strong>Name:</strong> {student.name}</p>
      <p><strong>Department:</strong> {student.dept} | <strong>Email:</strong> {student.email} | <strong>Marks:</strong> {student.marks}</p>
    </div>
  )
}

function StudentList({ students, onSelect }) {
  return <div className="grid">{students.map((s) => <StudentCard key={s.id} student={s} onSelect={onSelect} />)}</div>
}

export default function App() {
  const [selected, setSelected] = useState(STUDENTS[0])
  return (
    <>
      <Header />
      <main className="container">
        <h2>Student Records ({STUDENTS.length})</h2>
        <StudentList students={STUDENTS} onSelect={setSelected} />
        <StudentDetails student={selected} />
      </main>
      <Footer />
    </>
  )
}
