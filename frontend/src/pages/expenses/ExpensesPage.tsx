import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { api, formatZAR } from '../../api/client';
import type { PageResponse } from '../../types';
import { DocumentUpload } from '../../components/common/DocumentUpload';

interface ExpenseRow {
  id: string;
  category: string;
  description: string;
  amount: number;
  expenseDate: string;
  status: string;
  vehicleId?: string;
}

export function ExpensesPage() {
  const qc = useQueryClient();
  const { data } = useQuery({
    queryKey: ['expenses'],
    queryFn: async () => (await api.get<PageResponse<ExpenseRow>>('/expenses')).data,
  });

  const approve = useMutation({
    mutationFn: (id: string) => api.patch(`/expenses/${id}/approve`),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['expenses'] }),
  });

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">Fuel &amp; Operational Expenses</h1>
        <p className="text-sm text-slate-500">BigDecimal-tracked ZAR fuel, tolls, repairs, and approval workflow.</p>
      </div>
      <div className="bg-white rounded-xl border border-slate-200 overflow-x-auto shadow-sm">
        <table className="w-full text-sm text-left">
          <thead className="bg-slate-50 text-xs uppercase text-slate-500 border-b border-slate-200">
            <tr>
              <th className="px-4 py-3">Date</th>
              <th className="px-4 py-3">Category</th>
              <th className="px-4 py-3">Description</th>
              <th className="px-4 py-3 text-right">Amount (ZAR)</th>
              <th className="px-4 py-3">Status</th>
              <th className="px-4 py-3">Receipt</th>
              <th className="px-4 py-3 text-right">Action</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {data?.content.map((e) => (
              <tr key={e.id}>
                <td className="px-4 py-3 tabular-nums">{e.expenseDate}</td>
                <td className="px-4 py-3 font-medium">{e.category}</td>
                <td className="px-4 py-3">{e.description}</td>
                <td className="px-4 py-3 text-right tabular-nums font-medium">{formatZAR(e.amount)}</td>
                <td className="px-4 py-3">{e.status}</td>
                <td className="px-4 py-3"><DocumentUpload entityId={e.id} entityType="expense" /></td>
                <td className="px-4 py-3 text-right">
                  {e.status === 'PENDING' && (
                    <button onClick={() => approve.mutate(e.id)} className="text-xs font-semibold text-electric-600 hover:underline">
                      Approve
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
