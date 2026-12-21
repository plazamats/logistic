import { Link, useParams } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { ArrowLeft, UserRound } from 'lucide-react';
import { api } from '../../api/client';
import type { Driver } from '../../types';

export function DriverDetailPage() {
  const { id = '' } = useParams();
  const { data, isLoading, isError } = useQuery({ queryKey: ['driver', id], queryFn: async () => (await api.get<Driver>(`/drivers/${id}`)).data });
  if (isLoading) return <p className="text-sm text-slate-500">Loading driver…</p>;
  if (isError || !data) return <p role="alert" className="text-sm text-red-700">Driver details could not be loaded.</p>;
  const fields = [['Email', data.email], ['Phone', data.phone], ['Licence', `${data.licenceNumber} (${data.licenceCategory})`], ['Licence expiry', data.licenceExpiryDate], ['Employment', data.employmentStatus], ['Availability', data.availabilityStatus], ['Rating', String(data.rating ?? 'Not rated')], ['Assigned vehicle', data.assignedVehicleId || 'None']];
  return <div className="space-y-6"><Link to="/drivers" className="inline-flex items-center gap-2 text-sm text-sky-700"><ArrowLeft size={16} /> Back to drivers</Link><header className="flex items-center gap-3"><UserRound className="text-sky-700" /><div><h1 className="text-2xl font-bold text-slate-900">{data.fullName}</h1><p className="text-sm text-slate-500">Driver profile and licence details</p></div></header><section className="grid gap-3 rounded-xl border border-slate-200 bg-white p-5 sm:grid-cols-2 lg:grid-cols-3">{fields.map(([label, value]) => <div key={label} className="rounded-lg bg-slate-50 p-3"><p className="text-xs font-semibold uppercase tracking-wide text-slate-500">{label}</p><p className="mt-1 break-words text-sm font-medium text-slate-900">{value}</p></div>)}</section></div>;
}
