import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { GraduationCap, LogIn, ShieldCheck } from 'lucide-react'
import { useAuth, roleHomePath } from '../context/AuthContext'
import { useToast } from '../context/ToastContext'
import { extractError } from '../api/client'

const DEMO_ACCOUNTS = [
  { label: 'Admin', email: 'admin@examportal.com', password: 'Admin@123' },
  { label: 'Faculty', email: 'faculty@examportal.com', password: 'Faculty@123' },
  { label: 'Student', email: 'student@examportal.com', password: 'Student@123' },
]

export default function LoginPage() {
  const { login } = useAuth()
  const toast = useToast()
  const navigate = useNavigate()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    if (!email.trim() || !password) {
      setError('Please enter both your email address and password.')
      return
    }
    setSubmitting(true)
    try {
      const user = await login(email.trim(), password)
      toast.success(`Welcome back, ${user.fullName}!`)
      navigate(roleHomePath(user.role), { replace: true })
    } catch (err) {
      setError(extractError(err, 'Invalid email or password.'))
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="flex min-h-screen flex-col items-center justify-center bg-slate-50 px-4 py-12">
      <Link to="/" className="mb-8 flex items-center gap-2.5">
        <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-navy-700 text-white shadow-sm">
          <GraduationCap className="h-5 w-5" />
        </div>
        <span className="text-2xl font-extrabold tracking-tight text-slate-900">
          Exam<span className="text-navy-700">Sphere</span>
        </span>
      </Link>

      <div className="card w-full max-w-md p-8">
        <h1 className="text-2xl font-bold text-slate-900">Sign in to your account</h1>
        <p className="mt-1.5 text-sm text-slate-500">Access your Admin, Faculty, or Student examination portal.</p>

        {error && (
          <div className="mt-5 rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm font-medium text-red-700">
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} className="mt-6 space-y-4">
          <div>
            <label className="label-text" htmlFor="email">Email Address</label>
            <input
              id="email"
              type="email"
              className="input-field"
              placeholder="name@examportal.com"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              autoComplete="email"
              required
            />
          </div>
          <div>
            <label className="label-text" htmlFor="password">Password</label>
            <input
              id="password"
              type="password"
              className="input-field"
              placeholder="Enter your password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              autoComplete="current-password"
              required
            />
          </div>
          <button type="submit" disabled={submitting} className="btn-primary w-full py-2.5">
            <LogIn className="h-4 w-4" />
            {submitting ? 'Signing in...' : 'Sign In'}
          </button>
        </form>

        <div className="mt-6 border-t border-slate-200 pt-5">
          <p className="mb-2.5 flex items-center gap-1.5 text-xs font-semibold uppercase tracking-wider text-slate-500">
            <ShieldCheck className="h-3.5 w-3.5 text-navy-600" /> Quick Fill Demo Accounts
          </p>
          <div className="grid grid-cols-3 gap-2">
            {DEMO_ACCOUNTS.map((acc) => (
              <button
                key={acc.label}
                type="button"
                onClick={() => {
                  setEmail(acc.email)
                  setPassword(acc.password)
                  setError('')
                }}
                className="rounded-lg border border-slate-200 bg-slate-50 px-2 py-2 text-xs font-semibold text-slate-700 transition hover:border-navy-300 hover:bg-navy-50 hover:text-navy-700"
              >
                {acc.label}
              </button>
            ))}
          </div>
        </div>

        <p className="mt-6 text-center text-sm text-slate-600">
          New student?{' '}
          <Link to="/register" className="font-semibold text-navy-700 hover:underline">
            Create an account
          </Link>
        </p>
      </div>
    </div>
  )
}
