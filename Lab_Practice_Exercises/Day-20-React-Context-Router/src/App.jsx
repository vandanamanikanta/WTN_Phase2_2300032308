import { createContext, useContext, useState } from 'react'
import { BrowserRouter, Link, Navigate, Route, Routes } from 'react-router-dom'

const AuthContext = createContext(null)

function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const login = (name) => setUser({ name, role: 'STUDENT' })
  const logout = () => setUser(null)
  return <AuthContext.Provider value={{ user, login, logout }}>{children}</AuthContext.Provider>
}

function ProtectedRoute({ children }) {
  const { user } = useContext(AuthContext)
  return user ? children : <Navigate to="/" replace />
}

function Home() {
  const { user, login, logout } = useContext(AuthContext)
  return (
    <div>
      <h2>Home Page</h2>
      {user ? (
        <p>Signed in as <strong>{user.name}</strong> <button onClick={logout}>Logout</button></p>
      ) : (
        <button onClick={() => login('Aarav Patel')}>Login to Unlock Student Dashboard</button>
      )}
    </div>
  )
}

function StudentDashboard() {
  const { user } = useContext(AuthContext)
  return <div><h2>Protected Student Dashboard</h2><p>Welcome, {user.name}! Only authenticated users can see this route.</p></div>
}

function Courses() { return <div><h2>Courses</h2><ul><li>Java Full Stack</li><li>Spring Cloud</li><li>React &amp; Angular</li></ul></div> }
function About() { return <div><h2>About</h2><p>Wipro TalentNext Phase 2 – Context API and React Router Lab.</p></div> }

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <div style={{ maxWidth: 800, margin: '2rem auto', fontFamily: 'system-ui, sans-serif' }}>
          <nav style={{ display: 'flex', gap: 16, paddingBottom: 12, borderBottom: '1px solid #cbd5e1', marginBottom: 20 }}>
            <Link to="/">Home</Link>
            <Link to="/student">Student Dashboard (Protected)</Link>
            <Link to="/courses">Courses</Link>
            <Link to="/about">About</Link>
          </nav>
          <Routes>
            <Route path="/" element={<Home />} />
            <Route path="/student" element={<ProtectedRoute><StudentDashboard /></ProtectedRoute>} />
            <Route path="/courses" element={<Courses />} />
            <Route path="/about" element={<About />} />
          </Routes>
        </div>
      </BrowserRouter>
    </AuthProvider>
  )
}
