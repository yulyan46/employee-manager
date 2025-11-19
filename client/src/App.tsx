import { Routes, Route, Navigate } from "react-router-dom";
import { useAuth } from "@/hooks/useAuth";
import { RootLayout } from "@/layouts/RootLayout";
import {
  LoginPage,
  RegisterPage,
  DashboardPage,
  EmployeesPage,
  EmployeeDetailPage,
  ProfilePage,
  FeedbackPage,
  AbsencesPage,
  ApprovalsPage,
  UserRolesPage,
} from "@/pages";

function ProtectedRoute({ children }: { children: React.ReactNode }) {
  const { isAuthenticated } = useAuth();
  return isAuthenticated ? <>{children}</> : <Navigate to="/login" replace />;
}

function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route
        path="/"
        element={
          <ProtectedRoute>
            <RootLayout />
          </ProtectedRoute>
        }
      >
        <Route index element={<DashboardPage />} />
        <Route path="employees" element={<EmployeesPage />} />
        <Route path="employees/:id" element={<EmployeeDetailPage />} />
        <Route path="profile" element={<ProfilePage />} />
        <Route path="feedback" element={<FeedbackPage />} />
        <Route path="absences" element={<AbsencesPage />} />
        <Route path="approvals" element={<ApprovalsPage />} />
        <Route path="admin/roles" element={<UserRolesPage />} />
      </Route>
    </Routes>
  );
}

export default App;
