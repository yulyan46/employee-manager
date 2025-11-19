# Employee Profile Management System - Client

A modern React application for managing employee profiles, absences, and feedback.

## Tech Stack

React 18 • TypeScript • Vite • React Router • Tailwind CSS

## Quick Start

### Prerequisites
- Node.js 18+
- Backend API running on `http://localhost:8080`

### Installation

```bash
# Install dependencies
npm install

# Start development server
npm run dev
```

Open `http://localhost:5173` and login with **admin** / **Admin@123**

### Available Scripts

- `npm run dev` - Start development server
- `npm run build` - Build for production
- `npm run preview` - Preview production build

## Features

- 🔐 Authentication with JWT
- 👥 Employee management and profiles
- 📝 Feedback system
- 📅 Absence requests and tracking
- ✅ Approval workflow for managers
- 🛡️ Role-based access control

## Configuration

Backend URL is configured in `vite.config.ts`:

```typescript
proxy: {
  '/api': {
    target: 'http://localhost:8080',
    changeOrigin: true,
  },
}
```

## Troubleshooting

**Backend connection issues**: Ensure backend is running on `http://localhost:8080`

**Authentication issues**: Clear localStorage and verify backend is accessible

**Build errors**: Run `npm install` to ensure all dependencies are installed
