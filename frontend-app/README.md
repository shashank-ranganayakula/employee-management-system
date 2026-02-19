# Employee Management System - Frontend

Modern React + TypeScript frontend application for the Employee Management System.

## Features

- 🔐 JWT Authentication
- 👥 Employee Management (CRUD)
- 🏢 Department Management (CRUD)
- 📋 Audit Logs Viewer
- 📊 Dashboard with Statistics
- 🎨 Modern, Responsive UI
- ⚡ Fast Development with Vite

## Tech Stack

- React 18
- TypeScript
- React Router v6
- Axios
- Vite
- CSS3

## Prerequisites

- Node.js (v18 or higher)
- npm or yarn
- Backend API running on http://localhost:8080

## Installation

1. Install dependencies:
```bash
npm install
```

2. Start the development server:
```bash
npm run dev
```

The application will be available at http://localhost:3000

## Build for Production

```bash
npm run build
```

The built files will be in the `dist` folder.

## Project Structure

```
frontend-app/
├── src/
│   ├── components/       # Reusable components
│   │   ├── Layout.tsx
│   │   ├── EmployeeForm.tsx
│   │   └── DepartmentForm.tsx
│   ├── pages/           # Page components
│   │   ├── Login.tsx
│   │   ├── Dashboard.tsx
│   │   ├── Employees.tsx
│   │   ├── Departments.tsx
│   │   └── AuditLogs.tsx
│   ├── services/        # API services
│   │   └── api.ts
│   ├── styles/          # CSS files
│   │   ├── App.css
│   │   ├── Login.css
│   │   ├── Dashboard.css
│   │   ├── Layout.css
│   │   ├── Form.css
│   │   ├── Employees.css
│   │   ├── Departments.css
│   │   └── AuditLogs.css
│   ├── types/           # TypeScript types
│   │   └── index.ts
│   ├── App.tsx          # Main app component
│   └── main.tsx         # Entry point
├── index.html
├── package.json
├── tsconfig.json
└── vite.config.ts
```

## Default Credentials

- Username: `admin`
- Password: `admin`

## API Endpoints

The frontend connects to the following backend endpoints:

- `POST /auth/login` - Authentication
- `GET /api/employees` - Get all employees
- `POST /api/employees` - Create employee
- `PUT /api/employees/:id` - Update employee
- `DELETE /api/employees/:id` - Delete employee
- `GET /api/departments` - Get all departments
- `POST /api/departments` - Create department
- `PUT /api/departments/:id` - Update department
- `DELETE /api/departments/:id` - Delete department
- `GET /api/audit-logs/:entityName` - Get audit logs

## Features Overview

### Dashboard
- View total employees and departments
- Quick statistics overview

### Employees
- View all employees in a table
- Add new employees
- Edit existing employees
- Delete employees
- Assign employees to departments

### Departments
- View all departments
- Add new departments
- Edit existing departments
- Delete departments

### Audit Logs
- View all CRUD operations
- Filter by entity type (Employee/Department)
- See old and new values
- Track who performed each operation
- Timestamp for each operation

## Development

The application uses Vite's proxy feature to forward API requests to the backend:

```typescript
proxy: {
  '/api': 'http://localhost:8080',
  '/auth': 'http://localhost:8080'
}
```

## Architecture

### Modern React Patterns
- Functional components with hooks
- TypeScript for type safety
- Axios interceptors for authentication
- React Router for navigation
- Modular component structure

### State Management
- Local component state with useState
- Side effects with useEffect
- No external state management library needed

### API Layer
- Centralized API service
- Automatic token injection
- Error handling with interceptors
- Type-safe API calls

## Styling

- Pure CSS (no frameworks)
- Modern, clean design
- Responsive layout
- Smooth transitions and animations
- Consistent color scheme

## Browser Support

- Chrome (latest)
- Firefox (latest)
- Safari (latest)
- Edge (latest)

## Troubleshooting

### Backend Connection Issues
- Ensure backend is running on http://localhost:8080
- Check CORS configuration in backend
- Verify JWT token is being sent in requests

### Build Issues
- Clear node_modules and reinstall: `rm -rf node_modules && npm install`
- Clear Vite cache: `rm -rf node_modules/.vite`

## License

This project is part of the Employee Management System.
