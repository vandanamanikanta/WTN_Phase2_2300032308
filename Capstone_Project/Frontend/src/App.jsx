import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import { AuthProvider, useAuth, roleHomePath } from './context/AuthContext'
import { ToastProvider } from './context/ToastContext'
import ProtectedRoute from './components/ProtectedRoute'

import LandingPage from './pages/LandingPage'
import LoginPage from './pages/LoginPage'
import RegisterPage from './pages/RegisterPage'
import NotificationsPage from './pages/NotificationsPage'
import ResultDetailPage from './pages/ResultDetailPage'

import AdminDashboard from './pages/admin/AdminDashboard'
import AdminUsersPage from './pages/admin/AdminUsersPage'
import AdminReportsPage from './pages/admin/AdminReportsPage'

import FacultyDashboard from './pages/faculty/FacultyDashboard'
import QuestionBankPage from './pages/faculty/QuestionBankPage'
import ExamManagementPage from './pages/faculty/ExamManagementPage'
import ExamAnalyticsPage from './pages/faculty/ExamAnalyticsPage'

import StudentDashboard from './pages/student/StudentDashboard'
import StudentExamsPage from './pages/student/StudentExamsPage'
import ExamAttemptPage from './pages/student/ExamAttemptPage'
import StudentResultsPage from './pages/student/StudentResultsPage'

function FallbackRedirect() {
  const { isAuthenticated, user } = useAuth()
  return <Navigate to={isAuthenticated ? roleHomePath(user.role) : '/'} replace />
}

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <ToastProvider>
          <Routes>
            {/* Public */}
            <Route path="/" element={<LandingPage />} />
            <Route path="/login" element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />

            {/* Admin Portal */}
            <Route path="/admin" element={<ProtectedRoute allowedRoles={['ROLE_ADMIN']}><AdminDashboard /></ProtectedRoute>} />
            <Route path="/admin/users" element={<ProtectedRoute allowedRoles={['ROLE_ADMIN']}><AdminUsersPage /></ProtectedRoute>} />
            <Route path="/admin/exams" element={<ProtectedRoute allowedRoles={['ROLE_ADMIN']}><ExamManagementPage /></ProtectedRoute>} />
            <Route path="/admin/questions" element={<ProtectedRoute allowedRoles={['ROLE_ADMIN']}><QuestionBankPage /></ProtectedRoute>} />
            <Route path="/admin/reports" element={<ProtectedRoute allowedRoles={['ROLE_ADMIN']}><AdminReportsPage /></ProtectedRoute>} />
            <Route path="/admin/notifications" element={<ProtectedRoute allowedRoles={['ROLE_ADMIN']}><NotificationsPage /></ProtectedRoute>} />

            {/* Faculty Portal */}
            <Route path="/faculty" element={<ProtectedRoute allowedRoles={['ROLE_FACULTY']}><FacultyDashboard /></ProtectedRoute>} />
            <Route path="/faculty/questions" element={<ProtectedRoute allowedRoles={['ROLE_FACULTY']}><QuestionBankPage /></ProtectedRoute>} />
            <Route path="/faculty/exams" element={<ProtectedRoute allowedRoles={['ROLE_FACULTY']}><ExamManagementPage /></ProtectedRoute>} />
            <Route path="/faculty/analytics" element={<ProtectedRoute allowedRoles={['ROLE_FACULTY']}><ExamAnalyticsPage /></ProtectedRoute>} />
            <Route path="/faculty/notifications" element={<ProtectedRoute allowedRoles={['ROLE_FACULTY']}><NotificationsPage /></ProtectedRoute>} />

            {/* Student Portal */}
            <Route path="/student" element={<ProtectedRoute allowedRoles={['ROLE_STUDENT']}><StudentDashboard /></ProtectedRoute>} />
            <Route path="/student/exams" element={<ProtectedRoute allowedRoles={['ROLE_STUDENT']}><StudentExamsPage /></ProtectedRoute>} />
            <Route path="/student/results" element={<ProtectedRoute allowedRoles={['ROLE_STUDENT']}><StudentResultsPage /></ProtectedRoute>} />
            <Route path="/student/notifications" element={<ProtectedRoute allowedRoles={['ROLE_STUDENT']}><NotificationsPage /></ProtectedRoute>} />
            <Route path="/exam/:attemptId" element={<ProtectedRoute allowedRoles={['ROLE_STUDENT']}><ExamAttemptPage /></ProtectedRoute>} />

            {/* Shared Result Review (role-checked server-side) */}
            <Route path="/results/:resultId" element={<ProtectedRoute allowedRoles={['ROLE_STUDENT', 'ROLE_FACULTY', 'ROLE_ADMIN']}><ResultDetailPage /></ProtectedRoute>} />

            <Route path="*" element={<FallbackRedirect />} />
          </Routes>
        </ToastProvider>
      </AuthProvider>
    </BrowserRouter>
  )
}
