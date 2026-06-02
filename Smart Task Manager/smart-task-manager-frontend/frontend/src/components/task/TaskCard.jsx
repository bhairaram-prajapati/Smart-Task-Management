/**
 * ====================================================
 * TaskCard.jsx - Individual Task Display Card
 * ====================================================
 *
 * Displays a single task with:
 * - Title, description, status, priority badges
 * - Due date with overdue warning
 * - Edit and Delete action buttons
 *
 * Props:
 * - task: the task object from the API
 * - onEdit(task): called when Edit is clicked
 * - onDelete(taskId): called when Delete is clicked
 * - onStatusChange(taskId, newStatus): quick status toggle
 */
import { MdEdit, MdDelete, MdCalendarToday, MdCheckCircle, MdRadioButtonUnchecked } from 'react-icons/md'
import { PriorityBadge, StatusBadge } from '../common'
import { formatDate, isOverdue } from '../../utils/dateUtils'

export default function TaskCard({ task, onEdit, onDelete, onStatusChange }) {
  const overdue = isOverdue(task.dueDate) && task.status !== 'COMPLETED'

  // Quick toggle: Pending/In Progress → Completed, Completed → Pending
  const handleStatusToggle = () => {
    const newStatus = task.status === 'COMPLETED' ? 'PENDING' : 'COMPLETED'
    onStatusChange(task.id, newStatus)
  }

  return (
    <div className={`card hover:shadow-md transition-shadow duration-200 group
      ${task.status === 'COMPLETED' ? 'opacity-75' : ''}
    `}>
      <div className="flex items-start gap-3">
        {/* ====== COMPLETION CHECKBOX ====== */}
        <button
          onClick={handleStatusToggle}
          className="mt-0.5 flex-shrink-0 text-gray-400 hover:text-blue-600 transition-colors"
          title={task.status === 'COMPLETED' ? 'Mark incomplete' : 'Mark complete'}
        >
          {task.status === 'COMPLETED'
            ? <MdCheckCircle className="text-xl text-green-500" />
            : <MdRadioButtonUnchecked className="text-xl" />
          }
        </button>

        {/* ====== TASK CONTENT ====== */}
        <div className="flex-1 min-w-0">
          {/* Title */}
          <h3 className={`font-medium text-gray-900 truncate
            ${task.status === 'COMPLETED' ? 'line-through text-gray-400' : ''}
          `}>
            {task.title}
          </h3>

          {/* Description (truncated) */}
          {task.description && (
            <p className="text-sm text-gray-500 mt-1 line-clamp-2">
              {task.description}
            </p>
          )}

          {/* ====== BADGES ROW ====== */}
          <div className="flex flex-wrap items-center gap-2 mt-3">
            <StatusBadge status={task.status} />
            <PriorityBadge priority={task.priority} />

            {/* Due Date */}
            {task.dueDate && (
              <span className={`inline-flex items-center gap-1 text-xs
                ${overdue ? 'text-red-600 font-medium' : 'text-gray-500'}
              `}>
                <MdCalendarToday className="text-xs" />
                {overdue ? 'Overdue · ' : ''}{formatDate(task.dueDate)}
              </span>
            )}
          </div>
        </div>

        {/* ====== ACTION BUTTONS (visible on hover) ====== */}
        <div className="flex items-center gap-1 opacity-0 group-hover:opacity-100 transition-opacity flex-shrink-0">
          <button
            onClick={() => onEdit(task)}
            className="p-1.5 rounded-lg hover:bg-blue-50 text-gray-400 hover:text-blue-600 transition-colors"
            title="Edit task"
          >
            <MdEdit className="text-base" />
          </button>
          <button
            onClick={() => onDelete(task.id)}
            className="p-1.5 rounded-lg hover:bg-red-50 text-gray-400 hover:text-red-600 transition-colors"
            title="Delete task"
          >
            <MdDelete className="text-base" />
          </button>
        </div>
      </div>
    </div>
  )
}
