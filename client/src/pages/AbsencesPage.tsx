import { useState } from 'react';
import { useAbsences, useCreateAbsence, useCancelAbsence } from '@/hooks/useAbsences';
import { useAuth } from '@/hooks/useAuth';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Calendar, Plus, ChevronLeft, ChevronRight, X } from 'lucide-react';
import { formatDate } from '@/lib/utils';
import { AbsenceType, AbsenceStatus } from '@/types/common.types';

const absenceSchema = z.object({
  type: z.nativeEnum(AbsenceType, { errorMap: () => ({ message: 'Please select a type' }) }),
  startDate: z.string().min(1, 'Start date is required'),
  endDate: z.string().min(1, 'End date is required'),
  reason: z.string().min(10, 'Reason must be at least 10 characters'),
}).refine((data) => new Date(data.endDate) >= new Date(data.startDate), {
  message: 'End date must be after or equal to start date',
  path: ['endDate'],
});

type AbsenceFormData = z.infer<typeof absenceSchema>;

export function AbsencesPage() {
  const [page, setPage] = useState(0);
  const [showForm, setShowForm] = useState(false);
  const pageSize = 10;
  const { user } = useAuth();

  const employeeId = user?.employeeId ?? 0;
  const { data: absencesPage, isLoading, refetch } = useAbsences(employeeId, { page, size: pageSize });
  const createAbsence = useCreateAbsence();
  const cancelAbsence = useCancelAbsence();

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
    reset,
  } = useForm<AbsenceFormData>({
    resolver: zodResolver(absenceSchema),
  });

  const onSubmit = async (data: AbsenceFormData) => {
    try {
      await createAbsence.mutateAsync({
        absenceType: data.type,
        startDate: data.startDate,
        endDate: data.endDate,
        reason: data.reason,
      });
      reset();
      setShowForm(false);
      refetch();
    } catch (error) {
      console.error('Failed to create absence:', error);
    }
  };

  const handleCancel = async (id: number) => {
    if (confirm('Are you sure you want to cancel this absence request?')) {
      try {
        await cancelAbsence.mutateAsync(id);
        refetch();
      } catch (error) {
        console.error('Failed to cancel absence:', error);
      }
    }
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold text-gray-900">Absences</h1>
          <p className="text-gray-600 mt-2">Manage your absence requests</p>
        </div>

        <button
          onClick={() => setShowForm(!showForm)}
          className="flex items-center gap-2 px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700"
        >
          <Plus className="h-4 w-4" />
          {showForm ? 'Cancel' : 'Request Absence'}
        </button>
      </div>

      {/* Absence Request Form */}
      {showForm && (
        <div className="bg-white rounded-lg shadow p-6">
          <h2 className="text-xl font-semibold text-gray-900 mb-4">Request Absence</h2>
          
          <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
            <div>
              <label htmlFor="type" className="block text-sm font-medium text-gray-700 mb-2">
                Absence Type
              </label>
              <select
                {...register('type')}
                id="type"
                className="w-full px-4 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent"
              >
                <option value="">Select type...</option>
                <option value={AbsenceType.VACATION}>Vacation</option>
                <option value={AbsenceType.SICK_LEAVE}>Sick Leave</option>
                <option value={AbsenceType.PERSONAL_LEAVE}>Personal Leave</option>
              </select>
              {errors.type && (
                <p className="mt-1 text-sm text-red-600" role="alert">
                  {errors.type.message}
                </p>
              )}
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div>
                <label htmlFor="startDate" className="block text-sm font-medium text-gray-700 mb-2">
                  Start Date
                </label>
                <input
                  {...register('startDate')}
                  type="date"
                  id="startDate"
                  className="w-full px-4 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                />
                {errors.startDate && (
                  <p className="mt-1 text-sm text-red-600" role="alert">
                    {errors.startDate.message}
                  </p>
                )}
              </div>

              <div>
                <label htmlFor="endDate" className="block text-sm font-medium text-gray-700 mb-2">
                  End Date
                </label>
                <input
                  {...register('endDate')}
                  type="date"
                  id="endDate"
                  className="w-full px-4 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                />
                {errors.endDate && (
                  <p className="mt-1 text-sm text-red-600" role="alert">
                    {errors.endDate.message}
                  </p>
                )}
              </div>
            </div>

            <div>
              <label htmlFor="reason" className="block text-sm font-medium text-gray-700 mb-2">
                Reason
              </label>
              <textarea
                {...register('reason')}
                id="reason"
                rows={4}
                className="w-full px-4 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                placeholder="Explain the reason for your absence..."
              />
              {errors.reason && (
                <p className="mt-1 text-sm text-red-600" role="alert">
                  {errors.reason.message}
                </p>
              )}
            </div>

            <button
              type="submit"
              disabled={isSubmitting}
              className="w-full bg-blue-600 text-white py-2 px-4 rounded-md hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed"
            >
              {isSubmitting ? 'Submitting...' : 'Submit Request'}
            </button>
          </form>
        </div>
      )}

      {/* Absences List */}
      {isLoading ? (
        <div className="flex items-center justify-center py-12">
          <div className="text-lg text-gray-600">Loading absences...</div>
        </div>
      ) : absencesPage && absencesPage.content.length > 0 ? (
        <>
          <div className="space-y-4">
            {absencesPage.content.map((absence) => (
              <div key={absence.id} className="bg-white rounded-lg shadow p-6">
                <div className="flex items-start justify-between">
                  <div className="flex items-start gap-4 flex-1">
                    <div className={`p-3 rounded-full flex-shrink-0 ${getTypeColor(absence.absenceType)}`}>
                      <Calendar className="h-6 w-6" />
                    </div>
                    
                    <div className="flex-1">
                      <div className="flex items-center gap-3 mb-2">
                        <h3 className="text-lg font-semibold text-gray-900">{absence.absenceType}</h3>
                        <span className={`px-2 py-1 text-xs rounded-full ${getStatusColor(absence.status)}`}>
                          {absence.status}
                        </span>
                      </div>
                      
                      <p className="text-sm text-gray-600 mb-2">
                        {formatDate(absence.startDate)} - {formatDate(absence.endDate)}
                      </p>
                      
                      <p className="text-gray-700 leading-relaxed">
                        {absence.reason}
                      </p>
                      
                      {absence.approvedAt && (
                        <p className="text-sm text-gray-500 mt-3">
                          Responded on: {formatDate(absence.approvedAt)}
                        </p>
                      )}
                    </div>
                  </div>

                  {absence.status === AbsenceStatus.PENDING && (
                    <button
                      onClick={() => handleCancel(absence.id)}
                      className="flex items-center gap-1 px-3 py-1 text-red-600 hover:bg-red-50 rounded-md transition-colors"
                      title="Cancel request"
                    >
                      <X className="h-4 w-4" />
                      Cancel
                    </button>
                  )}
                </div>
              </div>
            ))}
          </div>

          {/* Pagination */}
          {absencesPage.totalPages > 1 && (
            <div className="bg-white rounded-lg shadow p-4">
              <div className="flex items-center justify-between">
                <div className="text-sm text-gray-600">
                  Showing {page * pageSize + 1} to {Math.min((page + 1) * pageSize, absencesPage.totalElements)} of {absencesPage.totalElements} absences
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
      ) : (
        <div className="bg-white rounded-lg shadow p-12 text-center">
          <Calendar className="h-12 w-12 text-gray-400 mx-auto mb-4" />
          <p className="text-gray-500">No absence requests</p>
          <p className="text-sm text-gray-400 mt-2">Request your first absence using the button above</p>
        </div>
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
