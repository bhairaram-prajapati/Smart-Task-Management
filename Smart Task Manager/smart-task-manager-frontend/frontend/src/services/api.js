/**
 * ====================================================
 * api.js - Axios Configuration and API Services
 * ====================================================
 *
 * This file:
 * 1. Creates a configured Axios instance (base URL, interceptors)
 * 2. Defines all API call functions
 *
 * ====================================================
 * WHY A CENTRALIZED API SERVICE?
 * ====================================================
 *
 * Bad practice (scattered API calls):
 *   // In TaskList.jsx:
 *   const res = await axios.get('http://localhost:8080/api/tasks', {
 *     headers: { Authorization: `Bearer ${token}` }
 *   })
 *
 * Good practice (centralized):
 *   // In api.js: axiosInstance handles base URL and auth headers
 *   // In TaskList.jsx:
 *   const res = await taskApi.getTasks()
 *
 * Benefits:
 * - Change base URL in one place
 * - Auth headers auto-attached by interceptor
 * - Error handling in one place
 * - Easy to mock for testing
 * - Clean component code
 *
 * ====================================================
 * AXIOS INTERCEPTORS:
 * ====================================================
 *
 * Request Interceptor: Runs BEFORE every request is sent
 *   → Attaches JWT token to Authorization header
 *
 * Response Interceptor: Runs on EVERY response
 *   → Handles 401 (token expired) → auto-logout
 *   → Returns data directly (skips .data.data nesting)
 */
import axios from 'axios'

// ====================================================
// CREATE AXIOS INSTANCE
// ====================================================

export const axiosInstance = axios.create({
  // Base URL: all requests are relative to this
  // /api/tasks → http://localhost:8080/api/tasks
  // In production, change this to your deployed backend URL
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080',

  // Default headers for all requests
  headers: {
    'Content-Type': 'application/json',
  },

  // Request timeout: fail if no response in 10 seconds
  timeout: 10000,
})

// ====================================================
// REQUEST INTERCEPTOR
// ====================================================
// Automatically attaches JWT token to every request.
// This runs BEFORE each request is sent.

axiosInstance.interceptors.request.use(
  (config) => {
    // Get token from localStorage
    const token = localStorage.getItem('token')

    // If token exists, add Authorization header
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }

    return config // Return the modified config
  },
  (error) => {
    // Request setup failed (network error, etc.)
    return Promise.reject(error)
  }
)

// ====================================================
// RESPONSE INTERCEPTOR
// ====================================================
// Handles common response scenarios.

axiosInstance.interceptors.response.use(
  (response) => {
    // Successful response (2xx status codes)
    return response
  },
  (error) => {
    // Error response (4xx, 5xx, network errors)

    if (error.response?.status === 401) {
      // 401 Unauthorized = token expired or invalid
      // Clear auth data and redirect to login
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      delete axiosInstance.defaults.headers.common['Authorization']

      // Only redirect if not already on login page
      if (window.location.pathname !== '/login') {
        window.location.href = '/login'
      }
    }

    return Promise.reject(error)
  }
)

// ====================================================
// AUTH API FUNCTIONS
// ====================================================

export const authApi = {
  /**
   * Register a new user.
   * @param {Object} data - { name, email, password }
   * @returns Promise with AuthResponse
   */
  register: (data) => axiosInstance.post('/api/auth/register', data),

  /**
   * Login with email/password.
   * @param {Object} data - { email, password }
   * @returns Promise with AuthResponse (contains JWT token)
   */
  login: (data) => axiosInstance.post('/api/auth/login', data),
}

// ====================================================
// TASK API FUNCTIONS
// ====================================================

export const taskApi = {
  /**
   * Get all tasks with pagination and optional status filter.
   * @param {number} page - Page number (0-indexed)
   * @param {number} size - Items per page
   * @param {string} status - Optional: "PENDING" | "IN_PROGRESS" | "COMPLETED"
   */
  getTasks: (page = 0, size = 10, status = '') => {
    const params = { page, size }
    if (status) params.status = status
    return axiosInstance.get('/api/tasks', { params })
  },

  /**
   * Create a new task.
   * @param {Object} data - { title, description, priority, dueDate, status }
   */
  createTask: (data) => axiosInstance.post('/api/tasks', data),

  /**
   * Update an existing task.
   * @param {number} id - Task ID
   * @param {Object} data - Task fields to update
   */
  updateTask: (id, data) => axiosInstance.put(`/api/tasks/${id}`, data),

  /**
   * Delete a task.
   * @param {number} id - Task ID
   */
  deleteTask: (id) => axiosInstance.delete(`/api/tasks/${id}`),

  /**
   * Search tasks by keyword.
   * @param {string} keyword - Search term
   * @param {number} page - Page number
   * @param {number} size - Items per page
   */
  searchTasks: (keyword, page = 0, size = 10) =>
    axiosInstance.get('/api/tasks/search', { params: { keyword, page, size } }),
}

// ====================================================
// USER API FUNCTIONS
// ====================================================

export const userApi = {
  /**
   * Get current user's profile and task statistics.
   */
  getProfile: () => axiosInstance.get('/api/users/profile'),

  /**
   * Update current user's profile.
   * @param {Object} data - { name?, email? }
   */
  updateProfile: (data) => axiosInstance.put('/api/users/profile', data),
}
