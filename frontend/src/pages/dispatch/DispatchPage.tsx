import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { api } from '../../api/client';
import type { Driver, PageResponse, Shipment, Vehicle } from '../../types';

export function DispatchPage() {
  const qc = useQueryClient();
  const [shipmentId, setShipmentId] = useState('');
  const [driverId, setDriverId] = useState('');
  const [vehicleId, setVehicleId] = useState('');
  const [message, setMessage] = useState<{ type: 'ok' | 'err'; text: string } | null>(null);

  const { data: shipments } = useQuery({
    queryKey: ['shipments-pending'],
    queryFn: async () => (await api.get<PageResponse<Shipment>>('/shipments', { params: { status: 'PENDING' } })).data.content,
  });
  const { data: vehicles } = useQuery({
    queryKey: ['vehicles-available'],
    queryFn: async () => (await api.get<PageResponse<Vehicle>>('/vehicles', { params: { status: 'AVAILABLE' } })).data.content,
  });
  const { data: drivers } = useQuery({
    queryKey: ['drivers-all'],
    queryFn: async () => (await api.get<PageResponse<Driver>>('/drivers')).data.content,
  });

  const assign = useMutation({
    mutationFn: () =>
      api.post('/dispatch/assign', {
        shipmentId,
        driverId,
        vehicleId,
        scheduledStart: new Date().toISOString(),
        scheduledEnd: new Date(Date.now() + 8 * 3600 * 1000).toISOString(),
      }),
    onSuccess: () => {
      setMessage({ type: 'ok', text: 'Dispatch assigned cleanly with zero conflicts.' });
      qc.invalidateQueries();
    },
    onError: (err: unknown) => {
      const msg = (err as { response?: { data?: { message?: string } } })?.response?.data?.message;
      setMessage({ type: 'err', text: msg || 'Conflict detected while assigning dispatch.' });
    },
  });

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">Dispatch Centre</h1>
        <p className="text-sm text-slate-500">Conflict-checked assignment backed by PostgreSQL pessimistic row locking.</p>
      </div>

      {message && (
        <div className={`p-3 rounded-lg text-sm border ${message.type === 'ok' ? 'bg-emerald-50 border-emerald-200 text-emerald-700' : 'bg-red-50 border-red-200 text-red-700'}`}>
          {message.text}
        </div>
      )}

      <div className="bg-white rounded-xl border border-slate-200 p-6 shadow-sm space-y-4">
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <select value={shipmentId} onChange={(e) => setShipmentId(e.target.value)} className="px-3 py-2.5 border rounded-lg text-sm">
            <option value="">Select pending shipment</option>
            {shipments?.map((s) => <option key={s.id} value={s.id}>{s.trackingNumber} — {s.recipientName}</option>)}
          </select>
          <select value={driverId} onChange={(e) => setDriverId(e.target.value)} className="px-3 py-2.5 border rounded-lg text-sm">
            <option value="">Select eligible driver</option>
            {drivers?.map((d) => <option key={d.id} value={d.id}>{d.fullName} ({d.availabilityStatus})</option>)}
          </select>
          <select value={vehicleId} onChange={(e) => setVehicleId(e.target.value)} className="px-3 py-2.5 border rounded-lg text-sm">
            <option value="">Select available vehicle</option>
            {vehicles?.map((v) => <option key={v.id} value={v.id}>{v.registrationNumber} — {v.make} {v.model}</option>)}
          </select>
        </div>
        <button
          disabled={!shipmentId || !driverId || !vehicleId || assign.isPending}
          onClick={() => assign.mutate()}
          className="px-5 py-2.5 rounded-lg bg-electric-500 hover:bg-electric-600 text-white text-sm font-semibold disabled:opacity-50"
        >
          {assign.isPending ? 'Assigning...' : 'Assign Dispatch'}
        </button>
      </div>
    </div>
  );
}
