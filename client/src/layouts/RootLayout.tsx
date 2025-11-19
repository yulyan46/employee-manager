import { Outlet, Link } from 'react-router-dom';
import { useAuth } from '@/hooks/useAuth';
import { isManager } from '@/lib/utils';
import { Users, Calendar, MessageSquare, CheckSquare, LayoutDashboard, User, LogOut, Shield } from 'lucide-react';

export function RootLayout() {
  const { user, logout } = useAuth();

  const handleLogout = () => {
    logout();
  };

  const showApprovals = user && isManager(user.roles);
  const isAdmin = user && user.roles.includes('ROLE_ADMIN');

  return (
    <div className="flex h-screen bg-gray-100">
      <aside className="w-64 bg-white shadow-md">
        <div className="p-6">
          <h1 className="text-2xl font-bold text-blue-600">EMS</h1>
          <p className="text-sm text-gray-600 mt-1">{user?.fullName}</p>
        </div>
        <nav className="mt-6">
          <Link to="/" className="flex items-center px-6 py-3 text-gray-700 hover:bg-blue-50 hover:text-blue-600 transition-colors">
            <LayoutDashboard className="w-5 h-5 mr-3" />
            Dashboard
          </Link>
          <Link to="/employees" className="flex items-center px-6 py-3 text-gray-700 hover:bg-blue-50 hover:text-blue-600 transition-colors">
            <Users className="w-5 h-5 mr-3" />
            Employees
          </Link>
          <Link to="/profile" className="flex items-center px-6 py-3 text-gray-700 hover:bg-blue-50 hover:text-blue-600 transition-colors">
            <User className="w-5 h-5 mr-3" />
            My Profile
          </Link>
          <Link to="/feedback" className="flex items-center px-6 py-3 text-gray-700 hover:bg-blue-50 hover:text-blue-600 transition-colors">
            <MessageSquare className="w-5 h-5 mr-3" />
            Feedback
          </Link>
          <Link to="/absences" className="flex items-center px-6 py-3 text-gray-700 hover:bg-blue-50 hover:text-blue-600 transition-colors">
            <Calendar className="w-5 h-5 mr-3" />
            My Absences
          </Link>
          {showApprovals && (
            <Link to="/approvals" className="flex items-center px-6 py-3 text-gray-700 hover:bg-blue-50 hover:text-blue-600 transition-colors">
              <CheckSquare className="w-5 h-5 mr-3" />
              Approvals
            </Link>
          )}
          {isAdmin && (
            <Link to="/admin/roles" className="flex items-center px-6 py-3 text-gray-700 hover:bg-blue-50 hover:text-blue-600 transition-colors">
              <Shield className="w-5 h-5 mr-3" />
              User Roles
            </Link>
          )}
        </nav>
        <div className="absolute bottom-0 w-64 p-4 border-t border-gray-200">
          <button
            onClick={handleLogout}
            className="flex items-center w-full px-4 py-2 text-gray-700 hover:bg-red-50 hover:text-red-600 rounded-md transition-colors"
          >
            <LogOut className="w-5 h-5 mr-3" />
            Logout
          </button>
        </div>
      </aside>
      <main className="flex-1 overflow-y-auto">
        <div className="container mx-auto p-8">
          <Outlet />
        </div>
      </main>
    </div>
  );
}
