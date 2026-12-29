import { useState } from 'react'

const INITIAL = [
  { id: 1, name: 'Aarav Patel', dept: 'CSE', marks: 88 },
  { id: 2, name: 'Diya Nair', dept: 'ECE', marks: 93 },
  { id: 3, name: 'Rohan Kulkarni', dept: 'IT', marks: 79 },
  { id: 4, name: 'Meera Iyer', dept: 'CSE', marks: 95 },
]

function StudentCard({ studentId, studentName, department, marks }) {
  return (
    <div style={{ border: '1px solid #cbd5e1', borderRadius: 8, padding: 12, background: '#fff' }}>
      <strong>{studentName}</strong> (#{studentId}) — {department} | Marks: <b>{marks}</b>
    </div>
  )
}

export default function App() {
  const [count, setCount] = useState(0)
  const [m1, setM1] = useState('')
  const [m2, setM2] = useState('')
  const [m3, setM3] = useState('')
  const [query, setQuery] = useState('')

  const total = (Number(m1) || 0) + (Number(m2) || 0) + (Number(m3) || 0)
  const avg = (total / 3).toFixed(2)
  const status = total > 0 ? (Number(avg) >= 40 ? 'PASS' : 'FAIL') : '—'

  const filtered = INITIAL.filter((s) =>
    s.name.toLowerCase().includes(query.toLowerCase()) ||
    s.dept.toLowerCase().includes(query.toLowerCase())
  )

  return (
    <div style={{ maxWidth: 800, margin: '2rem auto', fontFamily: 'system-ui, sans-serif', display: 'grid', gap: 20 }}>
      <h1>Day 16 – React Props &amp; State</h1>

      <section style={{ padding: 16, border: '1px solid #ddd', borderRadius: 8 }}>
        <h2>Exercise 2: Counter (useState)</h2>
        <p>Count: <strong>{count}</strong></p>
        <button onClick={() => setCount((c) => c + 1)}>+1</button>{' '}
        <button onClick={() => setCount((c) => c - 1)}>-1</button>{' '}
        <button onClick={() => setCount(0)}>Reset</button>
      </section>

      <section style={{ padding: 16, border: '1px solid #ddd', borderRadius: 8 }}>
        <h2>Exercise 3: Marks Calculator</h2>
        <input type="number" placeholder="Subject 1" value={m1} onChange={(e) => setM1(e.target.value)} />{' '}
        <input type="number" placeholder="Subject 2" value={m2} onChange={(e) => setM2(e.target.value)} />{' '}
        <input type="number" placeholder="Subject 3" value={m3} onChange={(e) => setM3(e.target.value)} />
        <p>Total: <b>{total}</b> | Average: <b>{avg}</b> | Result: <b style={{ color: status === 'PASS' ? 'green' : status === 'FAIL' ? 'red' : 'gray' }}>{status}</b></p>
      </section>

      <section style={{ padding: 16, border: '1px solid #ddd', borderRadius: 8 }}>
        <h2>Exercise 1 &amp; 4: StudentCard (Props) &amp; Search (State)</h2>
        <input placeholder="Search by name or dept..." value={query} onChange={(e) => setQuery(e.target.value)} style={{ width: '100%', padding: 8, marginBottom: 12 }} />
        <div style={{ display: 'grid', gap: 8 }}>
          {filtered.map((s) => (
            <StudentCard key={s.id} studentId={s.id} studentName={s.name} department={s.dept} marks={s.marks} />
          ))}
        </div>
      </section>
    </div>
  )
}
