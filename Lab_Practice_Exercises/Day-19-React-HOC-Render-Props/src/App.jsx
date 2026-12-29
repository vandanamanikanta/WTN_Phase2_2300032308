import { useEffect } from 'react'

// Exercise 1: Higher Order Component withLogger
function withLogger(WrappedComponent, label) {
  return function LoggedComponent(props) {
    useEffect(() => {
      console.log(`[withLogger] ${label} mounted/updated with`, props)
    })
    return (
      <div style={{ border: '1px solid #cbd5e1', borderRadius: 8, padding: 12 }}>
        <small style={{ color: '#2563eb' }}>Wrapped by withLogger ({label})</small>
        <WrappedComponent {...props} />
      </div>
    )
  }
}

function StudentList({ items }) {
  return <ul>{items.map((s) => <li key={s}>{s}</li>)}</ul>
}

function CourseList({ items }) {
  return <ul>{items.map((c) => <li key={c}>{c}</li>)}</ul>
}

const LoggedStudentList = withLogger(StudentList, 'StudentList')
const LoggedCourseList = withLogger(CourseList, 'CourseList')

// Exercise 3: Render Props
function DataProvider({ items, render }) {
  return <div style={{ border: '1px dashed #64748b', borderRadius: 8, padding: 12 }}>{render(items)}</div>
}

export default function App() {
  const students = ['Aarav Patel', 'Diya Nair', 'Rohan Kulkarni']
  const courses = ['Java Full Stack', 'Spring Boot Microservices', 'React JS']

  return (
    <div style={{ maxWidth: 800, margin: '2rem auto', fontFamily: 'system-ui, sans-serif', display: 'grid', gap: 16 }}>
      <h1>Day 19 – Higher Order Components &amp; Render Props</h1>
      <LoggedStudentList items={students} />
      <LoggedCourseList items={courses} />
      <DataProvider
        items={students}
        render={(list) => (
          <>
            <h3>Render Props Output</h3>
            <p>{list.join(' · ')}</p>
          </>
        )}
      />
      <table border="1" cellPadding="8" style={{ borderCollapse: 'collapse' }}>
        <thead><tr><th>Pattern</th><th>Logic Sharing</th><th>Best Use</th></tr></thead>
        <tbody>
          <tr><td>Normal Component</td><td>Props &amp; composition</td><td>Simple UI blocks</td></tr>
          <tr><td>HOC (withLogger)</td><td>Wraps &amp; returns enhanced component</td><td>Logging, auth guards</td></tr>
          <tr><td>Render Props</td><td>Function prop shares data/state</td><td>Flexible dynamic rendering</td></tr>
        </tbody>
      </table>
    </div>
  )
}
