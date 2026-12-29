import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { GraduationCap, UserPlus } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { useToast } from '../context/ToastContext'
import { extractError } from '../api/client'

export default function RegisterPage() {
  const { register } = useAuth()
  const toast = useToast()
  const navigate = useNavigate()
  const [form, setForm] = useState({
    fullName: '',
    email: '',
    password: '',
    confirmPassword: '',
    department: '',
    rollNumber: '',
    phone: '',
  })
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const handleChange = (e) => {
    setForm((prev) => ({ ...prev, [e.target.name]: e.target.value }))
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    if (form.password.length < 6) {
      setError('Password must be at least 6 characters long.')
      return
    }
    if (form.password !== form.confirmPassword) {
      setError('Passwords do not match.')
      return
    }
    setSubmitting(true)
    try {
      await register({
        fullName: form.fullName.trim(),
        email: form.email.trim(),
        password: form.password,
        department: form.department.trim(),
        rollNumber: form.rollNumber.trim(),
        phone: form.phone.trim(),
      })
      toast.success('Account created successfully! Welcome to ExamSphere.')
      navigate('/student', { replace: true })
    } catch (err) {
      setError(extractError(err, 'Registration failed. Please check your details.'))
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="flex min-h-screen flex-col items-center justify-center bg-slate-50 px-4 py-12">
      <Link to="/" className="mb-7 flex items-center gap-2.5">
        <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-navy-700 text-white shadow-sm">
          <GraduationCap className="h-5 w-5" />
        </div>
        <span className="text-2xl font-extrabold tracking-tight text-slate-900">
          Exam<span className="text-navy-700">Sphere</span>
        </span>
      </Link>

      <div className="card w-full max-w-lg p-8">
        <h1 className="text-2xl font-bold text-slate-900">Student Registration</h1>
        <p className="mt-1.5 text-sm text-slate-500">Create your student account to attend scheduled examinations.</p>

        {error && (
          <div className="mt-5 rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm font-medium text-red-700">
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} className="mt-6 space-y-4">
          <div className="grid gap-4 sm:grid-cols-2">
            <div className="sm:col-span-2">
              <label className="label-text">Full Name *</label>
              <input name="fullName" className="input-field" placeholder="e.g., Aarav Patel" value={form.fullName} onChange={handleChange} required />
            </div>
            <div className="sm:col-span-2">
              <label className="label-text">Email Address *</label>
              <input name="email" type="email" className="input-field" placeholder="student@college.edu" value={form.email} onChange={handleChange} required />
            </div>
            <div>
              <label className="label-text">Department</label>
              <input name="department" className="input-field" placeholder="Computer Science" value={form.department} onChange={handleChange} />
            </div>
            <div>
              <label className="label-text">Roll Number</label>
              <input name="rollNumber" className="input-field" placeholder="CS2026-101" value={form.rollNumber} onChange={handleChange} />
            </div>
            <div className="sm:col-span-2">
              <label className="label-text">Phone Number</label>
              <input name="phone" className="input-field" placeholder="9876543210" value={form.phone} onChange={handleChange} />
            </div>
            <div>
              <label className="label-text">Password *</label>
              <input name="password" type="password" className="input-field" placeholder="Min. 6 characters" value={form.password} onChange={handleChange} required />
            </div>
            <div>
              <label className="label-text">Confirm Password *</label>
              <input name="confirmPassword" type="password" className="input-field" placeholder="Repeat password" value={form.confirmPassword} onChange={handleChange} required />
            </div>
          </div>

          <button type="submit" disabled={submitting} className="btn-primary w-full py-2.5">
            <UserPlus className="h-4 w-4" />
            {submitting ? 'Creating Account...' : 'Register Account'}
          </button>
        </form>

        <p className="mt-6 text-center text-sm text-slate-600">
          Already registered?{' '}
          <Link to="/login" className="font-semibold text-navy-700 hover:underline">Sign in here</Link>
        </p>
      </div>
    </div>
  )
}
