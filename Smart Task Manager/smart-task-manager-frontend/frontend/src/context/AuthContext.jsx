/**
 * ====================================================
 * AuthContext.jsx - Authentication State Management
 * ====================================================
 *
 * Context API = React's built-in state management for
 * data that needs to be accessible anywhere in the app.
 *
 * WITHOUT Context: we'd pass user data as props
 * through every component (prop drilling — messy!):
 * App → Layout → Sidebar → NavItem → UserBadge (needs user!)
 *
 * WITH Context: any component can access the user directly:
 * import { useAuth } from '../context/AuthContext'
 * const { user, logout } = useAuth()
 *
 * ====================================================
 * WHAT IS STORED IN AUTH CONTEXT:
 * ====================================================
 * - user: the logged-in user object (name, email, id)
 * - token: JWT token string
 * - isAuthenticated: boolean
 * - login(userData): called after successful login
 * - logout(): clears everything
 * - loading: true while checking localStorage on mount
 *
 * ====================================================
 * JWT TOKEN STORAGE:
 * ====================================================
 * We store the JWT in localStorage.
 * This means it PERSISTS across page refreshes.
 * When the app loads, we check localStorage for an
 * existing token and restore the session automatically.
 *
 * Security note: For production, consider httpOnly cookies.
 * For learning/portfolio projects, localStorage is fine.
 */
import { createContext, useContext, useState, useEffect } from 'react'
import { axiosInstance } from '../services/api'

// 1. Create the context object
// The default value (null) is only used if a component
// tries to useContext OUTSIDE of the Provider — this shouldn't happen.
const AuthContext = createContext(null)

/**
 * AuthProvider Component
 *
 * Wrap your entire app with this so every component
 * can access authentication state.
 *
 * In App.jsx: <AuthProvider><App /></AuthProvider>
 */
export function AuthProvider({ children }) {
  // user = the logged-in user's data (name, email, id, etc.)
  const [user, setUser] = useState(null)

  // loading = true while we're checking localStorage on initial load
  // Prevents a flash of the login page when user is already logged in
  const [loading, setLoading] = useState(true)

  /**
   * On app startup, check if user was previously logged in.
   * If JWT token exists in localStorage, restore the session.
   *
   * useEffect with empty [] runs ONCE when component mounts.
   * This is equivalent to componentDidMount in class components.
   */
  useEffect(() => {
    const token = localStorage.getItem('token')
    const savedUser = localStorage.getItem('user')

    if (token && savedUser) {
      try {
        const parsedUser = JSON.parse(savedUser)
        setUser(parsedUser)
        // Set the token in axios so it's sent with every request
        axiosInstance.defaults.headers.common['Authorization'] = `Bearer ${token}`
      } catch (error) {
        // If JSON.parse fails (corrupted data), clear localStorage
        localStorage.removeItem('token')
        localStorage.removeItem('user')
      }
    }

    setLoading(false) // Done checking — hide the loading state
  }, [])

  /**
   * Login function.
   * Called by Login and Register pages after successful API response.
   *
   * @param {Object} userData - { token, id, name, email, createdAt }
   */
  const login = (userData) => {
    const { token, ...userInfo } = userData

    // Save to state (React re-renders components using this)
    setUser(userInfo)

    // Save to localStorage (persists across page refreshes)
    localStorage.setItem('token', token)
    localStorage.setItem('user', JSON.stringify(userInfo))

    // Attach token to all future axios requests
    axiosInstance.defaults.headers.common['Authorization'] = `Bearer ${token}`
  }

  /**
   * Logout function.
   * Clears everything — state, localStorage, axios headers.
   * Router then redirects to login page.
   */
  const logout = () => {
    setUser(null)
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    // Remove Authorization header from axios
    delete axiosInstance.defaults.headers.common['Authorization']
  }

  /**
   * Update the user info in context (e.g., after profile update).
   */
  const updateUser = (updatedUser) => {
    setUser(updatedUser)
    localStorage.setItem('user', JSON.stringify(updatedUser))
  }

  // The value object is what all consumers (useAuth()) receive
  const value = {
    user,
    isAuthenticated: !!user,  // Convert to boolean: !!null = false, !!{} = true
    loading,
    login,
    logout,
    updateUser,
  }

  // 2. Provide the context value to all children
  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  )
}

/**
 * Custom Hook: useAuth()
 *
 * A clean way to consume the AuthContext.
 * Instead of: const auth = useContext(AuthContext)
 * You write:   const { user, logout } = useAuth()
 *
 * Also adds a safety check — throws if used outside AuthProvider.
 */
export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider')
  }
  return context
}
