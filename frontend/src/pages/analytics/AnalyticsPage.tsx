import { useQuery } from '@tanstack/react-query';
import { Download } from 'lucide-react';
import { api, formatZAR } from '../../api/client';

export function AnalyticsPage() {
  const { data } = useQuery({
    queryKey: ['dashboard-analytics'],
    queryFn: async () => (await api.get<{
      deliveryCompletionRate: number;
      onTimeDeliveryRate: number;
      fuelExpenditure: number;
      tollsExpenditure: number;
      maintenanceExpenditure: number;
    }>('/dashboard/analytics')).data,
  });

  const exportCsv = async () => {
    const res = await api.get('/reports/deliveries/export', { responseType: 'blob' });
    const url = URL.createObjectURL(res.data);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'logistiq-deliveries.csv';
    a.click();
    URL.revokeObjectURL(url);
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Analytics &amp; Reports</h1>
          <p className="text-sm text-slate-500">Calculated directly from PostgreSQL operational records.</p>
        </div>
        <button onClick={exportCsv} className="inline-flex items-center gap-2 px-4 py-2 rounded-lg bg-navy-900 text-white text-sm font-semibold">
          <Download className="w-4 h-4" /> Export Deliveries CSV
        </button>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
        <div className="bg-white rounded-xl border border-slate-200 p-5">
          <p className="text-xs font-semibold uppercase text-slate-500">Delivery Completion Rate</p>
          <p className="mt-2 text-2xl font-bold tabular-nums text-navy-900">{data?.deliveryCompletionRate ?? 0}%</p>
        </div>
        <div className="bg-white rounded-xl border border-slate-200 p-5">
          <p className="text-xs font-semibold uppercase text-slate-500">On-Time Delivery Rate</p>
          <p className="mt-2 text-2xl font-bold tabular-nums text-emerald-600">{data?.onTimeDeliveryRate ?? 0}%</p>
        </div>
        <div className="bg-white rounded-xl border border-slate-200 p-5">
          <p className="text-xs font-semibold uppercase text-slate-500">Fuel Expenditure</p>
          <p className="mt-2 text-2xl font-bold tabular-nums text-electric-600">{formatZAR(data?.fuelExpenditure)}</p>
        </div>
        <div className="bg-white rounded-xl border border-slate-200 p-5">
          <p className="text-xs font-semibold uppercase text-slate-500">Tolls Expenditure</p>
          <p className="mt-2 text-2xl font-bold tabular-nums text-slate-900">{formatZAR(data?.tollsExpenditure)}</p>
        </div>
        <div className="bg-white rounded-xl border border-slate-200 p-5">
          <p className="text-xs font-semibold uppercase text-slate-500">Maintenance Expenditure</p>
          <p className="mt-2 text-2xl font-bold tabular-nums text-amber-600">{formatZAR(data?.maintenanceExpenditure)}</p>
        </div>
      </div>
    </div>
  );
}
