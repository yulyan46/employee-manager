import { useState } from 'react';
import { useFeedback, useCreateFeedback } from '@/hooks/useFeedback';
import { useEmployees } from '@/hooks/useEmployees';
import { useAuth } from '@/hooks/useAuth';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { MessageSquare, Plus, ChevronLeft, ChevronRight } from 'lucide-react';
import { formatDate } from '@/lib/utils';

const feedbackSchema = z.object({
  employeeId: z.number().min(1, 'Please select an employee'),
  feedbackText: z.string().min(10, 'Feedback must be at least 10 characters'),
});

type FeedbackFormData = z.infer<typeof feedbackSchema>;

export function FeedbackPage() {
  const [page, setPage] = useState(0);
  const [showForm, setShowForm] = useState(false);
  const pageSize = 10;
  const { user } = useAuth();

  const employeeId = user?.employeeId ?? 0;
  const { data: feedbackPage, isLoading, refetch } = useFeedback(employeeId, { page, size: pageSize });
  const { data: employeesPage } = useEmployees({ page: 0, size: 100 });
  const createFeedback = useCreateFeedback();

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
    reset,
  } = useForm<FeedbackFormData>({
    resolver: zodResolver(feedbackSchema),
  });

  const onSubmit = async (data: FeedbackFormData) => {
    try {
      await createFeedback.mutateAsync({
        toEmployeeId: data.employeeId,
        message: data.feedbackText,
      });
      reset();
      setShowForm(false);
      refetch();
    } catch (error) {
      console.error('Failed to submit feedback:', error);
    }
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold text-gray-900">Feedback</h1>
          <p className="text-gray-600 mt-2">Give and receive feedback</p>
        </div>

        <button
          onClick={() => setShowForm(!showForm)}
          className="flex items-center gap-2 px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700"
        >
          <Plus className="h-4 w-4" />
          {showForm ? 'Cancel' : 'Give Feedback'}
        </button>
      </div>

      {/* Feedback Form */}
      {showForm && (
        <div className="bg-white rounded-lg shadow p-6">
          <h2 className="text-xl font-semibold text-gray-900 mb-4">Give Feedback</h2>
          
          <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
            <div>
              <label htmlFor="employeeId" className="block text-sm font-medium text-gray-700 mb-2">
                Select Employee
              </label>
              <select
                {...register('employeeId', { valueAsNumber: true })}
                id="employeeId"
                className="w-full px-4 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent"
              >
                <option value="">Choose an employee...</option>
                {employeesPage?.content.map((employee) => (
                  <option key={employee.id} value={employee.id}>
                    {employee.firstName} {employee.lastName} - {employee.jobTitle}
                  </option>
                ))}
              </select>
              {errors.employeeId && (
                <p className="mt-1 text-sm text-red-600" role="alert">
                  {errors.employeeId.message}
                </p>
              )}
            </div>

            <div>
              <label htmlFor="feedbackText" className="block text-sm font-medium text-gray-700 mb-2">
                Feedback
              </label>
              <textarea
                {...register('feedbackText')}
                id="feedbackText"
                rows={5}
                className="w-full px-4 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                placeholder="Share your feedback..."
              />
              {errors.feedbackText && (
                <p className="mt-1 text-sm text-red-600" role="alert">
                  {errors.feedbackText.message}
                </p>
              )}
            </div>

            <button
              type="submit"
              disabled={isSubmitting}
              className="w-full bg-blue-600 text-white py-2 px-4 rounded-md hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed"
            >
              {isSubmitting ? 'Submitting...' : 'Submit Feedback'}
            </button>
          </form>
        </div>
      )}

      {/* Feedback List */}
      {isLoading ? (
        <div className="flex items-center justify-center py-12">
          <div className="text-lg text-gray-600">Loading feedback...</div>
        </div>
      ) : feedbackPage && feedbackPage.content.length > 0 ? (
        <>
          <div className="space-y-4">
            {feedbackPage.content.map((feedback) => (
              <div key={feedback.id} className="bg-white rounded-lg shadow p-6">
                <div className="flex items-start gap-4">
                  <div className="bg-purple-100 p-3 rounded-full flex-shrink-0">
                    <MessageSquare className="h-6 w-6 text-purple-600" />
                  </div>
                  
                  <div className="flex-1">
                    <div className="flex items-start justify-between">
                      <div>
                        <p className="text-sm text-gray-600">
                          From: <span className="font-medium text-gray-900">
                            {feedback.fromEmployeeName}
                          </span>
                        </p>
                        <p className="text-sm text-gray-600 mt-1">
                          To: <span className="font-medium text-gray-900">
                            {feedback.toEmployeeName}
                          </span>
                        </p>
                      </div>
                      <span className="text-sm text-gray-500">
                        {formatDate(feedback.createdAt)}
                      </span>
                    </div>
                    
                    <p className="text-gray-700 mt-4 leading-relaxed">
                      {feedback.message}
                    </p>
                  </div>
                </div>
              </div>
            ))}
          </div>

          {/* Pagination */}
          {feedbackPage.totalPages > 1 && (
            <div className="bg-white rounded-lg shadow p-4">
              <div className="flex items-center justify-between">
                <div className="text-sm text-gray-600">
                  Showing {page * pageSize + 1} to {Math.min((page + 1) * pageSize, feedbackPage.totalElements)} of {feedbackPage.totalElements} feedback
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
                    Page {page + 1} of {feedbackPage.totalPages}
                  </span>
                  
                  <button
                    onClick={() => setPage(page + 1)}
                    disabled={page >= feedbackPage.totalPages - 1}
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
          <MessageSquare className="h-12 w-12 text-gray-400 mx-auto mb-4" />
          <p className="text-gray-500">No feedback yet</p>
          <p className="text-sm text-gray-400 mt-2">Be the first to give feedback!</p>
        </div>
      )}
    </div>
  );
}
