import { useEffect, useState, useCallback } from 'react'
import { Plus, Search, UserCheck, UserX, Pencil } from 'lucide-react'
import DashboardLayout from '../../components/layout/DashboardLayout'
import { Spinner, EmptyState, Badge, Modal, formatDateTime } from '../../components/ui/Common'
import api, { extractError } from '../../api/client'
import { useToast } from '../../context/ToastContext'

const EMPTY_FORM = {
  fullName: '',
  email: '',
  password: '',
  role: 'ROLE_STUDENT',
  department: '',
  rollNumber: '',
  phone: '',
}

export default function AdminUsersPage() {
  const toast = useToast()
  const [users, setUsers] = useState([])
  const [loading, setLoading] = useState(true)
  const [search, setSearch] = useState('')
  const [roleFilter, setRoleFilter] = useState('ALL')
  const [statusFilter, setStatusFilter] = useState('ALL')
  const [modalOpen, setModalOpen] = useState(false)
  const [editing, setEditing] = useState(null)
  const [form, setForm] = useState(EMPTY_FORM)
  const [saving, setSaving] = useState(false)

  const load = useCallback(async () => {
    setLoading(true)
    try {
      const params = {}
      if (roleFilter !== 'ALL') params.role = roleFilter
      if (statusFilter !== 'ALL') params.active = statusFilter === 'ACTIVE'
      if (search.trim()) params.q = search.trim()
      const { data } = await api.get('/api/users', { params })
      setUsers(data.data || [])
    } catch (err) {
      toast.error(extractError(err))
    } finally {
      setLoading(false)
    }
  }, [roleFilter, statusFilter, search, toast])

  useEffect(() => {
    const t = setTimeout(load, 250)
    return () => clearTimeout(t)
  }, [load])

  const openCreate = () => {
    setEditing(null)
    setForm(EMPTY_FORM)
    setModalOpen(true)
  }

  const openEdit = (u) => {
    setEditing(u)
    setForm({
      fullName: u.fullName || '',
      email: u.email || '',
      password: '',
      role: u.role,
      department: u.department || '',
      rollNumber: u.rollNumber || '',
      phone: u.phone || '',
    })
    setModalOpen(true)
  }

  const handleSave = async (e) => {
    e.preventDefault()
    setSaving(true)
    try {
      if (editing) {
        await api.put(`/api/users/${editing.id}`, {
          fullName: form.fullName,
          department: form.department,
          rollNumber: form.rollNumber,
          phone: form.phone,
          role: form.role,
        })
        toast.success('User account updated')
      } else {
        await api.post('/api/users', form)
        toast.success('User account created')
      }
      setModalOpen(false)
      load()
    } catch (err) {
      toast.error(extractError(err))
    } finally {
      setSaving(false)
    }
  }

  const toggleStatus = async (u) => {
    try {
      await api.patch(`/api/users/${u.id}/status`, { active: !u.active })
      toast.success(u.active ? `Deactivated ${u.fullName}` : `Activated ${u.fullName}`)
      load()
    } catch (err) {
      toast.error(extractError(err))
    }
  }

  return (
    <DashboardLayout title="User Management">
      <div className="mb-6 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div className="flex flex-1 flex-wrap items-center gap-3">
          <div className="relative flex-1 min-w-[220px] max-w-sm">
            <Search className="pointer-events-none absolute left-3 top-3 h-4 w-4 text-slate-400" />
            <input
              className="input-field pl-9"
              placeholder="Search name, email, roll number..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </div>
          <select className="input-field w-auto" value={roleFilter} onChange={(e) => setRoleFilter(e.target.value)}>
            <option value="ALL">All Roles</option>
            <option value="ROLE_STUDENT">Students</option>
            <option value="ROLE_FACULTY">Faculty</option>
            <option value="ROLE_ADMIN">Admins</option>
          </select>
          <select className="input-field w-auto" value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
            <option value="ALL">All Status</option>
            <option value="ACTIVE">Active</option>
            <option value="INACTIVE">Inactive</option>
          </select>
        </div>
        <button onClick={openCreate} className="btn-primary shrink-0">
          <Plus className="h-4 w-4" /> Add User
        </button>
      </div>

      {loading ? (
        <Spinner />
      ) : users.length === 0 ? (
        <EmptyState title="No users found" description="Try adjusting your filters or create a new user account." />
      ) : (
        <div className="card overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="border-b border-slate-200 bg-slate-50 text-xs font-semibold uppercase tracking-wider text-slate-500">
                <tr>
                  <th className="px-5 py-3.5">User</th>
                  <th className="px-5 py-3.5">Role</th>
                  <th className="px-5 py-3.5">Department</th>
                  <th className="px-5 py-3.5">Roll No.</th>
                  <th className="px-5 py-3.5">Status</th>
                  <th className="px-5 py-3.5">Created</th>
                  <th className="px-5 py-3.5 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {users.map((u) => (
                  <tr key={u.id} className="hover:bg-slate-50/70">
                    <td className="px-5 py-3.5">
                      <p className="font-semibold text-slate-900">{u.fullName}</p>
                      <p className="text-xs text-slate-500">{u.email}</p>
                    </td>
                    <td className="px-5 py-3.5">
                      <Badge variant={u.role === 'ROLE_ADMIN' ? 'navy' : u.role === 'ROLE_FACULTY' ? 'blue' : 'slate'}>
                        {u.role.replace('ROLE_', '')}
                      </Badge>
                    </td>
                    <td className="px-5 py-3.5 text-slate-600">{u.department || '—'}</td>
                    <td className="px-5 py-3.5 font-mono text-xs text-slate-600">{u.rollNumber || '—'}</td>
                    <td className="px-5 py-3.5">
                      <Badge variant={u.active ? 'green' : 'red'}>{u.active ? 'Active' : 'Inactive'}</Badge>
                    </td>
                    <td className="px-5 py-3.5 text-xs text-slate-500">{formatDateTime(u.createdAt)}</td>
                    <td className="px-5 py-3.5">
                      <div className="flex items-center justify-end gap-2">
                        <button
                          onClick={() => openEdit(u)}
                          className="rounded-lg border border-slate-200 p-1.5 text-slate-600 hover:bg-slate-100"
                          title="Edit user"
                        >
                          <Pencil className="h-4 w-4" />
                        </button>
                        <button
                          onClick={() => toggleStatus(u)}
                          className={`rounded-lg border px-2.5 py-1 text-xs font-semibold transition ${
                            u.active
                              ? 'border-red-200 text-red-700 hover:bg-red-50'
                              : 'border-emerald-200 text-emerald-700 hover:bg-emerald-50'
                          }`}
                          title={u.active ? 'Deactivate' : 'Activate'}
                        >
                          {u.active ? (
                            <span className="flex items-center gap-1"><UserX className="h-3.5 w-3.5" /> Disable</span>
                          ) : (
                            <span className="flex items-center gap-1"><UserCheck className="h-3.5 w-3.5" /> Enable</span>
                          )}
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      <Modal open={modalOpen} onClose={() => setModalOpen(false)} title={editing ? 'Edit User Account' : 'Create User Account'}>
        <form onSubmit={handleSave} className="space-y-4">
          <div className="grid gap-4 sm:grid-cols-2">
            <div className="sm:col-span-2">
              <label className="label-text">Full Name *</label>
              <input className="input-field" value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} required />
            </div>
            <div>
              <label className="label-text">Email *</label>
              <input type="email" className="input-field" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} disabled={Boolean(editing)} required />
            </div>
            <div>
              <label className="label-text">Role *</label>
              <select className="input-field" value={form.role} onChange={(e) => setForm({ ...form, role: e.target.value })}>
                <option value="ROLE_STUDENT">Student</option>
                <option value="ROLE_FACULTY">Faculty</option>
                <option value="ROLE_ADMIN">Admin</option>
              </select>
            </div>
            {!editing && (
              <div className="sm:col-span-2">
                <label className="label-text">Password *</label>
                <input type="password" className="input-field" placeholder="Min. 6 characters" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} required />
              </div>
            )}
            <div>
              <label className="label-text">Department</label>
              <input className="input-field" value={form.department} onChange={(e) => setForm({ ...form, department: e.target.value })} />
            </div>
            <div>
              <label className="label-text">Roll Number</label>
              <input className="input-field" value={form.rollNumber} onChange={(e) => setForm({ ...form, rollNumber: e.target.value })} />
            </div>
            <div className="sm:col-span-2">
              <label className="label-text">Phone</label>
              <input className="input-field" value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} />
            </div>
          </div>
          <div className="flex justify-end gap-3 border-t border-slate-100 pt-4">
            <button type="button" onClick={() => setModalOpen(false)} className="btn-secondary">Cancel</button>
            <button type="submit" disabled={saving} className="btn-primary">
              {saving ? 'Saving...' : editing ? 'Save Changes' : 'Create User'}
            </button>
          </div>
        </form>
      </Modal>
    </DashboardLayout>
  )
}
