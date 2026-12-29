import { Link } from 'react-router-dom'
import {
  ArrowRight,
  Award,
  BookOpen,
  CheckCircle2,
  Clock,
  GraduationCap,
  Lock,
  BarChart3,
  Bell,
  Server,
  ShieldCheck,
} from 'lucide-react'
import { useAuth, roleHomePath } from '../context/AuthContext'

const FEATURES = [
  {
    icon: ShieldCheck,
    title: 'Role-Based Access Control',
    desc: 'Dedicated portals for Administrators, Faculty, and Students protected by BCrypt password hashing and JWT authentication.',
  },
  {
    icon: BookOpen,
    title: 'Rich Question Bank',
    desc: 'Create, search, and filter MCQ and programming question records organized by subject, topic, difficulty, and marks.',
  },
  {
    icon: Clock,
    title: 'Server-Verified Exam Timer',
    desc: 'Distraction-free exam console with countdown timer, mark-for-review, instant answer saving, and automatic submission on expiry.',
  },
  {
    icon: Award,
    title: 'Automatic Evaluation',
    desc: 'Instant, accurate MCQ grading with duplicate-submission locking and tamper-proof hiding of correct answers before submit.',
  },
  {
    icon: BarChart3,
    title: 'Performance Analytics',
    desc: 'Track highest, lowest, and average scores, pass percentages, score distributions, and question-by-question review.',
  },
  {
    icon: Bell,
    title: 'Event-Driven Notifications',
    desc: 'Automated announcements for published exams, schedule reminders, submission confirmations, and result declarations.',
  },
]

