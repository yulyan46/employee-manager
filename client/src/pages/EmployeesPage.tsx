import { useState } from 'react';
import { useEmployees, useSearchEmployees } from '@/hooks/useEmployees';
import { Link } from 'react-router-dom';
import { Search, ChevronLeft, ChevronRight, User } from 'lucide-react';
import { getInitials } from '@/lib/utils';

export function EmployeesPage() {
  const [page, setPage] = useState(0);
  const [searchTerm, setSearchTerm] = useState('');
  const [isSearching, setIsSearching] = useState(false);
  const pageSize = 10;

  const { data: employeesPage, isLoading } = useEmployees({ page, size: pageSize });
  const { data: searchResults, isLoading: searchLoading } = useSearchEmployees(searchTerm);

  const handleSearch = (value: string) => {
    setSearchTerm(value);
    setIsSearching(value.length > 0);
    if (value.length === 0) {
      setPage(0);
    }
  };

  const currentData = isSearching && searchTerm.length > 0 ? searchResults?.content : employeesPage?.content;
  const showPagination = !isSearching;

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold text-gray-900">Employees</h1>
          <p className="text-gray-600 mt-2">Browse and search all employees</p>
        </div>
      </div>

      {/* Search Bar */}
      <div className="bg-white rounded-lg shadow p-4">
        <div className="relative">
          <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 h-5 w-5 text-gray-400" />
          <input
            type="text"
            placeholder="Search by name, email, department, or job title..."
            value={searchTerm}
            onChange={(e) => handleSearch(e.target.value)}
            className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent"
          />
        </div>
      </div>

      {/* Employee Grid */}
      {(isLoading || searchLoading) ? (
        <div className="flex items-center justify-center py-12">
          <div className="text-lg text-gray-600">Loading employees...</div>
        </div>
      ) : currentData && currentData.length > 0 ? (
        <>
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {currentData.map((employee) => (
              <Link
                key={employee.id}
                to={`/employees/${employee.id}`}
                className="bg-white rounded-lg shadow p-6 hover:shadow-lg transition-shadow"
              >
                <div className="flex items-start gap-4">
                  <div className="bg-blue-600 text-white rounded-full w-12 h-12 flex items-center justify-center flex-shrink-0">
                    <span className="text-lg font-semibold">
                      {getInitials(employee.firstName, employee.lastName)}
                    </span>
                  </div>
                  
                  <div className="flex-1 min-w-0">
                    <h3 className="text-lg font-semibold text-gray-900 truncate">
                      {employee.firstName} {employee.lastName}
                    </h3>
                    <p className="text-sm text-gray-600 truncate">{employee.jobTitle}</p>
                    <p className="text-sm text-gray-500 truncate">{employee.department}</p>
                    <p className="text-sm text-gray-500 truncate mt-2">{employee.email}</p>
                    
                    {employee.managerName && (
                      <div className="flex items-center gap-1 mt-3 text-xs text-gray-500">
                        <User className="h-3 w-3" />
                        <span>
                          Reports to: {employee.managerName}
                        </span>
                      </div>
                    )}
                  </div>
                </div>
              </Link>
            ))}
          </div>

          {/* Pagination */}
          {showPagination && employeesPage && (
            <div className="bg-white rounded-lg shadow p-4">
              <div className="flex items-center justify-between">
                <div className="text-sm text-gray-600">
                  Showing {page * pageSize + 1} to {Math.min((page + 1) * pageSize, employeesPage.totalElements)} of {employeesPage.totalElements} employees
                </div>
                
                <div className="flex items-center gap-2">
                  <button
                    onClick={() => setPage(page - 1)}
                    disabled={page === 0}
                    className="px-3 py-1 border border-gray-300 rounded-md hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed"
                  >
                    <ChevronLeft className="h-5 w-5" />
                  </button>
                  
                  <span className="text-sm text-gray-600">
                    Page {page + 1} of {employeesPage.totalPages}
                  </span>
                  
                  <button
                    onClick={() => setPage(page + 1)}
                    disabled={page >= employeesPage.totalPages - 1}
                    className="px-3 py-1 border border-gray-300 rounded-md hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed"
                  >
                    <ChevronRight className="h-5 w-5" />
                  </button>
                </div>
              </div>
            </div>
          )}
        </>
      ) : (
        <div className="bg-white rounded-lg shadow p-12 text-center">
          <p className="text-gray-500">No employees found</p>
        </div>
      )}
    </div>
  );
}
