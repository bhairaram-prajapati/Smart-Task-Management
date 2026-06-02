/**
 * ====================================================
 * useTasks.js - Custom Hook for Task Data
 * ====================================================
 *
 * Custom hooks extract reusable stateful logic from components.
 * Without this hook, TasksPage would be 300+ lines.
 * With it, the page focuses on UI while the hook handles data.
 *
 * Rules of Hooks:
 * 1. Only call hooks at the top level (never inside if/loop)
 * 2. Only call hooks from React function components or custom hooks
 * 3. Custom hook names MUST start with "use"
 */
import { useState, useEffect, useCallback } from 'react'
import { taskApi } from '../services/api'
import toast from 'react-hot-toast'

export function useTasks() {
  const [tasks, setTasks] = useState([])          // Current page tasks
  const [loading, setLoading] = useState(true)     // Initial load
  const [actionLoading, setActionLoading] = useState(false) // Create/Update/Delete
  const [currentPage, setCurrentPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [totalElements, setTotalElements] = useState(0)
  const [statusFilter, setStatusFilter] = useState('')
  const [searchQuery, setSearchQuery] = useState('')
  const PAGE_SIZE = 10

  /**
   * Fetch tasks from the API.
   * useCallback memoizes the function so it doesn't change on every render,
   * preventing infinite loops in useEffect dependencies.
   */
  const fetchTasks = useCallback(async (page = 0, status = '', search = '') => {
    setLoading(true)
    try {
      let res
      if (search.trim()) {
        res = await taskApi.searchTasks(search.trim(), page, PAGE_SIZE)
      } else {
        res = await taskApi.getTasks(page, PAGE_SIZE, status)
      }

      // Spring Page object shape:
      // { content: [...], totalPages, totalElements, number (currentPage) }
      const pageData = res.data.data
      setTasks(pageData.content)
      setTotalPages(pageData.totalPages)
      setTotalElements(pageData.totalElements)
      setCurrentPage(pageData.number)
    } catch (err) {
      toast.error('Failed to load tasks')
    } finally {
      setLoading(false)
    }
  }, [])

  // Re-fetch when page, filter, or search changes
  useEffect(() => {
    fetchTasks(currentPage, statusFilter, searchQuery)
  }, [currentPage, statusFilter, searchQuery, fetchTasks])

  // ====== CREATE ======
  const createTask = async (data) => {
    setActionLoading(true)
    try {
      await taskApi.createTask(data)
      toast.success('Task created!')
      // Go back to page 0 to see the new task
      setCurrentPage(0)
      await fetchTasks(0, statusFilter, searchQuery)
      return true // Signal success to the form
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to create task')
      return false
    } finally {
      setActionLoading(false)
    }
  }

  // ====== UPDATE ======
  const updateTask = async (id, data) => {
    setActionLoading(true)
    try {
      await taskApi.updateTask(id, data)
      toast.success('Task updated!')
      await fetchTasks(currentPage, statusFilter, searchQuery)
      return true
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to update task')
      return false
    } finally {
      setActionLoading(false)
    }
  }

  // ====== DELETE ======
  const deleteTask = async (id) => {
    if (!window.confirm('Delete this task?')) return
    setActionLoading(true)
    try {
      await taskApi.deleteTask(id)
      toast.success('Task deleted')
      // If we deleted the last item on this page, go back one page
      const newPage = tasks.length === 1 && currentPage > 0 ? currentPage - 1 : currentPage
      await fetchTasks(newPage, statusFilter, searchQuery)
    } catch (err) {
      toast.error('Failed to delete task')
    } finally {
      setActionLoading(false)
    }
  }

  // ====== QUICK STATUS CHANGE ======
  const changeStatus = async (id, newStatus) => {
    const task = tasks.find(t => t.id === id)
    if (!task) return
    await updateTask(id, { ...task, status: newStatus })
  }

  // ====== FILTER HANDLERS ======
  const handleFilterChange = (status) => {
    setStatusFilter(status)
    setCurrentPage(0) // Reset to first page on filter change
  }

  const handleSearch = (query) => {
    setSearchQuery(query)
    setCurrentPage(0)
  }

  return {
    tasks,
    loading,
    actionLoading,
    currentPage,
    totalPages,
    totalElements,
    statusFilter,
    searchQuery,
    createTask,
    updateTask,
    deleteTask,
    changeStatus,
    handleFilterChange,
    handleSearch,
    setCurrentPage,
  }
}

// ====================================================
// useProfile - Custom Hook for User Profile
// ====================================================
import { userApi } from '../services/api'

export function useProfile() {
  const [profile, setProfile] = useState(null)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)

  useEffect(() => {
    fetchProfile()
  }, [])

  const fetchProfile = async () => {
    setLoading(true)
    try {
      const res = await userApi.getProfile()
      setProfile(res.data.data)
    } catch (err) {
      toast.error('Failed to load profile')
    } finally {
      setLoading(false)
    }
  }

  const updateProfile = async (data) => {
    setSaving(true)
    try {
      const res = await userApi.updateProfile(data)
      setProfile(res.data.data)
      toast.success('Profile updated!')
      return true
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to update profile')
      return false
    } finally {
      setSaving(false)
    }
  }

  return { profile, loading, saving, updateProfile, refetch: fetchProfile }
}
