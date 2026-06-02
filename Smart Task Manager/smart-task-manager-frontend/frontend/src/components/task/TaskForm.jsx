/**
 * ====================================================
 * TaskForm.jsx - Create / Edit Task Form
 * ====================================================
 *
 * Reusable form used for both creating new tasks
 * and editing existing ones.
 *
 * Props:
 * - task: existing task data (null for create, object for edit)
 * - onSubmit: called with form data when form is submitted
 * - onCancel: called when user clicks Cancel
 * - isLoading: shows spinner on submit button when true
 *
 * ====================================================
 * CONTROLLED FORM PATTERN:
 * ====================================================
 * Every input is "controlled" — its value is stored in React state.
 * onChange updates state on every keystroke.
 * This is the standard React pattern for forms.
 *
 * Uncontrolled forms use refs — simpler but less flexible.
 */
import { useState } from 'react'
import { InlineLoader } from '../common'

// Form default values
const defaultValues = {
  title: '',
  description: '',
  status: 'PENDING',
  priority: 'MEDIUM',
  dueDate: '',
}

export default function TaskForm({ task, onSubmit, onCancel, isLoading }) {
  /**
   * Initialize form state.
   * If editing (task prop provided): pre-populate with existing values.
   * If creating (task = null): use defaults.
   *
   * task?.dueDate?.split('T')[0] handles ISO date strings.
   * LocalDate from Java comes as "2024-12-31", which is perfect for input[type=date].
   */
  const [formData, setFormData] = useState({
    title:       task?.title       || '',
    description: task?.description || '',
    status:      task?.status      || 'PENDING',
    priority:    task?.priority    || 'MEDIUM',
    dueDate:     task?.dueDate     || '',
  })

  // Form validation errors
  const [errors, setErrors] = useState({})

  /**
   * Generic change handler.
   * Works for all input types: text, textarea, select.
   * { name, value } destructuring reads the input's name attribute.
   */
  const handleChange = (e) => {
    const { name, value } = e.target
    setFormData(prev => ({ ...prev, [name]: value }))
    // Clear error when user types
    if (errors[name]) {
      setErrors(prev => ({ ...prev, [name]: '' }))
    }
  }

  /**
   * Client-side validation before submitting.
   * Returns true if valid, false if errors found.
   */
  const validate = () => {
    const newErrors = {}
    if (!formData.title.trim()) {
      newErrors.title = 'Title is required'
    } else if (formData.title.length > 200) {
      newErrors.title = 'Title must be under 200 characters'
    }
    setErrors(newErrors)
    return Object.keys(newErrors).length === 0
  }

  const handleSubmit = (e) => {
    e.preventDefault() // Prevent browser page reload on form submit

    if (!validate()) return // Stop if validation fails

    // Build the payload — only include dueDate if it's set
    const payload = {
      title: formData.title.trim(),
      description: formData.description.trim() || null,
      status: formData.status,
      priority: formData.priority,
      dueDate: formData.dueDate || null,
    }

    onSubmit(payload)
  }

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      {/* ====== TITLE ====== */}
      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">
          Title <span className="text-red-500">*</span>
        </label>
        <input
          type="text"
          name="title"
          value={formData.title}
          onChange={handleChange}
          placeholder="What needs to be done?"
          className={`input-field ${errors.title ? 'border-red-400 focus:ring-red-400' : ''}`}
          autoFocus
        />
        {errors.title && (
          <p className="mt-1 text-xs text-red-500">{errors.title}</p>
        )}
      </div>

      {/* ====== DESCRIPTION ====== */}
      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">
          Description
        </label>
        <textarea
          name="description"
          value={formData.description}
          onChange={handleChange}
          placeholder="Add more details... (optional)"
          rows={3}
          className="input-field resize-none"
        />
      </div>

      {/* ====== STATUS + PRIORITY (side by side) ====== */}
      <div className="grid grid-cols-2 gap-4">
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">Status</label>
          <select
            name="status"
            value={formData.status}
            onChange={handleChange}
            className="input-field"
          >
            <option value="PENDING">Pending</option>
            <option value="IN_PROGRESS">In Progress</option>
            <option value="COMPLETED">Completed</option>
          </select>
        </div>

        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">Priority</label>
          <select
            name="priority"
            value={formData.priority}
            onChange={handleChange}
            className="input-field"
          >
            <option value="LOW">Low</option>
            <option value="MEDIUM">Medium</option>
            <option value="HIGH">High</option>
          </select>
        </div>
      </div>

      {/* ====== DUE DATE ====== */}
      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">
          Due Date
        </label>
        <input
          type="date"
          name="dueDate"
          value={formData.dueDate}
          onChange={handleChange}
          min={new Date().toISOString().split('T')[0]} // Can't set past dates
          className="input-field"
        />
      </div>

      {/* ====== ACTION BUTTONS ====== */}
      <div className="flex gap-3 pt-2">
        <button
          type="submit"
          disabled={isLoading}
          className="btn-primary flex-1 flex items-center justify-center gap-2"
        >
          {isLoading ? (
            <>
              <InlineLoader />
              Saving...
            </>
          ) : (
            task ? 'Update Task' : 'Create Task'
          )}
        </button>
        <button
          type="button"
          onClick={onCancel}
          className="btn-secondary flex-1"
        >
          Cancel
        </button>
      </div>
    </form>
  )
}
