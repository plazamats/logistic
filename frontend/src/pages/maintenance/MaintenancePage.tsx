import { useQuery } from '@tanstack/react-query';
import { api, formatZAR } from '../../api/client';
import type { PageResponse } from '../../types';

interface MaintenanceRow {
  id: string;
  maintenanceType: string;
  description: string;
  serviceProvider?: string;
  serviceDate: string;
  nextServiceDate?: string;
  cost: number;
  status: string;
}

export function MaintenancePage() {
  const { data } = useQuery({
    queryKey: ['maintenance'],
    queryFn: async () => (await api.get<PageResponse<MaintenanceRow>>('/maintenance')).data,
  });

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">Vehicle Maintenance</h1>
        <p className="text-sm text-slate-500">Scheduled services, repairs, and upcoming service dates.</p>
      </div>
      <div className="bg-white rounded-xl border border-slate-200 overflow-x-auto shadow-sm">
        <table className="w-full text-sm text-left">
          <thead className="bg-slate-50 text-xs uppercase text-slate-500 border-b border-slate-200">
            <tr>
              <th className="px-4 py-3">Type</th>
              <th className="px-4 py-3">Description</th>
              <th className="px-4 py-3">Service Date</th>
              <th className="px-4 py-3">Next Due</th>
              <th className="px-4 py-3 text-right">Cost (ZAR)</th>
              <th className="px-4 py-3">Status</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {data?.content.map((m) => (
              <tr key={m.id}>
                <td className="px-4 py-3 font-medium text-navy-900">{m.maintenanceType}</td>
                <td className="px-4 py-3">{m.description}</td>
                <td className="px-4 py-3 tabular-nums">{m.serviceDate}</td>
                <td className="px-4 py-3 tabular-nums">{m.nextServiceDate || '—'}</td>
                <td className="px-4 py-3 text-right tabular-nums">{formatZAR(m.cost)}</td>
                <td className="px-4 py-3">{m.status}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
