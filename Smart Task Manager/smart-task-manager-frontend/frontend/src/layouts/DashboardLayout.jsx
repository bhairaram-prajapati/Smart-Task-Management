/**
 * ====================================================
 * DashboardLayout.jsx - Main App Shell
 * ====================================================
 *
 * This is the outer shell for all authenticated pages.
 * It contains:
 * - Sidebar (left navigation)
 * - Navbar (top bar)
 * - Main content area (where pages render)
 *
 * <Outlet /> is React Router v6's way of rendering
 * child routes inside a parent layout.
 * When URL = /dashboard, <Outlet /> renders <DashboardPage />
 * When URL = /tasks,     <Outlet /> renders <TasksPage />
 */
import { useState } from 'react'
import { Outlet } from 'react-router-dom'
import Sidebar from '../components/layout/Sidebar'
import Navbar from '../components/layout/Navbar'

export default function DashboardLayout() {
  // Controls sidebar open/closed on mobile
  const [sidebarOpen, setSidebarOpen] = useState(false)

  return (
    <div className="flex h-screen bg-gray-50 overflow-hidden">
      {/* ====== SIDEBAR ====== */}
      {/* Mobile overlay: clicking outside closes sidebar */}
      {sidebarOpen && (
        <div
          className="fixed inset-0 bg-black bg-opacity-50 z-20 lg:hidden"
          onClick={() => setSidebarOpen(false)}
        />
      )}

      <Sidebar
        isOpen={sidebarOpen}
        onClose={() => setSidebarOpen(false)}
      />

      {/* ====== MAIN CONTENT AREA ====== */}
      <div className="flex-1 flex flex-col overflow-hidden">
        {/* Top navbar */}
        <Navbar onMenuClick={() => setSidebarOpen(true)} />

        {/* Page content (scrollable) */}
        <main className="flex-1 overflow-y-auto p-6">
          <div className="max-w-7xl mx-auto fade-in">
            {/* Child route renders here */}
            <Outlet />
          </div>
        </main>
      </div>
    </div>
  )
}
