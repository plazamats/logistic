import { useQuery } from '@tanstack/react-query';
import { api } from '../../api/client';
import { useNavigate } from 'react-router-dom';
import type { Driver, PageResponse } from '../../types';

export function DriversPage() {
  const navigate = useNavigate();
  const { data, isLoading } = useQuery({
    queryKey: ['drivers'],
    queryFn: async () => (await api.get<PageResponse<Driver>>('/drivers')).data,
  });

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">Drivers</h1>
        <p className="text-sm text-slate-500">Employment status, licence categories, and expiry monitoring.</p>
      </div>

      <div className="bg-white rounded-xl border border-slate-200 overflow-x-auto shadow-sm">
        <table className="w-full text-sm text-left">
          <thead className="bg-slate-50 text-xs uppercase text-slate-500 border-b border-slate-200">
            <tr>
              <th className="px-4 py-3">Driver</th>
              <th className="px-4 py-3">Licence</th>
              <th className="px-4 py-3">Expiry</th>
              <th className="px-4 py-3">Availability</th>
              <th className="px-4 py-3 text-right">Rating</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {isLoading && <tr><td colSpan={5} className="px-4 py-6 text-center text-slate-500">Loading drivers...</td></tr>}
            {data?.content.map((d) => (
              <tr key={d.id} onClick={() => navigate(`/drivers/${d.id}`)} className="cursor-pointer hover:bg-slate-50">
                <td className="px-4 py-3">
                  <div className="font-semibold text-navy-900">{d.fullName}</div>
                  <div className="text-xs text-slate-500">{d.phone} &middot; {d.email}</div>
                </td>
                <td className="px-4 py-3">{d.licenceNumber} ({d.licenceCategory})</td>
                <td className="px-4 py-3 tabular-nums">{d.licenceExpiryDate}</td>
                <td className="px-4 py-3">
                  <span className="inline-flex px-2.5 py-0.5 text-xs font-medium rounded-full border bg-blue-50 text-blue-700 border-blue-200">
                    {d.availabilityStatus}
                  </span>
                </td>
                <td className="px-4 py-3 text-right tabular-nums">{d.rating}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
