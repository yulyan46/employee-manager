import { useParams, useNavigate } from 'react-router-dom';
import { useEmployee, useUpdateEmployee } from '@/hooks/useEmployees';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useState } from 'react';
import { ArrowLeft, Edit2, Save, X, Mail, Briefcase, Building2, User } from 'lucide-react';
import { getInitials, isAdmin } from '@/lib/utils';
import { useAuth } from '@/hooks/useAuth';
import type { EmployeeUpdateRequest } from '@/types/employee.types';

const employeeSchema = z.object({
  firstName: z.string().min(1, 'First name is required'),
  lastName: z.string().min(1, 'Last name is required'),
  email: z.string().email('Invalid email address'),
  jobTitle: z.string().min(1, 'Job title is required'),
  department: z.string().min(1, 'Department is required'),
});

type EmployeeFormData = z.infer<typeof employeeSchema>;

export function EmployeeDetailPage() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { user } = useAuth();
  const [isEditing, setIsEditing] = useState(false);

  const { data: employee, isLoading, refetch } = useEmployee(Number(id));
  const updateEmployee = useUpdateEmployee();

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
    reset,
  } = useForm<EmployeeFormData>({
    resolver: zodResolver(employeeSchema),
    values: employee ? {
      firstName: employee.firstName,
      lastName: employee.lastName,
      email: employee.email,
      jobTitle: employee.jobTitle || '',
      department: employee.department || '',
    } : undefined,
  });

  const onSubmit = async (data: EmployeeFormData) => {
    if (!employee) return;
    
    try {
      const updateData: EmployeeUpdateRequest = {
        ...data,
        managerId: employee.managerId,
      };
      await updateEmployee.mutateAsync({ id: employee.id, data: updateData });
      setIsEditing(false);
      refetch();
    } catch (error) {
      console.error('Failed to update employee:', error);
    }
  };

  const handleCancel = () => {
    reset();
    setIsEditing(false);
  };

  if (isLoading) {
    return (
      <div className="flex items-center justify-center min-h-screen">
        <div className="text-lg text-gray-600">Loading employee details...</div>
      </div>
    );
  }

  if (!employee) {
    return (
      <div className="flex items-center justify-center min-h-screen">
        <div className="text-center">
          <p className="text-lg text-gray-600">Employee not found</p>
          <button
            onClick={() => navigate('/employees')}
            className="mt-4 text-blue-600 hover:text-blue-700"
          >
            Back to Employees
          </button>
        </div>
      </div>
    );
  }

  const canEdit = (user && isAdmin(user.roles)) || user?.employeeId === employee.id;

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <button
          onClick={() => navigate('/employees')}
          className="flex items-center gap-2 text-gray-600 hover:text-gray-900"
        >
          <ArrowLeft className="h-5 w-5" />
          <span>Back to Employees</span>
        </button>

        {canEdit && !isEditing && (
          <button
            onClick={() => setIsEditing(true)}
            className="flex items-center gap-2 px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700"
          >
            <Edit2 className="h-4 w-4" />
            Edit Profile
          </button>
        )}

        {isEditing && (
          <div className="flex items-center gap-2">
            <button
              onClick={handleCancel}
              className="flex items-center gap-2 px-4 py-2 border border-gray-300 text-gray-700 rounded-md hover:bg-gray-50"
            >
              <X className="h-4 w-4" />
              Cancel
            </button>
            <button
              type="button"
              onClick={handleSubmit(onSubmit)}
              disabled={isSubmitting}
              className="flex items-center gap-2 px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 disabled:opacity-50"
            >
              <Save className="h-4 w-4" />
              {isSubmitting ? 'Saving...' : 'Save Changes'}
            </button>
          </div>
        )}
      </div>

      {/* Profile Card */}
      <div className="bg-white rounded-lg shadow">
        <div className="bg-gradient-to-r from-blue-600 to-indigo-600 h-32 rounded-t-lg"></div>
        
        <div className="px-8 pb-8">
          <div className="flex items-start gap-6 -mt-16">
            <div className="bg-white p-1 rounded-full">
              <div className="bg-blue-600 text-white rounded-full w-32 h-32 flex items-center justify-center">
                <span className="text-4xl font-bold">
                  {getInitials(employee.firstName, employee.lastName)}
                </span>
              </div>
            </div>

            <div className="flex-1 mt-20">
              {!isEditing ? (
                <>
                  <h1 className="text-3xl font-bold text-gray-900">
                    {employee.firstName} {employee.lastName}
                  </h1>
                  <p className="text-lg text-gray-600 mt-1">{employee.jobTitle}</p>
                </>
              ) : (
                <form className="space-y-4">
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <label className="block text-sm font-medium text-gray-700 mb-1">
                        First Name
                      </label>
                      <input
                        {...register('firstName')}
                        className="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                      />
                      {errors.firstName && (
                        <p className="mt-1 text-sm text-red-600">{errors.firstName.message}</p>
                      )}
                    </div>
                    
                    <div>
                      <label className="block text-sm font-medium text-gray-700 mb-1">
                        Last Name
                      </label>
                      <input
                        {...register('lastName')}
                        className="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                      />
                      {errors.lastName && (
                        <p className="mt-1 text-sm text-red-600">{errors.lastName.message}</p>
                      )}
                    </div>
                  </div>
                </form>
              )}
            </div>
          </div>

          {/* Details Grid */}
          <div className="mt-8 grid grid-cols-1 md:grid-cols-2 gap-6">
            {!isEditing ? (
              <>
                <InfoItem icon={<Mail />} label="Email" value={employee.email} />
                <InfoItem icon={<Briefcase />} label="Job title" value={employee.jobTitle || 'N/A'} />
                <InfoItem icon={<Building2 />} label="Department" value={employee.department || 'N/A'} />
                {employee.managerName && (
                  <InfoItem
                    icon={<User />}
                    label="Reports To"
                    value={employee.managerName}
                  />
                )}
              </>
            ) : (
              <>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">
                    Email
                  </label>
                  <input
                    {...register('email')}
                    type="email"
                    className="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  />
                  {errors.email && (
                    <p className="mt-1 text-sm text-red-600">{errors.email.message}</p>
                  )}
                </div>

                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">
                    Job title
                  </label>
                  <input
                    {...register('jobTitle')}
                    className="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  />
                  {errors.jobTitle && (
                    <p className="mt-1 text-sm text-red-600">{errors.jobTitle.message}</p>
                  )}
                </div>

                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">
                    Department
                  </label>
                  <input
                    {...register('department')}
                    className="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  />
                  {errors.department && (
                    <p className="mt-1 text-sm text-red-600">{errors.department.message}</p>
                  )}
                </div>
              </>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}

interface InfoItemProps {
  icon: React.ReactNode;
  label: string;
  value: string;
}

function InfoItem({ icon, label, value }: InfoItemProps) {
  return (
    <div className="flex items-start gap-3 p-4 bg-gray-50 rounded-lg">
      <div className="text-gray-600 mt-1">{icon}</div>
      <div>
        <p className="text-sm text-gray-600">{label}</p>
        <p className="text-base font-medium text-gray-900 mt-1">{value}</p>
      </div>
    </div>
  );
}
