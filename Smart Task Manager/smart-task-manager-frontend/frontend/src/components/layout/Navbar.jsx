/**
 * ====================================================
 * Navbar.jsx - Top Navigation Bar
 * ====================================================
 *
 * Shows:
 * - Hamburger menu (mobile only, opens sidebar)
 * - Current page title (derived from URL)
 * - User avatar with dropdown (logout, profile link)
 */
import { useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { MdMenu, MdLogout, MdPerson } from 'react-icons/md'
import toast from 'react-hot-toast'

// Map URL paths to human-readable page titles
const pageTitles = {
  '/dashboard': 'Dashboard',
  '/tasks':     'My Tasks',
  '/profile':   'Profile',
}

export default function Navbar({ onMenuClick }) {
  const { user, logout } = useAuth()
  const location = useLocation()
  const navigate = useNavigate()
  const [dropdownOpen, setDropdownOpen] = useState(false)

  // Get current page title from URL
  const pageTitle = pageTitles[location.pathname] || 'TaskFlow'

  const handleLogout = () => {
    logout()
    toast.success('Logged out successfully')
    navigate('/login')
  }

  return (
    <header className="h-16 bg-white border-b border-gray-100 flex items-center px-6 gap-4">
      {/* ====== HAMBURGER MENU (mobile) ====== */}
      <button
        onClick={onMenuClick}
        className="lg:hidden p-2 rounded-lg hover:bg-gray-100 text-gray-600"
        aria-label="Open menu"
      >
        <MdMenu className="text-xl" />
      </button>

      {/* ====== PAGE TITLE ====== */}
      <h1 className="text-xl font-semibold text-gray-900 flex-1">{pageTitle}</h1>

      {/* ====== USER DROPDOWN ====== */}
      <div className="relative">
        {/* Avatar button */}
        <button
          onClick={() => setDropdownOpen(!dropdownOpen)}
          className="flex items-center gap-2 p-1 rounded-lg hover:bg-gray-50 transition-colors"
        >
          <div className="w-8 h-8 rounded-full bg-blue-100 flex items-center justify-center">
            <span className="text-sm font-semibold text-blue-700">
              {user?.name?.charAt(0).toUpperCase()}
            </span>
          </div>
          <span className="hidden sm:block text-sm font-medium text-gray-700">
            {user?.name}
          </span>
        </button>

        {/* Dropdown Menu */}
        {dropdownOpen && (
          <>
            {/* Backdrop: clicking outside closes dropdown */}
            <div
              className="fixed inset-0 z-10"
              onClick={() => setDropdownOpen(false)}
            />
            <div className="absolute right-0 mt-2 w-48 bg-white rounded-xl shadow-lg border border-gray-100 py-1 z-20">
              <button
                onClick={() => { navigate('/profile'); setDropdownOpen(false) }}
                className="flex items-center gap-3 w-full px-4 py-2.5 text-sm text-gray-700 hover:bg-gray-50"
              >
                <MdPerson className="text-gray-400" />
                Profile
              </button>
              <hr className="my-1 border-gray-100" />
              <button
                onClick={handleLogout}
                className="flex items-center gap-3 w-full px-4 py-2.5 text-sm text-red-600 hover:bg-red-50"
              >
                <MdLogout className="text-red-400" />
                Logout
              </button>
            </div>
          </>
        )}
      </div>
    </header>
  )
}
