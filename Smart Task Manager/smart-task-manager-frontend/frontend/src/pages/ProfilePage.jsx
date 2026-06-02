/**
 * ====================================================
 * ProfilePage.jsx
 * ====================================================
 * Displays user profile info, task statistics,
 * and allows updating name/email.
 */
import { useState } from 'react'
import { useAuth } from '../context/AuthContext'
import { useProfile } from '../hooks/useTasks'
import { Loader, InlineLoader, StatCard } from '../components/common'
import {
  MdPerson, MdEmail, MdEdit, MdSave, MdClose,
  MdTask, MdCheckCircle, MdPending, MdAutorenew, MdCalendarToday
} from 'react-icons/md'
import { formatDateTime } from '../utils/dateUtils'
import toast from 'react-hot-toast'

export default function ProfilePage() {
  const { user, updateUser } = useAuth()
  const { profile, loading, saving, updateProfile } = useProfile()

  const [editing, setEditing] = useState(false)
  const [formData, setFormData] = useState({ name: '', email: '' })
  const [errors, setErrors] = useState({})

  // Enter edit mode — pre-fill form with current values
  const handleEditClick = () => {
    setFormData({ name: profile.name, email: profile.email })
    setErrors({})
    setEditing(true)
  }

  const handleChange = (e) => {
    const { name, value } = e.target
    setFormData(prev => ({ ...prev, [name]: value }))
    if (errors[name]) setErrors(prev => ({ ...prev, [name]: '' }))
  }

  const validate = () => {
    const errs = {}
    if (!formData.name.trim())                       errs.name  = 'Name is required'
    else if (formData.name.trim().length < 2)        errs.name  = 'Name must be at least 2 characters'
    if (!formData.email)                             errs.email = 'Email is required'
    else if (!/\S+@\S+\.\S+/.test(formData.email))  errs.email = 'Invalid email format'
    setErrors(errs)
    return Object.keys(errs).length === 0
  }

  const handleSave = async () => {
    if (!validate()) return
    const success = await updateProfile(formData)
    if (success) {
      // Also update AuthContext so Navbar/Sidebar show the new name immediately
      updateUser({ ...user, name: formData.name, email: formData.email })
      setEditing(false)
    }
  }

  if (loading) return <Loader size="lg" />

  const completionRate = profile?.totalTasks > 0
    ? Math.round((profile.completedTasks / profile.totalTasks) * 100)
    : 0

  return (
    <div className="max-w-3xl space-y-6 fade-in">

      {/* ====== PAGE HEADER ====== */}
      <h2 className="text-2xl font-bold text-gray-900">My Profile</h2>

      {/* ====== PROFILE CARD ====== */}
      <div className="card">
        <div className="flex items-start justify-between mb-6">
          <div className="flex items-center gap-4">
            {/* Large avatar */}
            <div className="w-16 h-16 rounded-2xl bg-blue-100 flex items-center justify-center">
              <span className="text-2xl font-bold text-blue-700">
                {profile?.name?.charAt(0).toUpperCase()}
              </span>
            </div>
            <div>
              <h3 className="text-xl font-semibold text-gray-900">{profile?.name}</h3>
              <p className="text-gray-500 text-sm">{profile?.email}</p>
              <p className="text-xs text-gray-400 mt-1 flex items-center gap-1">
                <MdCalendarToday className="text-xs" />
                Member since {formatDateTime(profile?.createdAt)}
              </p>
            </div>
          </div>

          {/* Edit / Cancel button */}
          {!editing ? (
            <button onClick={handleEditClick} className="btn-secondary flex items-center gap-2 text-sm">
              <MdEdit /> Edit Profile
            </button>
          ) : (
            <button onClick={() => setEditing(false)} className="btn-secondary flex items-center gap-2 text-sm">
              <MdClose /> Cancel
            </button>
          )}
        </div>

        {/* ====== EDIT FORM ====== */}
        {editing && (
          <div className="border-t border-gray-100 pt-5 space-y-4">
            <h4 className="font-medium text-gray-900">Edit Information</h4>

            {/* Name */}
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Full Name</label>
              <div className="relative">
                <MdPerson className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
                <input
                  type="text"
                  name="name"
                  value={formData.name}
                  onChange={handleChange}
                  className={`input-field pl-9 ${errors.name ? 'border-red-400' : ''}`}
                />
              </div>
              {errors.name && <p className="mt-1 text-xs text-red-500">{errors.name}</p>}
            </div>

            {/* Email */}
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Email Address</label>
              <div className="relative">
                <MdEmail className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
                <input
                  type="email"
                  name="email"
                  value={formData.email}
                  onChange={handleChange}
                  className={`input-field pl-9 ${errors.email ? 'border-red-400' : ''}`}
                />
              </div>
              {errors.email && <p className="mt-1 text-xs text-red-500">{errors.email}</p>}
            </div>

            <button
              onClick={handleSave}
              disabled={saving}
              className="btn-primary flex items-center gap-2"
            >
              {saving ? <><InlineLoader /> Saving...</> : <><MdSave /> Save Changes</>}
            </button>
          </div>
        )}
      </div>

      {/* ====== TASK STATISTICS ====== */}
      <div>
        <h3 className="font-semibold text-gray-900 mb-4">Task Statistics</h3>
        <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
          <StatCard title="Total"       value={profile?.totalTasks      || 0} icon={MdTask}        color="text-blue-600"   bgColor="bg-blue-50"   />
          <StatCard title="Completed"   value={profile?.completedTasks  || 0} icon={MdCheckCircle} color="text-green-600"  bgColor="bg-green-50"  />
          <StatCard title="In Progress" value={profile?.inProgressTasks || 0} icon={MdAutorenew}   color="text-yellow-600" bgColor="bg-yellow-50" />
          <StatCard title="Pending"     value={profile?.pendingTasks    || 0} icon={MdPending}     color="text-red-600"    bgColor="bg-red-50"    />
        </div>
      </div>

      {/* ====== COMPLETION PROGRESS ====== */}
      <div className="card">
        <div className="flex items-center justify-between mb-3">
          <h3 className="font-semibold text-gray-900">Completion Rate</h3>
          <span className="text-xl font-bold text-blue-600">{completionRate}%</span>
        </div>
        <div className="w-full bg-gray-100 rounded-full h-3">
          <div
            className="bg-blue-600 h-3 rounded-full transition-all duration-700"
            style={{ width: `${completionRate}%` }}
          />
        </div>
        <p className="text-sm text-gray-500 mt-2">
          You've completed {profile?.completedTasks} out of {profile?.totalTasks} tasks.
          {completionRate >= 80 && ' 🎉 Great work!'}
          {completionRate > 0 && completionRate < 80 && ' Keep going!'}
          {completionRate === 0 && profile?.totalTasks > 0 && ' Start completing tasks!'}
        </p>
      </div>

    </div>
  )
}
