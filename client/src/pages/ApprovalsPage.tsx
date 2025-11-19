import { useState } from 'react';
import { useSubordinateAbsences, useApproveAbsence, useRejectAbsence } from '@/hooks/useAbsences';
import { Check, X, Calendar, ChevronLeft, ChevronRight } from 'lucide-react';
import { formatDate } from '@/lib/utils';
import { AbsenceStatus, AbsenceType } from '@/types/common.types';

export function ApprovalsPage() {
  const [page, setPage] = useState(0);
  const pageSize = 10;

  const { data: absencesPage, isLoading, refetch } = useSubordinateAbsences({ page, size: pageSize });
  const approveAbsence = useApproveAbsence();
  const rejectAbsence = useRejectAbsence();

  const handleApprove = async (id: number) => {
    if (confirm('Are you sure you want to approve this absence request?')) {
      try {
        await approveAbsence.mutateAsync({ id });
        refetch();
      } catch (error) {
        console.error('Failed to approve absence:', error);
      }
    }
  };

  const handleReject = async (id: number) => {
    if (confirm('Are you sure you want to reject this absence request?')) {
      try {
        await rejectAbsence.mutateAsync({ id });
        refetch();
      } catch (error) {
        console.error('Failed to reject absence:', error);
      }
    }
  };

  const pendingRequests = absencesPage?.content.filter(
    (a) => a.status === AbsenceStatus.PENDING
  ) || [];

  const processedRequests = absencesPage?.content.filter(
    (a) => a.status !== AbsenceStatus.PENDING
  ) || [];

  return (
    <div className="space-y-6">
      {/* Header */}
      <div>
        <h1 className="text-3xl font-bold text-gray-900">Approvals</h1>
        <p className="text-gray-600 mt-2">Manage absence requests from your team</p>
      </div>

      {isLoading ? (
        <div className="flex items-center justify-center py-12">
          <div className="text-lg text-gray-600">Loading requests...</div>
        </div>
      ) : (
        <>
          {/* Pending Requests */}
          {pendingRequests.length > 0 && (
            <div className="space-y-4">
              <h2 className="text-xl font-semibold text-gray-900">Pending Requests</h2>
              
              {pendingRequests.map((absence) => (
                <div key={absence.id} className="bg-white rounded-lg shadow p-6">
                  <div className="flex items-start gap-4">
                    <div className={`p-3 rounded-full flex-shrink-0 ${getTypeColor(absence.absenceType)}`}>
                      <Calendar className="h-6 w-6" />
                    </div>
                    
                    <div className="flex-1">
                      <div className="flex items-start justify-between mb-2">
                        <div>
                          <h3 className="text-lg font-semibold text-gray-900">
                            {absence.employeeName}
                          </h3>
                          <div className="flex items-center gap-2 mt-1">
                            <span className="text-sm font-medium text-gray-600">{absence.absenceType}</span>
                            <span className={`px-2 py-1 text-xs rounded-full ${getStatusColor(absence.status)}`}>
                              {absence.status}
                            </span>
                          </div>
                        </div>
                        
                        <div className="flex items-center gap-2">
                          <button
                            onClick={() => handleApprove(absence.id)}
                            disabled={approveAbsence.isPending || rejectAbsence.isPending}
                            className="flex items-center gap-1 px-3 py-2 bg-green-600 text-white rounded-md hover:bg-green-700 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
                            title="Approve"
                          >
                            <Check className="h-4 w-4" />
                            Approve
                          </button>
                          
                          <button
                            onClick={() => handleReject(absence.id)}
                            disabled={approveAbsence.isPending || rejectAbsence.isPending}
                            className="flex items-center gap-1 px-3 py-2 bg-red-600 text-white rounded-md hover:bg-red-700 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
                            title="Reject"
                          >
                            <X className="h-4 w-4" />
                            Reject
                          </button>
                        </div>
                      </div>
                      
                      <p className="text-sm text-gray-600 mb-2">
                        <span className="font-medium">Period:</span> {formatDate(absence.startDate)} - {formatDate(absence.endDate)}
                      </p>
                      
                      <div className="bg-gray-50 rounded-md p-3 mt-3">
                        <p className="text-sm font-medium text-gray-700 mb-1">Reason:</p>
                        <p className="text-sm text-gray-600 leading-relaxed">
                          {absence.reason}
                        </p>
                      </div>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}

          {/* Processed Requests */}
          {processedRequests.length > 0 && (
            <div className="space-y-4">
              <h2 className="text-xl font-semibold text-gray-900">
                {pendingRequests.length > 0 ? 'Previously Processed' : 'All Requests'}
              </h2>
              
              {processedRequests.map((absence) => (
                <div key={absence.id} className="bg-white rounded-lg shadow p-6 opacity-75">
                  <div className="flex items-start gap-4">
                    <div className={`p-3 rounded-full flex-shrink-0 ${getTypeColor(absence.absenceType)}`}>
                      <Calendar className="h-6 w-6" />
                    </div>
                    
                    <div className="flex-1">
                      <div className="flex items-start justify-between mb-2">
                        <div>
                          <h3 className="text-lg font-semibold text-gray-900">
                            {absence.employeeName}
                          </h3>
                          <div className="flex items-center gap-2 mt-1">
                            <span className="text-sm font-medium text-gray-600">{absence.absenceType}</span>
                            <span className={`px-2 py-1 text-xs rounded-full ${getStatusColor(absence.status)}`}>
                              {absence.status}
                            </span>
                          </div>
                        </div>
                      </div>
                      
                      <p className="text-sm text-gray-600 mb-2">
                        <span className="font-medium">Period:</span> {formatDate(absence.startDate)} - {formatDate(absence.endDate)}
                      </p>
                      
                      <div className="bg-gray-50 rounded-md p-3 mt-3">
                        <p className="text-sm font-medium text-gray-700 mb-1">Reason:</p>
                        <p className="text-sm text-gray-600 leading-relaxed">
                          {absence.reason}
                        </p>
                      </div>
                      
                      {absence.approvedAt && (
                        <p className="text-sm text-gray-500 mt-3">
                          Responded on: {formatDate(absence.approvedAt)}
                        </p>
                      )}
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}

          {/* Empty State */}
          {pendingRequests.length === 0 && processedRequests.length === 0 && (
            <div className="bg-white rounded-lg shadow p-12 text-center">
              <Calendar className="h-12 w-12 text-gray-400 mx-auto mb-4" />
              <p className="text-gray-500">No absence requests to review</p>
              <p className="text-sm text-gray-400 mt-2">
                Requests from your team will appear here
              </p>
            </div>
          )}

          {/* Pagination */}
          {absencesPage && absencesPage.totalPages > 1 && (
            <div className="bg-white rounded-lg shadow p-4">
              <div className="flex items-center justify-between">
                <div className="text-sm text-gray-600">
                  Showing {page * pageSize + 1} to {Math.min((page + 1) * pageSize, absencesPage.totalElements)} of {absencesPage.totalElements} requests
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
                    Page {page + 1} of {absencesPage.totalPages}
                  </span>
                  
                  <button
                    onClick={() => setPage(page + 1)}
                    disabled={page >= absencesPage.totalPages - 1}
                    className="px-3 py-1 border border-gray-300 rounded-md hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed"
                  >
                    <ChevronRight className="h-5 w-5" />
                  </button>
                </div>
              </div>
            </div>
          )}
        </>
      )}
    </div>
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

function getTypeColor(type: AbsenceType): string {
  switch (type) {
    case AbsenceType.VACATION:
      return 'bg-blue-100 text-blue-600';
    case AbsenceType.SICK_LEAVE:
      return 'bg-red-100 text-red-600';
    case AbsenceType.PERSONAL_LEAVE:
      return 'bg-purple-100 text-purple-600';
    default:
      return 'bg-gray-100 text-gray-600';
  }
}
