/**
 * ====================================================
 * Common Reusable Components
 * ====================================================
 * Loader, Modal, StatCard, EmptyState, Badge
 * These are small, reusable pieces used across pages.
 */

// ====================================================
// LOADER - Full page loading spinner
// ====================================================
export function Loader({ size = 'md' }) {
  const sizes = { sm: 'h-5 w-5', md: 'h-8 w-8', lg: 'h-12 w-12' }
  return (
    <div className="flex items-center justify-center p-8">
      <div className={`spinner ${sizes[size]}`} />
    </div>
  )
}

// ====================================================
// INLINE LOADER - Small spinner for buttons
// ====================================================
export function InlineLoader() {
  return <div className="spinner h-4 w-4 inline-block" />
}

// ====================================================
// MODAL - Dialog overlay
// ====================================================
/**
 * Reusable modal component.
 * Usage:
 * <Modal isOpen={showModal} onClose={() => setShowModal(false)} title="Create Task">
 *   <TaskForm ... />
 * </Modal>
 */
export function Modal({ isOpen, onClose, title, children }) {
  if (!isOpen) return null

  return (
    // Overlay
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4">
      {/* Dark backdrop */}
      <div
        className="absolute inset-0 bg-black bg-opacity-50 backdrop-blur-sm"
        onClick={onClose}
      />

      {/* Modal box */}
      <div className="relative bg-white rounded-2xl shadow-xl w-full max-w-lg max-h-[90vh] overflow-y-auto fade-in">
        {/* Header */}
        <div className="flex items-center justify-between p-6 border-b border-gray-100">
          <h2 className="text-lg font-semibold text-gray-900">{title}</h2>
          <button
            onClick={onClose}
            className="p-1.5 rounded-lg hover:bg-gray-100 text-gray-400 hover:text-gray-600 transition-colors"
          >
            ✕
          </button>
        </div>

        {/* Content */}
        <div className="p-6">
          {children}
        </div>
      </div>
    </div>
  )
}

// ====================================================
// STAT CARD - Dashboard metric card
// ====================================================
/**
 * Displays a single statistic (number + label + icon).
 * Used in the Dashboard to show task counts.
 *
 * @param {string} title - Label (e.g., "Total Tasks")
 * @param {number} value - The number to display
 * @param {ReactNode} icon - React icon component
 * @param {string} color - Tailwind color class for accent
 * @param {string} bgColor - Background color class
 */
export function StatCard({ title, value, icon: Icon, color, bgColor }) {
  return (
    <div className="card flex items-center gap-4">
      {/* Icon container */}
      <div className={`w-12 h-12 rounded-xl ${bgColor} flex items-center justify-center flex-shrink-0`}>
        <Icon className={`text-2xl ${color}`} />
      </div>

      {/* Text */}
      <div>
        <p className="text-sm text-gray-500 font-medium">{title}</p>
        <p className="text-2xl font-bold text-gray-900">{value}</p>
      </div>
    </div>
  )
}

// ====================================================
// EMPTY STATE - Shown when no data exists
// ====================================================
export function EmptyState({ icon: Icon, title, description, action }) {
  return (
    <div className="flex flex-col items-center justify-center py-16 text-center">
      <div className="w-16 h-16 bg-gray-100 rounded-2xl flex items-center justify-center mb-4">
        <Icon className="text-3xl text-gray-400" />
      </div>
      <h3 className="text-lg font-semibold text-gray-900 mb-1">{title}</h3>
      <p className="text-sm text-gray-500 mb-6 max-w-sm">{description}</p>
      {action}
    </div>
  )
}

// ====================================================
// PRIORITY BADGE - Colored badge for task priority
// ====================================================
export function PriorityBadge({ priority }) {
  const styles = {
    HIGH:   'bg-red-100 text-red-700',
    MEDIUM: 'bg-yellow-100 text-yellow-700',
    LOW:    'bg-green-100 text-green-700',
  }

  return (
    <span className={`inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium ${styles[priority] || styles.MEDIUM}`}>
      {priority?.charAt(0) + priority?.slice(1).toLowerCase()}
    </span>
  )
}

// ====================================================
// STATUS BADGE - Colored badge for task status
// ====================================================
export function StatusBadge({ status }) {
  const styles = {
    PENDING:     'bg-gray-100 text-gray-600',
    IN_PROGRESS: 'bg-blue-100 text-blue-700',
    COMPLETED:   'bg-green-100 text-green-700',
  }

  const labels = {
    PENDING:     'Pending',
    IN_PROGRESS: 'In Progress',
    COMPLETED:   'Completed',
  }

  return (
    <span className={`inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium ${styles[status] || styles.PENDING}`}>
      {labels[status] || status}
    </span>
  )
}

// ====================================================
// PAGINATION COMPONENT
// ====================================================
/**
 * @param {number} currentPage - 0-indexed current page
 * @param {number} totalPages - Total number of pages
 * @param {function} onPageChange - Called with new page number
 */
export function Pagination({ currentPage, totalPages, onPageChange }) {
  if (totalPages <= 1) return null

  return (
    <div className="flex items-center justify-center gap-2 mt-6">
      {/* Previous button */}
      <button
        onClick={() => onPageChange(currentPage - 1)}
        disabled={currentPage === 0}
        className="px-3 py-1.5 text-sm font-medium text-gray-600 hover:text-gray-900 
                   bg-white border border-gray-200 rounded-lg disabled:opacity-40 
                   disabled:cursor-not-allowed hover:bg-gray-50 transition-colors"
      >
        ← Prev
      </button>

      {/* Page numbers */}
      {Array.from({ length: totalPages }, (_, i) => i).map(page => (
        <button
          key={page}
          onClick={() => onPageChange(page)}
          className={`w-8 h-8 text-sm font-medium rounded-lg transition-colors
            ${currentPage === page
              ? 'bg-blue-600 text-white'
              : 'text-gray-600 hover:bg-gray-50 bg-white border border-gray-200'
            }`}
        >
          {page + 1}
        </button>
      ))}

      {/* Next button */}
      <button
        onClick={() => onPageChange(currentPage + 1)}
        disabled={currentPage === totalPages - 1}
        className="px-3 py-1.5 text-sm font-medium text-gray-600 hover:text-gray-900 
                   bg-white border border-gray-200 rounded-lg disabled:opacity-40 
                   disabled:cursor-not-allowed hover:bg-gray-50 transition-colors"
      >
        Next →
      </button>
    </div>
  )
}
