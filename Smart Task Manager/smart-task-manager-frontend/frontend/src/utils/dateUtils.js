/**
 * ====================================================
 * dateUtils.js - Date Formatting Helpers
 * ====================================================
 *
 * Centralizes all date formatting logic so components
 * don't need to know about date-fns or formatting details.
 */

/**
 * Format a date string for display.
 * Input:  "2024-12-31" (from API)
 * Output: "Dec 31, 2024"
 */
export function formatDate(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr + 'T00:00:00') // avoid timezone shift
  return date.toLocaleDateString('en-US', {
    month: 'short',
    day: 'numeric',
    year: 'numeric',
  })
}

/**
 * Format a full datetime string.
 * Input:  "2024-12-31T10:30:00"
 * Output: "Dec 31, 2024 · 10:30 AM"
 */
export function formatDateTime(dateTimeStr) {
  if (!dateTimeStr) return ''
  const date = new Date(dateTimeStr)
  return date.toLocaleDateString('en-US', {
    month: 'short', day: 'numeric', year: 'numeric',
    hour: 'numeric', minute: '2-digit',
  })
}

/**
 * Check if a date is in the past (overdue).
 * Returns false for null/undefined dates.
 */
export function isOverdue(dateStr) {
  if (!dateStr) return false
  const due = new Date(dateStr + 'T23:59:59')
  return due < new Date()
}

/**
 * Get a relative time string.
 * "2 days ago", "in 3 days", "today"
 */
export function relativeTime(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr + 'T00:00:00')
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  const diffDays = Math.round((date - today) / (1000 * 60 * 60 * 24))

  if (diffDays === 0) return 'Today'
  if (diffDays === 1) return 'Tomorrow'
  if (diffDays === -1) return 'Yesterday'
  if (diffDays > 1) return `In ${diffDays} days`
  return `${Math.abs(diffDays)} days ago`
}
