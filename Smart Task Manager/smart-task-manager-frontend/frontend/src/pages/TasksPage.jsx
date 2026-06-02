/**
 * ====================================================
 * TasksPage.jsx
 * ====================================================
 * Full task management: create, edit, delete, filter, search, paginate.
 * Uses the useTasks custom hook for all data logic.
 */
import { useState } from 'react'
import { useTasks } from '../hooks/useTasks'
import TaskCard from '../components/task/TaskCard'
import TaskForm from '../components/task/TaskForm'
import { Modal, Loader, EmptyState, Pagination } from '../components/common'
import { MdAdd, MdSearch, MdTask, MdFilterList } from 'react-icons/md'

// Status filter options
const STATUS_FILTERS = [
  { label: 'All',         value: '' },
  { label: 'Pending',     value: 'PENDING' },
  { label: 'In Progress', value: 'IN_PROGRESS' },
  { label: 'Completed',   value: 'COMPLETED' },
]

export default function TasksPage() {
  // All task data + actions from custom hook
  const {
    tasks, loading, actionLoading,
    currentPage, totalPages, totalElements,
    statusFilter, searchQuery,
    createTask, updateTask, deleteTask, changeStatus,
    handleFilterChange, handleSearch, setCurrentPage,
  } = useTasks()

  // Modal state
  const [showModal, setShowModal]     = useState(false)
  const [editingTask, setEditingTask] = useState(null) // null = create mode

  // Open create modal
  const handleCreate = () => {
    setEditingTask(null)
    setShowModal(true)
  }

  // Open edit modal with existing task data
  const handleEdit = (task) => {
    setEditingTask(task)
    setShowModal(true)
  }

  // Form submit handler
  const handleSubmit = async (data) => {
    let success
    if (editingTask) {
      success = await updateTask(editingTask.id, data)
    } else {
      success = await createTask(data)
    }
    if (success) setShowModal(false)
  }

  return (
    <div className="space-y-5 fade-in">

      {/* ====== PAGE HEADER ====== */}
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">My Tasks</h2>
          <p className="text-sm text-gray-500 mt-0.5">{totalElements} total tasks</p>
        </div>
        <button onClick={handleCreate} className="btn-primary flex items-center gap-2">
          <MdAdd className="text-lg" />
          Add Task
        </button>
      </div>

      {/* ====== SEARCH + FILTER BAR ====== */}
      <div className="flex flex-col sm:flex-row gap-3">

        {/* Search Input */}
        <div className="relative flex-1">
          <MdSearch className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400 text-lg" />
          <input
            type="text"
            placeholder="Search tasks by title or description..."
            value={searchQuery}
            onChange={(e) => handleSearch(e.target.value)}
            className="input-field pl-9"
          />
        </div>

        {/* Status Filter Pills */}
        <div className="flex items-center gap-2 bg-white border border-gray-200 rounded-lg p-1">
          <MdFilterList className="text-gray-400 ml-2" />
          {STATUS_FILTERS.map(({ label, value }) => (
            <button
              key={value}
              onClick={() => handleFilterChange(value)}
              className={`px-3 py-1.5 rounded-md text-sm font-medium transition-colors ${
                statusFilter === value
                  ? 'bg-blue-600 text-white shadow-sm'
                  : 'text-gray-600 hover:text-gray-900 hover:bg-gray-50'
              }`}
            >
              {label}
            </button>
          ))}
        </div>
      </div>

      {/* ====== TASK LIST ====== */}
      {loading ? (
        <Loader />
      ) : tasks.length === 0 ? (
        <div className="card">
          <EmptyState
            icon={MdTask}
            title={searchQuery ? 'No tasks found' : 'No tasks yet'}
            description={
              searchQuery
                ? `No tasks match "${searchQuery}". Try a different keyword.`
                : 'Create your first task to start managing your work.'
            }
            action={
              !searchQuery && (
                <button onClick={handleCreate} className="btn-primary flex items-center gap-2">
                  <MdAdd /> Create First Task
                </button>
              )
            }
          />
        </div>
      ) : (
        <>
          {/* Task Cards Grid */}
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-3">
            {tasks.map(task => (
              <TaskCard
                key={task.id}
                task={task}
                onEdit={handleEdit}
                onDelete={deleteTask}
                onStatusChange={changeStatus}
              />
            ))}
          </div>

          {/* Pagination */}
          <Pagination
            currentPage={currentPage}
            totalPages={totalPages}
            onPageChange={setCurrentPage}
          />
        </>
      )}

      {/* ====== CREATE / EDIT MODAL ====== */}
      <Modal
        isOpen={showModal}
        onClose={() => setShowModal(false)}
        title={editingTask ? 'Edit Task' : 'Create New Task'}
      >
        <TaskForm
          task={editingTask}
          onSubmit={handleSubmit}
          onCancel={() => setShowModal(false)}
          isLoading={actionLoading}
        />
      </Modal>

    </div>
  )
}
