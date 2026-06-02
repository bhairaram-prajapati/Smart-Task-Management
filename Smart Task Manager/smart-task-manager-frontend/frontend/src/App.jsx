/**
 * ====================================================
 * App.jsx - Root Application Component
 * ====================================================
 *
 * Sets up:
 * 1. React Router (BrowserRouter + Routes)
 * 2. AuthProvider (global auth state)
 * 3. Toast notifications (react-hot-toast)
 * 4. All page routes
 *
 * ====================================================
 * ROUTING STRUCTURE:
 * ====================================================
 *
 * Public routes (no auth needed):
 *   /login    → Login page
 *   /register → Register page
 *   /         → Redirects to /dashboard
 *
 * Protected routes (JWT required):
 *   /dashboard → Dashboard page
 *   /tasks     → Task management page
 *   /profile   → User profile page
 *
 * React Router v6 uses <Routes> + <Route> (not Switch).
 * <Route element={...}> renders the component when path matches.
 */
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import { Toaster } from 'react-hot-toast'
import { AuthProvider } from './context/AuthContext'
import ProtectedRoute from './routes/ProtectedRoute'
import DashboardLayout from './layouts/DashboardLayout'

// Pages (lazy imports could be used for code splitting in production)
import LoginPage from './pages/LoginPage'
import RegisterPage from './pages/RegisterPage'
import DashboardPage from './pages/DashboardPage'
import TasksPage from './pages/TasksPage'
import ProfilePage from './pages/ProfilePage'

export default function App() {
  return (
    /*
     * AuthProvider wraps everything so ALL components can
     * access authentication state via useAuth().
     */
    <AuthProvider>
      {/*
       * BrowserRouter uses the HTML5 History API for clean URLs.
       * (Not HashRouter which adds #/ to URLs)
       */}
      <BrowserRouter>
        <Routes>
          {/* ====================================================
              PUBLIC ROUTES
              ==================================================== */}

          {/* Root path: redirect to dashboard */}
          <Route path="/" element={<Navigate to="/dashboard" replace />} />

          {/* Login page */}
          <Route path="/login" element={<LoginPage />} />

          {/* Register page */}
          <Route path="/register" element={<RegisterPage />} />

          {/* ====================================================
              PROTECTED ROUTES (wrapped in DashboardLayout)
              ==================================================== */}

          {/*
           * All authenticated pages share the DashboardLayout
           * (sidebar + navbar). Nested routes render inside
           * the layout's <Outlet /> component.
           */}
          <Route path="/" element={
            <ProtectedRoute>
              <DashboardLayout />
            </ProtectedRoute>
          }>
            <Route path="dashboard" element={<DashboardPage />} />
            <Route path="tasks" element={<TasksPage />} />
            <Route path="profile" element={<ProfilePage />} />
          </Route>

          {/* Catch-all: redirect unknown URLs to dashboard */}
          <Route path="*" element={<Navigate to="/dashboard" replace />} />
        </Routes>

        {/*
         * Toaster: renders toast notification containers.
         * react-hot-toast's toast.success/error functions
         * create notifications that appear here.
         *
         * position="top-right": notifications appear top-right
         * toastOptions: default styles for all toasts
         */}
        <Toaster
          position="top-right"
          toastOptions={{
            duration: 3000,
            style: {
              background: '#363636',
              color: '#fff',
              borderRadius: '10px',
              fontSize: '14px',
            },
            success: {
              iconTheme: { primary: '#10b981', secondary: '#fff' },
            },
            error: {
              iconTheme: { primary: '#ef4444', secondary: '#fff' },
            },
          }}
        />
      </BrowserRouter>
    </AuthProvider>
  )
}
