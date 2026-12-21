import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { Plus, Search } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { api } from '../../api/client';
import type { PageResponse, Vehicle, VehicleStatus } from '../../types';

const badgeStyles: Record<VehicleStatus, string> = {
  AVAILABLE: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  ASSIGNED: 'bg-blue-50 text-blue-700 border-blue-200',
  IN_TRANSIT: 'bg-indigo-50 text-indigo-700 border-indigo-200',
  MAINTENANCE: 'bg-amber-50 text-amber-700 border-amber-200',
  OUT_OF_SERVICE: 'bg-slate-100 text-slate-600 border-slate-300',
};

export function FleetPage() {
  const navigate = useNavigate();
  const qc = useQueryClient();
  const [search, setSearch] = useState('');
  const [status, setStatus] = useState<string>('');
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({
    registrationNumber: '', make: '', model: '', year: '2024',
    vehicleType: 'HEAVY_TRUCK', vin: '', capacityKg: '24000',
    fuelType: 'DIESEL', currentMileageKm: '0',
  });

  const { data, isLoading } = useQuery({
    queryKey: ['vehicles', search, status],
    queryFn: async () =>
      (await api.get<PageResponse<Vehicle>>('/vehicles', {
        params: { search: search || undefined, status: status || undefined },
      })).data,
  });

  const createMutation = useMutation({
    mutationFn: () =>
      api.post('/vehicles', {
        ...form,
        year: Number(form.year),
        capacityKg: Number(form.capacityKg),
        currentMileageKm: Number(form.currentMileageKm),
      }),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['vehicles'] });
      setShowForm(false);
    },
  });

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Fleet Management</h1>
          <p className="text-sm text-slate-500">Vehicles, capacities, mileage, and compliance statuses.</p>
        </div>
        <button
          onClick={() => setShowForm(!showForm)}
          className="inline-flex items-center gap-2 px-4 py-2 rounded-lg bg-navy-900 hover:bg-navy-800 text-white text-sm font-semibold"
        >
          <Plus className="w-4 h-4" /> Register vehicle
        </button>
      </div>

      {showForm && (
        <form
          onSubmit={(e) => { e.preventDefault(); createMutation.mutate(); }}
          className="bg-white rounded-xl border border-slate-200 p-5 grid grid-cols-1 sm:grid-cols-3 gap-4"
        >
          <input required placeholder="Registration (e.g. CA 123-456)" value={form.registrationNumber} onChange={(e) => setForm({ ...form, registrationNumber: e.target.value })} className="px-3 py-2 border rounded-lg text-sm" />
          <input required placeholder="Make" value={form.make} onChange={(e) => setForm({ ...form, make: e.target.value })} className="px-3 py-2 border rounded-lg text-sm" />
          <input required placeholder="Model" value={form.model} onChange={(e) => setForm({ ...form, model: e.target.value })} className="px-3 py-2 border rounded-lg text-sm" />
          <input required placeholder="VIN" value={form.vin} onChange={(e) => setForm({ ...form, vin: e.target.value })} className="px-3 py-2 border rounded-lg text-sm" />
          <input required type="number" placeholder="Year" value={form.year} onChange={(e) => setForm({ ...form, year: e.target.value })} className="px-3 py-2 border rounded-lg text-sm" />
          <input required type="number" placeholder="Capacity (kg)" value={form.capacityKg} onChange={(e) => setForm({ ...form, capacityKg: e.target.value })} className="px-3 py-2 border rounded-lg text-sm" />
          <div className="sm:col-span-3 flex justify-end gap-2">
            <button type="button" onClick={() => setShowForm(false)} className="px-4 py-2 text-sm border rounded-lg">Cancel</button>
            <button type="submit" disabled={createMutation.isPending} className="px-4 py-2 text-sm font-semibold bg-electric-500 text-white rounded-lg">
              {createMutation.isPending ? 'Saving...' : 'Save vehicle'}
            </button>
          </div>
        </form>
      )}

      <div className="flex flex-wrap gap-3">
        <div className="relative flex-1 min-w-[220px]">
          <Search className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
          <input
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Search registration, make, or model..."
            className="w-full pl-9 pr-3 py-2 border border-slate-300 rounded-lg text-sm bg-white"
          />
        </div>
        <select value={status} onChange={(e) => setStatus(e.target.value)} className="px-3 py-2 border border-slate-300 rounded-lg text-sm bg-white">
          <option value="">All statuses</option>
          <option value="AVAILABLE">Available</option>
          <option value="ASSIGNED">Assigned</option>
          <option value="IN_TRANSIT">In Transit</option>
          <option value="MAINTENANCE">Maintenance</option>
          <option value="OUT_OF_SERVICE">Out of Service</option>
        </select>
      </div>

      <div className="bg-white rounded-xl border border-slate-200 overflow-x-auto shadow-sm">
        <table className="w-full text-sm text-left">
          <thead className="bg-slate-50 text-xs uppercase text-slate-500 border-b border-slate-200">
            <tr>
              <th className="px-4 py-3">Registration</th>
              <th className="px-4 py-3">Vehicle</th>
              <th className="px-4 py-3">Type</th>
              <th className="px-4 py-3 text-right">Capacity (kg)</th>
              <th className="px-4 py-3 text-right">Mileage (km)</th>
              <th className="px-4 py-3">Status</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {isLoading && <tr><td colSpan={6} className="px-4 py-6 text-center text-slate-500">Loading fleet...</td></tr>}
            {data?.content.map((v) => (
              <tr key={v.id} onClick={() => navigate(`/fleet/${v.id}`)} className="cursor-pointer hover:bg-slate-50">
                <td className="px-4 py-3 font-semibold text-navy-900">{v.registrationNumber}</td>
                <td className="px-4 py-3">{v.make} {v.model} ({v.year})</td>
                <td className="px-4 py-3 text-slate-500">{v.vehicleType}</td>
                <td className="px-4 py-3 text-right tabular-nums">{v.capacityKg.toLocaleString()}</td>
                <td className="px-4 py-3 text-right tabular-nums">{v.currentMileageKm.toLocaleString()}</td>
                <td className="px-4 py-3">
                  <span className={`inline-flex px-2.5 py-0.5 text-xs font-medium rounded-full border ${badgeStyles[v.status]}`}>
                    {v.status}
                  </span>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
