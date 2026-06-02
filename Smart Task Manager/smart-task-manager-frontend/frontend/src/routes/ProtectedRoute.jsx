/**
 * ====================================================
 * ProtectedRoute.jsx
 * ====================================================
 *
 * Prevents unauthenticated users from accessing
 * private pages like Dashboard, Tasks, Profile.
 *
 * HOW IT WORKS:
 * 1. Check if user is authenticated (has valid token)
 * 2. If YES → render the requested page
 * 3. If NO  → redirect to /login
 *
 * USAGE in App.jsx:
 * <Route path="/dashboard" element={
 *   <ProtectedRoute>
 *     <Dashboard />
 *   </ProtectedRoute>
 * } />
 *
 * The 'loading' check prevents a flash of the login page
 * when the user IS logged in but AuthContext hasn't loaded yet.
 */
import { Navigate, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function ProtectedRoute({ children }) {
  const { isAuthenticated, loading } = useAuth()

  // Get current URL so we can redirect back after login
  const location = useLocation()

  // Still checking localStorage for existing session
  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="spinner h-10 w-10"></div>
      </div>
    )
  }

  // Not authenticated: redirect to login
  // `state: { from: location }` saves where they were trying to go
  // After login, we can redirect them back there
  if (!isAuthenticated) {
    return <Navigate to="/login" state={{ from: location }} replace />
  }

  // Authenticated: render the protected page
  return children
}
