/**
 * ====================================================
 * DashboardPage.jsx
 * ====================================================
 * Shows overview stats + recent tasks list.
 * Fetches profile (for stats) and tasks on mount.
 */
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { userApi, taskApi } from '../services/api'
import { StatCard, Loader, EmptyState, StatusBadge, PriorityBadge } from '../components/common'
import {
  MdTask, MdCheckCircle, MdPending, MdAutorenew,
  MdAdd, MdArrowForward
} from 'react-icons/md'
import { formatDate } from '../utils/dateUtils'
import toast from 'react-hot-toast'

export default function DashboardPage() {
  const { user } = useAuth()
  const navigate = useNavigate()

  const [profile, setProfile]       = useState(null)
  const [recentTasks, setRecentTasks] = useState([])
  const [loading, setLoading]       = useState(true)

  useEffect(() => {
    const fetchData = async () => {
      try {
        // Fetch profile stats and recent tasks in parallel
        const [profileRes, tasksRes] = await Promise.all([
          userApi.getProfile(),
          taskApi.getTasks(0, 5), // just first 5 for "recent"
        ])
        setProfile(profileRes.data.data)
        setRecentTasks(tasksRes.data.data.content)
      } catch (err) {
        toast.error('Failed to load dashboard')
      } finally {
        setLoading(false)
      }
    }
    fetchData()
  }, [])

  if (loading) return <Loader size="lg" />

  const completionRate = profile?.totalTasks > 0
    ? Math.round((profile.completedTasks / profile.totalTasks) * 100)
    : 0

  return (
    <div className="space-y-6 fade-in">

      {/* ====== WELCOME HEADER ====== */}
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">
            Good day, {user?.name?.split(' ')[0]} 👋
          </h2>
          <p className="text-gray-500 mt-1">Here's what's happening with your tasks today.</p>
        </div>
        <button
          onClick={() => navigate('/tasks')}
          className="btn-primary flex items-center gap-2"
        >
          <MdAdd className="text-lg" />
          New Task
        </button>
      </div>

      {/* ====== STAT CARDS ====== */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard
          title="Total Tasks"
          value={profile?.totalTasks || 0}
          icon={MdTask}
          color="text-blue-600"
          bgColor="bg-blue-50"
        />
        <StatCard
          title="Completed"
          value={profile?.completedTasks || 0}
          icon={MdCheckCircle}
          color="text-green-600"
          bgColor="bg-green-50"
        />
        <StatCard
          title="In Progress"
          value={profile?.inProgressTasks || 0}
          icon={MdAutorenew}
          color="text-yellow-600"
          bgColor="bg-yellow-50"
        />
        <StatCard
          title="Pending"
          value={profile?.pendingTasks || 0}
          icon={MdPending}
          color="text-red-600"
          bgColor="bg-red-50"
        />
      </div>

      {/* ====== PROGRESS BAR ====== */}
      <div className="card">
        <div className="flex items-center justify-between mb-3">
          <div>
            <h3 className="font-semibold text-gray-900">Overall Progress</h3>
            <p className="text-sm text-gray-500 mt-0.5">
              {profile?.completedTasks} of {profile?.totalTasks} tasks completed
            </p>
          </div>
          <span className="text-2xl font-bold text-blue-600">{completionRate}%</span>
        </div>
        <div className="w-full bg-gray-100 rounded-full h-3">
          <div
            className="bg-blue-600 h-3 rounded-full transition-all duration-700"
            style={{ width: `${completionRate}%` }}
          />
        </div>
      </div>

      {/* ====== RECENT TASKS ====== */}
      <div className="card">
        <div className="flex items-center justify-between mb-4">
          <h3 className="font-semibold text-gray-900">Recent Tasks</h3>
          <button
            onClick={() => navigate('/tasks')}
            className="text-sm text-blue-600 hover:text-blue-700 flex items-center gap-1 font-medium"
          >
            View all <MdArrowForward />
          </button>
        </div>

        {recentTasks.length === 0 ? (
          <EmptyState
            icon={MdTask}
            title="No tasks yet"
            description="Create your first task to get started."
            action={
              <button onClick={() => navigate('/tasks')} className="btn-primary">
                Create Task
              </button>
            }
          />
        ) : (
          <div className="divide-y divide-gray-50">
            {recentTasks.map(task => (
              <div key={task.id} className="py-3 flex items-center gap-3">
                {/* Status dot */}
                <div className={`w-2 h-2 rounded-full flex-shrink-0 ${
                  task.status === 'COMPLETED' ? 'bg-green-500' :
                  task.status === 'IN_PROGRESS' ? 'bg-blue-500' : 'bg-gray-300'
                }`} />

                {/* Title */}
                <span className={`flex-1 text-sm font-medium truncate ${
                  task.status === 'COMPLETED' ? 'line-through text-gray-400' : 'text-gray-700'
                }`}>
                  {task.title}
                </span>

                {/* Badges */}
                <div className="flex items-center gap-2 flex-shrink-0">
                  <PriorityBadge priority={task.priority} />
                  <StatusBadge status={task.status} />
                  {task.dueDate && (
                    <span className="text-xs text-gray-400 hidden sm:block">
                      {formatDate(task.dueDate)}
                    </span>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

    </div>
  )
}
