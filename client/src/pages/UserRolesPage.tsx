import { useState, useEffect } from 'react';
import { useEmployees } from '@/hooks/useEmployees';
import { useAssignRoles, useUserByUsername } from '@/hooks/useUsers';
import { Shield, UserCog, Search, Check } from 'lucide-react';
import { getInitials } from '@/lib/utils';
import type { EmployeeResponse } from '@/types/employee.types';
import type { RoleName } from '@/types/user.types';
import { AVAILABLE_ROLES } from '@/types/user.types';

export function UserRolesPage() {
  const [searchTerm, setSearchTerm] = useState('');
  const [selectedEmployee, setSelectedEmployee] = useState<EmployeeResponse | null>(null);
  const [selectedRoles, setSelectedRoles] = useState<Set<RoleName>>(new Set());

  const { data: employeesPage, isLoading } = useEmployees({ page: 0, size: 100 });
  const assignRolesMutation = useAssignRoles();
  
  // Fetch user details when an employee is selected
  const { data: userData, refetch: refetchUser } = useUserByUsername(selectedEmployee?.username);

  const employees = employeesPage?.content || [];
  const filteredEmployees = employees.filter((emp) =>
    `${emp.firstName} ${emp.lastName} ${emp.email} ${emp.username}`
      .toLowerCase()
      .includes(searchTerm.toLowerCase())
  );

  const handleSelectEmployee = (employee: EmployeeResponse) => {
    setSelectedEmployee(employee);
  };

  // Update selected roles when user data is loaded
  useEffect(() => {
    if (userData?.roles) {
      const currentRoles = new Set<RoleName>(userData.roles as RoleName[]);
      setSelectedRoles(currentRoles);
    }
  }, [userData]);

  const handleToggleRole = (role: RoleName) => {
    setSelectedRoles((prev) => {
      const newRoles = new Set(prev);
      if (newRoles.has(role)) {
        newRoles.delete(role);
      } else {
        newRoles.add(role);
      }
      return newRoles;
    });
  };

  const handleSaveRoles = async () => {
    if (!selectedEmployee || !userData?.id) {
      alert('Unable to save: User data not loaded');
      return;
    }

    const rolesToAssign = Array.from(selectedRoles);
    
    try {
      await assignRolesMutation.mutateAsync({
        userId: userData.id,
        roleNames: rolesToAssign,
      });

      // Refetch user data after successful save
      refetchUser();
      
      // Clear selection after successful save
      setSelectedEmployee(null);
      setSelectedRoles(new Set());
    } catch (error) {
      console.error('Failed to save roles:', error);
    }
  };

  const handleCancel = () => {
    setSelectedEmployee(null);
    setSelectedRoles(new Set());
  };

  const getRoleColor = (role: string) => {
    switch (role) {
      case 'ROLE_ADMIN':
        return 'bg-red-100 text-red-800 border-red-200';
      case 'ROLE_MANAGER':
        return 'bg-purple-100 text-purple-800 border-purple-200';
      case 'ROLE_EMPLOYEE':
        return 'bg-blue-100 text-blue-800 border-blue-200';
      case 'ROLE_COWORKER':
        return 'bg-green-100 text-green-800 border-green-200';
      default:
        return 'bg-gray-100 text-gray-800 border-gray-200';
    }
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold text-gray-900 flex items-center gap-2">
            <Shield className="w-8 h-8 text-blue-600" />
            User Role Management
          </h1>
          <p className="text-gray-600 mt-2">Assign and manage user roles and permissions</p>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* User List */}
        <div className="bg-white rounded-lg shadow">
          <div className="p-6 border-b border-gray-200">
            <h2 className="text-lg font-semibold text-gray-900 flex items-center gap-2">
              <UserCog className="w-5 h-5" />
              Select User
            </h2>
            
            {/* Search Bar */}
            <div className="mt-4 relative">
              <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 h-5 w-5 text-gray-400" />
              <input
                type="text"
                placeholder="Search users..."
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
                className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent"
              />
            </div>
          </div>

          <div className="divide-y divide-gray-200 max-h-[600px] overflow-y-auto">
            {isLoading ? (
              <div className="p-8 text-center text-gray-600">Loading users...</div>
            ) : filteredEmployees.length === 0 ? (
              <div className="p-8 text-center text-gray-600">No users found</div>
            ) : (
              filteredEmployees.map((employee) => (
                <button
                  key={employee.id}
                  onClick={() => handleSelectEmployee(employee)}
                  className={`w-full p-4 text-left hover:bg-gray-50 transition-colors ${
                    selectedEmployee?.id === employee.id ? 'bg-blue-50' : ''
                  }`}
                >
                  <div className="flex items-start gap-3">
                    <div className="bg-blue-600 text-white rounded-full w-10 h-10 flex items-center justify-center flex-shrink-0">
                      <span className="text-sm font-semibold">
                        {getInitials(employee.firstName, employee.lastName)}
                      </span>
                    </div>
                    
                    <div className="flex-1 min-w-0">
                      <h3 className="font-semibold text-gray-900 truncate">
                        {employee.firstName} {employee.lastName}
                      </h3>
                      <p className="text-sm text-gray-600 truncate">{employee.email}</p>
                      <p className="text-xs text-gray-500 truncate">@{employee.username}</p>
                    </div>
                  </div>
                </button>
              ))
            )}
          </div>
        </div>

        {/* Role Assignment Panel */}
        <div className="bg-white rounded-lg shadow">
          <div className="p-6 border-b border-gray-200">
            <h2 className="text-lg font-semibold text-gray-900">Manage Roles</h2>
          </div>

          {selectedEmployee ? (
            <div className="p-6">
              {/* Selected User Info */}
              <div className="bg-gray-50 rounded-lg p-4 mb-6">
                <div className="flex items-start gap-3">
                  <div className="bg-blue-600 text-white rounded-full w-12 h-12 flex items-center justify-center flex-shrink-0">
                    <span className="font-semibold">
                      {getInitials(selectedEmployee.firstName, selectedEmployee.lastName)}
                    </span>
                  </div>
                  <div>
                    <h3 className="font-semibold text-gray-900">
                      {selectedEmployee.firstName} {selectedEmployee.lastName}
                    </h3>
                    <p className="text-sm text-gray-600">{selectedEmployee.email}</p>
                    <p className="text-xs text-gray-500">@{selectedEmployee.username}</p>
                  </div>
                </div>
              </div>

              {/* Loading state while fetching user data */}
              {!userData ? (
                <div className="p-12 text-center text-gray-500">
                  <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto mb-4"></div>
                  <p>Loading user roles...</p>
                </div>
              ) : (
                <>
                  {/* Role Selection */}
                  <div className="space-y-3">
                    <h3 className="font-medium text-gray-900 mb-4">Assign Roles</h3>
                {AVAILABLE_ROLES.map((role) => {
                  const isSelected = selectedRoles.has(role.value);
                  return (
                    <button
                      key={role.value}
                      onClick={() => handleToggleRole(role.value)}
                      className={`w-full p-4 border-2 rounded-lg text-left transition-all ${
                        isSelected
                          ? 'border-blue-500 bg-blue-50'
                          : 'border-gray-200 hover:border-gray-300'
                      }`}
                    >
                      <div className="flex items-start justify-between">
                        <div className="flex-1">
                          <div className="flex items-center gap-2">
                            <h4 className="font-semibold text-gray-900">{role.label}</h4>
                            <span
                              className={`inline-flex items-center px-2 py-0.5 rounded text-xs font-medium border ${getRoleColor(
                                role.value
                              )}`}
                            >
                              {role.value}
                            </span>
                          </div>
                          <p className="text-sm text-gray-600 mt-1">{role.description}</p>
                        </div>
                        <div
                          className={`w-6 h-6 rounded border-2 flex items-center justify-center flex-shrink-0 ml-2 ${
                            isSelected
                              ? 'bg-blue-600 border-blue-600'
                              : 'border-gray-300'
                          }`}
                        >
                          {isSelected && <Check className="w-4 h-4 text-white" />}
                        </div>
                      </div>
                    </button>
                  );
                })}
              </div>

              {/* Action Buttons */}
              <div className="flex gap-3 mt-6 pt-6 border-t border-gray-200">
                <button
                  onClick={handleSaveRoles}
                  disabled={assignRolesMutation.isPending || selectedRoles.size === 0}
                  className="flex-1 bg-blue-600 text-white px-4 py-2 rounded-md hover:bg-blue-700 disabled:bg-gray-300 disabled:cursor-not-allowed transition-colors font-medium"
                >
                  {assignRolesMutation.isPending ? 'Saving...' : 'Save Roles'}
                </button>
                <button
                  onClick={handleCancel}
                  disabled={assignRolesMutation.isPending}
                  className="px-4 py-2 border border-gray-300 text-gray-700 rounded-md hover:bg-gray-50 transition-colors font-medium"
                >
                  Cancel
                </button>
              </div>

              {selectedRoles.size === 0 && (
                <p className="text-sm text-amber-600 mt-4 flex items-center gap-2">
                  <span className="text-lg">⚠️</span>
                  At least one role must be assigned to each user
                </p>
              )}
                </>
              )}
            </div>
          ) : (
            <div className="p-12 text-center text-gray-500">
              <UserCog className="w-16 h-16 mx-auto mb-4 text-gray-300" />
              <p className="text-lg font-medium">No user selected</p>
              <p className="text-sm mt-2">Select a user from the list to manage their roles</p>
            </div>
          )}
        </div>
      </div>

      {/* Role Legend */}
      <div className="bg-white rounded-lg shadow p-6">
        <h3 className="font-semibold text-gray-900 mb-4">Role Descriptions</h3>
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
          {AVAILABLE_ROLES.map((role) => (
            <div key={role.value} className="border border-gray-200 rounded-lg p-4">
              <div className="flex items-center gap-2 mb-2">
                <Shield className="w-4 h-4 text-gray-500" />
                <span className="font-semibold text-gray-900">{role.label}</span>
              </div>
              <p className="text-sm text-gray-600">{role.description}</p>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
