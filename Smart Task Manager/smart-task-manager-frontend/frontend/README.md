# Smart Task Manager — Frontend

React + Vite + Tailwind CSS frontend for the Smart Task Manager application.

## Quick Start

```bash
# 1. Install dependencies
npm install

# 2. Start development server
npm run dev
```

App runs at: **http://localhost:5173**

> Make sure the Spring Boot backend is running on port 8080 first.

## Folder Structure

```
src/
├── components/
│   ├── common/       # Reusable UI (Modal, StatCard, Badges, Pagination)
│   ├── layout/       # Navbar, Sidebar
│   └── task/         # TaskCard, TaskForm
├── context/          # AuthContext (global auth state)
├── hooks/            # useTasks, useProfile
├── layouts/          # DashboardLayout (sidebar + navbar shell)
├── pages/            # LoginPage, RegisterPage, DashboardPage, TasksPage, ProfilePage
├── routes/           # ProtectedRoute
├── services/         # api.js (all Axios API calls)
└── utils/            # dateUtils.js
```

## Build for Production

```bash
npm run build
# Output goes to dist/ folder
```
