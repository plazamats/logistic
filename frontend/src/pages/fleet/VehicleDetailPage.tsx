import { Link, useParams } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { ArrowLeft, Truck } from 'lucide-react';
import { api } from '../../api/client';
import type { Vehicle } from '../../types';
import { DocumentUpload } from '../../components/common/DocumentUpload';

export function VehicleDetailPage() {
  const { id = '' } = useParams();
  const { data, isLoading, isError } = useQuery({ queryKey: ['vehicle', id], queryFn: async () => (await api.get<Vehicle>(`/vehicles/${id}`)).data });
  if (isLoading) return <p className="text-sm text-slate-500">Loading vehicle…</p>;
  if (isError || !data) return <p role="alert" className="text-sm text-red-700">Vehicle details could not be loaded.</p>;
  const fields = [['Registration', data.registrationNumber], ['VIN', data.vin], ['Make and model', `${data.make} ${data.model} (${data.year})`], ['Type', data.vehicleType], ['Fuel', data.fuelType], ['Capacity', `${data.capacityKg.toLocaleString()} kg`], ['Mileage', `${data.currentMileageKm.toLocaleString()} km`], ['Status', data.status], ['Insurance expiry', data.insuranceExpiry || 'Not recorded'], ['Licence expiry', data.licenceExpiry || 'Not recorded']];
  return <div className="space-y-6"><Link to="/fleet" className="inline-flex items-center gap-2 text-sm text-sky-700"><ArrowLeft size={16} /> Back to fleet</Link><header className="flex flex-wrap items-center justify-between gap-3"><div className="flex items-center gap-3"><Truck className="text-sky-700" /><div><h1 className="text-2xl font-bold text-slate-900">{data.registrationNumber}</h1><p className="text-sm text-slate-500">Vehicle record and compliance details</p></div></div><DocumentUpload entityId={data.id} entityType="vehicle" /></header><section className="grid gap-3 rounded-xl border border-slate-200 bg-white p-5 sm:grid-cols-2 lg:grid-cols-3">{fields.map(([label, value]) => <div key={label} className="rounded-lg bg-slate-50 p-3"><p className="text-xs font-semibold uppercase tracking-wide text-slate-500">{label}</p><p className="mt-1 text-sm font-medium text-slate-900">{value}</p></div>)}</section></div>;
}
