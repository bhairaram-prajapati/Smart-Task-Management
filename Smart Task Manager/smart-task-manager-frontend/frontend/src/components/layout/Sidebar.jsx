/**
 * ====================================================
 * Sidebar.jsx - Left Navigation Panel
 * ====================================================
 *
 * Responsive sidebar:
 * - Desktop: always visible (fixed left)
 * - Mobile: slides in as an overlay (controlled by parent)
 *
 * Uses NavLink from react-router-dom which automatically
 * adds an "active" class when the current URL matches.
 */
import { NavLink } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import {
  MdDashboard,
  MdTask,
  MdPerson,
  MdClose,
  MdCheckCircle
} from 'react-icons/md'

// Navigation items configuration
// Easy to add new items — just add to this array
const navItems = [
  {
    path: '/dashboard',
    label: 'Dashboard',
    icon: MdDashboard,
  },
  {
    path: '/tasks',
    label: 'My Tasks',
    icon: MdTask,
  },
  {
    path: '/profile',
    label: 'Profile',
    icon: MdPerson,
  },
]

export default function Sidebar({ isOpen, onClose }) {
  const { user } = useAuth()

  return (
    /*
     * CLASSES EXPLAINED:
     * fixed inset-y-0 left-0 = fixed position, full height, left side
     * z-30 = above the overlay (z-20)
     * w-64 = 256px wide
     * transform transition-transform = enables CSS transition
     * lg:translate-x-0 = always visible on large screens
     * -translate-x-full = hidden (off-screen) on mobile by default
     * translate-x-0 = visible (slid in) when isOpen=true
     */
    <aside className={`
      fixed inset-y-0 left-0 z-30 w-64
      bg-white border-r border-gray-100
      flex flex-col
      transform transition-transform duration-300 ease-in-out
      lg:translate-x-0 lg:static lg:z-auto
      ${isOpen ? 'translate-x-0' : '-translate-x-full'}
    `}>
      {/* ====== LOGO / HEADER ====== */}
      <div className="flex items-center justify-between h-16 px-6 border-b border-gray-100">
        <div className="flex items-center gap-2">
          <div className="w-8 h-8 bg-blue-600 rounded-lg flex items-center justify-center">
            <MdCheckCircle className="text-white text-lg" />
          </div>
          <span className="font-bold text-gray-900 text-lg">TaskFlow</span>
        </div>

        {/* Close button (mobile only) */}
        <button
          onClick={onClose}
          className="lg:hidden p-1 rounded-lg hover:bg-gray-100 text-gray-500"
        >
          <MdClose className="text-xl" />
        </button>
      </div>

      {/* ====== NAVIGATION LINKS ====== */}
      <nav className="flex-1 px-4 py-6 space-y-1 overflow-y-auto">
        {navItems.map(({ path, label, icon: Icon }) => (
          <NavLink
            key={path}
            to={path}
            onClick={onClose} // Close sidebar on mobile after navigation
            /*
             * NavLink's className can be a function!
             * It receives { isActive } and returns the class string.
             * This gives the active link a different style.
             */
            className={({ isActive }) => `
              flex items-center gap-3 px-3 py-2.5 rounded-lg
              text-sm font-medium transition-colors duration-150
              ${isActive
                ? 'bg-blue-50 text-blue-700'
                : 'text-gray-600 hover:bg-gray-50 hover:text-gray-900'
              }
            `}
          >
            <Icon className={`text-xl flex-shrink-0`} />
            {label}
          </NavLink>
        ))}
      </nav>

      {/* ====== USER INFO AT BOTTOM ====== */}
      <div className="p-4 border-t border-gray-100">
        <div className="flex items-center gap-3 px-2">
          {/* Avatar: colored circle with user's initial */}
          <div className="w-8 h-8 rounded-full bg-blue-100 flex items-center justify-center flex-shrink-0">
            <span className="text-sm font-semibold text-blue-700">
              {user?.name?.charAt(0).toUpperCase()}
            </span>
          </div>
          <div className="overflow-hidden">
            <p className="text-sm font-medium text-gray-900 truncate">{user?.name}</p>
            <p className="text-xs text-gray-500 truncate">{user?.email}</p>
          </div>
        </div>
      </div>
    </aside>
  )
}