export default function LandingPage() {
  const { isAuthenticated, user } = useAuth()

  return (
    <div className="min-h-screen bg-white text-slate-900">
      {/* Navbar */}
      <header className="sticky top-0 z-30 border-b border-slate-200 bg-white/95 backdrop-blur">
        <div className="mx-auto flex h-16 max-w-7xl items-center justify-between px-4 sm:px-6 lg:px-8">
          <Link to="/" className="flex items-center gap-2.5">
            <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-navy-700 text-white shadow-sm">
              <GraduationCap className="h-5 w-5" />
            </div>
            <span className="text-lg font-extrabold tracking-tight text-slate-900">
              Exam<span className="text-navy-700">Sphere</span>
            </span>
          </Link>
          <nav className="hidden items-center gap-7 text-sm font-medium text-slate-600 md:flex">
            <a href="#features" className="transition hover:text-navy-700">Features</a>
            <a href="#roles" className="transition hover:text-navy-700">Portals</a>
            <a href="#about" className="transition hover:text-navy-700">About</a>
          </nav>
          <div className="flex items-center gap-3">
            {isAuthenticated ? (
              <Link to={roleHomePath(user.role)} className="btn-primary">
                Go to Dashboard <ArrowRight className="h-4 w-4" />
              </Link>
            ) : (
              <>
                <Link to="/login" className="btn-secondary">Sign In</Link>
                <Link to="/register" className="btn-primary hidden sm:inline-flex">
                  Student Register
                </Link>
              </>
            )}
          </div>
        </div>
      </header>

      {/* Hero */}
      <section className="relative overflow-hidden bg-gradient-to-b from-slate-50 via-white to-white py-20 lg:py-28">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <div className="grid items-center gap-12 lg:grid-cols-2">
            <div>
              <span className="inline-flex items-center gap-2 rounded-full border border-navy-200 bg-navy-50 px-3.5 py-1 text-xs font-semibold text-navy-700">
                <Server className="h-3.5 w-3.5" />
                Spring Boot Microservices · React · MySQL 8
              </span>
              <h1 className="mt-6 text-4xl font-extrabold leading-tight tracking-tight text-slate-900 sm:text-5xl">
                Modern Online Examination &amp; Assessment Platform
              </h1>
              <p className="mt-5 max-w-xl text-lg leading-relaxed text-slate-600">
                Streamline question bank creation, scheduled examinations, timed online testing,
                automatic evaluation, and performance analytics in one secure, university-ready platform.
              </p>
              <div className="mt-8 flex flex-wrap items-center gap-4">
                <Link to="/register" className="btn-primary px-6 py-3 text-base">
                  Get Started as Student <ArrowRight className="h-4 w-4" />
                </Link>
                <Link to="/login" className="btn-secondary px-6 py-3 text-base">
                  Faculty / Admin Sign In
                </Link>
              </div>
              <div className="mt-8 flex flex-wrap gap-6 text-sm text-slate-600">
                {['JWT Secured APIs', 'Server-Side Timer', 'Instant MCQ Grading'].map((item) => (
                  <span key={item} className="flex items-center gap-1.5 font-medium">
                    <CheckCircle2 className="h-4 w-4 text-emerald-600" /> {item}
                  </span>
                ))}
              </div>
            </div>

            {/* Preview Card */}
            <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-elevated">
              <div className="flex items-center justify-between border-b border-slate-100 pb-4">
                <div>
                  <p className="text-xs font-semibold uppercase tracking-wider text-navy-600">Live Exam Preview</p>
                  <h3 className="mt-0.5 text-base font-bold text-slate-900">Full-Stack Java &amp; DSA Assessment</h3>
                </div>
                <span className="inline-flex items-center gap-1.5 rounded-lg bg-navy-700 px-3 py-1.5 font-mono text-sm font-bold text-white">
                  <Clock className="h-4 w-4" /> 18:42
                </span>
              </div>
              <div className="mt-5 space-y-3">
                <p className="text-sm font-medium text-slate-800">
                  Which data structure is used internally to implement Breadth-First Search (BFS) on a graph?
                </p>
                {[
                  ['A', 'Stack', false],
                  ['B', 'Priority Queue', false],
                  ['C', 'Queue', true],
                  ['D', 'Linked Hash Map', false],
                ].map(([k, text, selected]) => (
                  <div
                    key={k}
                    className={`flex items-center gap-3 rounded-lg border px-4 py-2.5 text-sm ${
                      selected
                        ? 'border-navy-600 bg-navy-50 font-semibold text-navy-800'
                        : 'border-slate-200 text-slate-600'
                    }`}
                  >
                    <span
                      className={`flex h-6 w-6 items-center justify-center rounded-full text-xs font-bold ${
                        selected ? 'bg-navy-700 text-white' : 'bg-slate-100 text-slate-600'
                      }`}
                    >
                      {k}
                    </span>
                    {text}
                  </div>
                ))}
              </div>
              <div className="mt-5 flex items-center justify-between border-t border-slate-100 pt-4 text-xs text-slate-500">
                <span className="flex items-center gap-1.5">
                  <Lock className="h-3.5 w-3.5 text-emerald-600" /> Correct answers locked until submission
                </span>
                <span className="font-semibold text-navy-700">Auto-save enabled</span>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Features */}
      <section id="features" className="border-t border-slate-200 bg-slate-50 py-20">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <div className="mx-auto max-w-2xl text-center">
            <h2 className="text-3xl font-extrabold tracking-tight text-slate-900">
              Everything Required for Digital Assessments
            </h2>
            <p className="mt-3 text-base text-slate-600">
              Built end-to-end with production-grade security, clean microservice boundaries, and real MySQL persistence.
            </p>
          </div>
          <div className="mt-12 grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
            {FEATURES.map(({ icon: Icon, title, desc }) => (
              <div key={title} className="card p-6 transition hover:shadow-elevated">
                <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-navy-50 text-navy-700">
                  <Icon className="h-5 w-5" />
                </div>
                <h3 className="mt-4 text-base font-bold text-slate-900">{title}</h3>
                <p className="mt-2 text-sm leading-relaxed text-slate-600">{desc}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Role Portals */}
      <section id="roles" className="py-20">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <h2 className="text-center text-3xl font-extrabold tracking-tight text-slate-900">
            Three Dedicated Role Portals
          </h2>
          <div className="mt-12 grid gap-6 lg:grid-cols-3">
            {[
              {
                role: 'Administrator',
                color: 'border-t-navy-700',
                points: [
                  'Manage student & faculty accounts',
                  'Activate or deactivate user access',
                  'Platform-wide exam & result statistics',
                  'Real-time audit log monitoring',
                ],
              },
              {
                role: 'Faculty',
                color: 'border-t-blue-600',
                points: [
                  'Build MCQ & programming question banks',
                  'Create, schedule & publish examinations',
                  'View student submissions & live status',
                  'Analyze highest, average & pass rates',
                ],
              },
              {
                role: 'Student',
                color: 'border-t-emerald-600',
                points: [
                  'View upcoming & available examinations',
                  'Attend timed tests with review flags',
                  'Auto-submit safely when timer expires',
                  'Instant results with answer explanations',
                ],
              },
            ].map((item) => (
              <div key={item.role} className={`card border-t-4 p-6 ${item.color}`}>
                <h3 className="text-xl font-bold text-slate-900">{item.role} Portal</h3>
                <ul className="mt-4 space-y-2.5 text-sm text-slate-600">
                  {item.points.map((pt) => (
                    <li key={pt} className="flex items-start gap-2">
                      <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0 text-emerald-600" />
                      <span>{pt}</span>
                    </li>
                  ))}
                </ul>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* About */}
      <section id="about" className="border-t border-slate-200 bg-navy-900 py-16 text-white">
        <div className="mx-auto flex max-w-7xl flex-col items-start justify-between gap-8 px-4 sm:px-6 lg:flex-row lg:items-center lg:px-8">
          <div className="max-w-2xl">
            <p className="text-xs font-semibold uppercase tracking-widest text-blue-300">Capstone Project Architecture</p>
            <h2 className="mt-2 text-2xl font-bold sm:text-3xl">Engineered with Java 21, Spring Cloud &amp; React</h2>
            <p className="mt-3 text-sm leading-relaxed text-slate-300">
              ExamSphere comprises 8 Spring Boot microservices — Eureka Discovery, Spring Cloud Gateway,
              Auth, Question, Exam, Assessment, Result, and Notification services — backed by normalized
              MySQL 8 tables, OpenFeign communication, optional Apache Kafka event streaming, and a responsive Vite + Tailwind interface.
            </p>
          </div>
          <Link to="/login" className="inline-flex items-center gap-2 rounded-lg bg-white px-6 py-3 text-sm font-bold text-navy-900 transition hover:bg-slate-100">
            Launch Portal <ArrowRight className="h-4 w-4" />
          </Link>
        </div>
      </section>

      {/* Footer */}
      <footer className="border-t border-slate-200 bg-white py-8">
        <div className="mx-auto flex max-w-7xl flex-col items-center justify-between gap-4 px-4 text-sm text-slate-500 sm:flex-row sm:px-6 lg:px-8">
          <div className="flex items-center gap-2 font-semibold text-slate-800">
            <GraduationCap className="h-4 w-4 text-navy-700" /> ExamSphere — Online Examination &amp; Assessment System
          </div>
          <p>College Capstone Project · Full-Stack Java &amp; React</p>
        </div>
      </footer>
    </div>
  )
}
