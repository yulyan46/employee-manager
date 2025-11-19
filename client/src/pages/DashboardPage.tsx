import { useCurrentEmployee } from '@/hooks/useEmployees';
import { useAbsences } from '@/hooks/useAbsences';
import { useFeedback } from '@/hooks/useFeedback';
import { useAuth } from '@/hooks/useAuth';
import { Users, Calendar, MessageSquare, TrendingUp } from 'lucide-react';
import { Link } from 'react-router-dom';
import { isManager } from '@/lib/utils';
import { AbsenceStatus } from '@/types/common.types';

export function DashboardPage() {
  const { user } = useAuth();
  const { data: currentEmployee, isLoading: employeeLoading } = useCurrentEmployee();
  const employeeId = user?.employeeId ?? 0;
  const { data: absencesPage } = useAbsences(employeeId, { page: 0, size: 5 });
  const { data: feedbackPage } = useFeedback(employeeId, { page: 0, size: 5 });

  if (employeeLoading) {
    return (
      <div className="flex items-center justify-center min-h-screen">
        <div className="text-lg text-gray-600">Loading dashboard...</div>
      </div>
    );
  }

  const pendingAbsences = absencesPage?.content.filter(
    (a) => a.status === AbsenceStatus.PENDING
  ).length || 0;

  const recentFeedback = feedbackPage?.content.length || 0;

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-3xl font-bold text-gray-900">Dashboard</h1>
        <p className="text-gray-600 mt-2">
          Welcome back, {currentEmployee?.firstName} {currentEmployee?.lastName}
        </p>
      </div>

      {/* Stats Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        <StatCard
          icon={<Users className="h-6 w-6" />}
          title="My Profile"
          value={currentEmployee?.jobTitle || 'N/A'}
          subtitle={currentEmployee?.department || 'N/A'}
          link="/profile"
          color="blue"
        />

        <StatCard
          icon={<Calendar className="h-6 w-6" />}
          title="Absences"
          value={pendingAbsences.toString()}
          subtitle="Pending requests"
          link="/absences"
          color="green"
        />

        <StatCard
          icon={<MessageSquare className="h-6 w-6" />}
          title="Feedback"
          value={recentFeedback.toString()}
          subtitle="Recent feedback"
          link="/feedback"
          color="purple"
        />

        {user && isManager(user.roles) && (
          <StatCard
            icon={<TrendingUp className="h-6 w-6" />}
            title="Approvals"
            value="View"
            subtitle="Pending approvals"
            link="/approvals"
            color="orange"
          />
        )}
      </div>

      {/* Recent Activity */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Recent Absences */}
        <div className="bg-white rounded-lg shadow p-6">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-xl font-semibold text-gray-900">Recent Absences</h2>
            <Link to="/absences" className="text-blue-600 hover:text-blue-700 text-sm font-medium">
              View all
            </Link>
          </div>
          
          {absencesPage && absencesPage.content.length > 0 ? (
            <div className="space-y-3">
              {absencesPage.content.slice(0, 3).map((absence) => (
                <div key={absence.id} className="border-l-4 border-blue-500 pl-4 py-2">
                  <div className="flex items-center justify-between">
                    <p className="font-medium text-gray-900">{absence.absenceType}</p>
                    <span className={`px-2 py-1 text-xs rounded-full ${getStatusColor(absence.status)}`}>
                      {absence.status}
                    </span>
                  </div>
                  <p className="text-sm text-gray-600 mt-1">
                    {new Date(absence.startDate).toLocaleDateString()} - {new Date(absence.endDate).toLocaleDateString()}
                  </p>
                </div>
              ))}
            </div>
          ) : (
            <p className="text-gray-500 text-center py-8">No recent absences</p>
          )}
        </div>

        {/* Recent Feedback */}
        <div className="bg-white rounded-lg shadow p-6">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-xl font-semibold text-gray-900">Recent Feedback</h2>
            <Link to="/feedback" className="text-blue-600 hover:text-blue-700 text-sm font-medium">
              View all
            </Link>
          </div>
          
          {feedbackPage && feedbackPage.content.length > 0 ? (
            <div className="space-y-3">
              {feedbackPage.content.slice(0, 3).map((feedback) => (
                <div key={feedback.id} className="border-l-4 border-purple-500 pl-4 py-2">
                  <div className="flex items-center justify-between">
                    <p className="font-medium text-gray-900">
                      From: {feedback.fromEmployeeName}
                    </p>
                    <span className="text-xs text-gray-500">
                      {new Date(feedback.createdAt).toLocaleDateString()}
                    </span>
                  </div>
                  <p className="text-sm text-gray-600 mt-1 line-clamp-2">
                    {feedback.message}
                  </p>
                </div>
              ))}
            </div>
          ) : (
            <p className="text-gray-500 text-center py-8">No recent feedback</p>
          )}
        </div>
      </div>

      {/* Quick Actions */}
      <div className="bg-white rounded-lg shadow p-6">
        <h2 className="text-xl font-semibold text-gray-900 mb-4">Quick Actions</h2>
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <Link
            to="/absences"
            className="flex items-center gap-3 p-4 border border-gray-200 rounded-lg hover:border-blue-500 hover:bg-blue-50 transition-colors"
          >
            <Calendar className="h-5 w-5 text-blue-600" />
            <span className="font-medium text-gray-900">Request Absence</span>
          </Link>
          
          <Link
            to="/feedback"
            className="flex items-center gap-3 p-4 border border-gray-200 rounded-lg hover:border-purple-500 hover:bg-purple-50 transition-colors"
          >
            <MessageSquare className="h-5 w-5 text-purple-600" />
            <span className="font-medium text-gray-900">Give Feedback</span>
          </Link>
          
          <Link
            to="/employees"
            className="flex items-center gap-3 p-4 border border-gray-200 rounded-lg hover:border-green-500 hover:bg-green-50 transition-colors"
          >
            <Users className="h-5 w-5 text-green-600" />
            <span className="font-medium text-gray-900">View Employees</span>
          </Link>
        </div>
      </div>
    </div>
  );
}

interface StatCardProps {
  icon: React.ReactNode;
  title: string;
  value: string;
  subtitle: string;
  link: string;
  color: 'blue' | 'green' | 'purple' | 'orange';
}

function StatCard({ icon, title, value, subtitle, link, color }: StatCardProps) {
  const colorClasses = {
    blue: 'bg-blue-500',
    green: 'bg-green-500',
    purple: 'bg-purple-500',
    orange: 'bg-orange-500',
  };

  return (
    <Link to={link} className="bg-white rounded-lg shadow p-6 hover:shadow-lg transition-shadow">
      <div className="flex items-center gap-4">
        <div className={`${colorClasses[color]} p-3 rounded-lg text-white`}>
          {icon}
        </div>
        <div className="flex-1">
          <p className="text-sm font-medium text-gray-600">{title}</p>
          <p className="text-2xl font-bold text-gray-900 mt-1">{value}</p>
          <p className="text-xs text-gray-500 mt-1">{subtitle}</p>
        </div>
      </div>
    </Link>
  );
}

function getStatusColor(status: AbsenceStatus): string {
  switch (status) {
    case AbsenceStatus.APPROVED:
      return 'bg-green-100 text-green-800';
    case AbsenceStatus.REJECTED:
      return 'bg-red-100 text-red-800';
    case AbsenceStatus.PENDING:
      return 'bg-yellow-100 text-yellow-800';
    case AbsenceStatus.CANCELLED:
      return 'bg-gray-100 text-gray-800';
    default:
      return 'bg-gray-100 text-gray-800';
  }
}
