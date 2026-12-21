import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useState } from 'react';
import { Plus } from 'lucide-react';
import { api, formatZAR } from '../../api/client';
import type { PageResponse, Shipment } from '../../types';
import { DocumentUpload } from '../../components/common/DocumentUpload';

export function ShipmentsPage() {
  const qc = useQueryClient();
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({ senderName: '', recipientName: '', pickupAddress: '', deliveryAddress: '', description: '', weightKg: '1', priority: 'NORMAL' });
  const { data, isLoading } = useQuery({
    queryKey: ['shipments'],
    queryFn: async () => (await api.get<PageResponse<Shipment>>('/shipments')).data,
  });
  const create = useMutation({ mutationFn: () => api.post<Shipment>('/shipments', { ...form, weightKg: Number(form.weightKg) }), onSuccess: () => { setShowForm(false); setForm({ senderName: '', recipientName: '', pickupAddress: '', deliveryAddress: '', description: '', weightKg: '1', priority: 'NORMAL' }); qc.invalidateQueries({ queryKey: ['shipments'] }); } });

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between gap-4">
        <div>
        <h1 className="text-2xl font-bold text-slate-900">Shipments</h1>
        <p className="text-sm text-slate-500">End-to-end delivery lifecycle with audited status history.</p>
        </div>
        <button onClick={() => setShowForm(!showForm)} className="inline-flex items-center gap-2 rounded-lg bg-navy-900 px-4 py-2 text-sm font-semibold text-white"><Plus size={16} /> New shipment</button>
      </div>

      {showForm && <form onSubmit={(event) => { event.preventDefault(); create.mutate(); }} className="grid gap-3 rounded-xl border border-slate-200 bg-white p-5 sm:grid-cols-2">
        <input required placeholder="Sender name" value={form.senderName} onChange={(event) => setForm({ ...form, senderName: event.target.value })} className="rounded-lg border px-3 py-2 text-sm" />
        <input required placeholder="Recipient name" value={form.recipientName} onChange={(event) => setForm({ ...form, recipientName: event.target.value })} className="rounded-lg border px-3 py-2 text-sm" />
        <input required placeholder="Pickup address" value={form.pickupAddress} onChange={(event) => setForm({ ...form, pickupAddress: event.target.value })} className="rounded-lg border px-3 py-2 text-sm" />
        <input required placeholder="Delivery address" value={form.deliveryAddress} onChange={(event) => setForm({ ...form, deliveryAddress: event.target.value })} className="rounded-lg border px-3 py-2 text-sm" />
        <input required placeholder="Description" value={form.description} onChange={(event) => setForm({ ...form, description: event.target.value })} className="rounded-lg border px-3 py-2 text-sm" />
        <div className="flex gap-3"><input required min="0.1" step="0.1" type="number" aria-label="Weight in kilograms" placeholder="Weight (kg)" value={form.weightKg} onChange={(event) => setForm({ ...form, weightKg: event.target.value })} className="min-w-0 flex-1 rounded-lg border px-3 py-2 text-sm" /><select value={form.priority} onChange={(event) => setForm({ ...form, priority: event.target.value })} className="rounded-lg border px-3 py-2 text-sm"><option>NORMAL</option><option>HIGH</option><option>URGENT</option></select></div>
        {create.isError && <p role="alert" className="text-sm text-red-700 sm:col-span-2">Shipment could not be created. Check the form and try again.</p>}
        <div className="flex justify-end gap-2 sm:col-span-2"><button type="button" onClick={() => setShowForm(false)} className="rounded-lg border px-4 py-2 text-sm">Cancel</button><button disabled={create.isPending} className="rounded-lg bg-electric-500 px-4 py-2 text-sm font-semibold text-white disabled:opacity-60">{create.isPending ? 'Creating…' : 'Create shipment'}</button></div>
      </form>}

      <div className="bg-white rounded-xl border border-slate-200 overflow-x-auto shadow-sm">
        <table className="w-full text-sm text-left">
          <thead className="bg-slate-50 text-xs uppercase text-slate-500 border-b border-slate-200">
            <tr>
              <th className="px-4 py-3">Tracking #</th>
              <th className="px-4 py-3">Route</th>
              <th className="px-4 py-3">Priority</th>
              <th className="px-4 py-3 text-right">Weight (kg)</th>
              <th className="px-4 py-3 text-right">Revenue (ZAR)</th>
              <th className="px-4 py-3">Status</th>
              <th className="px-4 py-3">Proofs</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {isLoading && <tr><td colSpan={7} className="px-4 py-6 text-center text-slate-500">Loading shipments...</td></tr>}
            {data?.content.map((s) => (
              <tr key={s.id} className="hover:bg-slate-50">
                <td className="px-4 py-3 font-semibold text-electric-600">{s.trackingNumber}</td>
                <td className="px-4 py-3">
                  <div className="font-medium text-slate-900">{s.senderName} &rarr; {s.recipientName}</div>
                  <div className="text-xs text-slate-500">{s.pickupAddress} to {s.deliveryAddress}</div>
                </td>
                <td className="px-4 py-3"><DocumentUpload entityId={s.id} entityType="shipment" /></td>
                <td className="px-4 py-3">{s.priority}</td>
                <td className="px-4 py-3 text-right tabular-nums">{s.weightKg.toLocaleString()}</td>
                <td className="px-4 py-3 text-right tabular-nums font-medium">{formatZAR(s.quotedRevenue)}</td>
                <td className="px-4 py-3">
                  <span className="inline-flex px-2.5 py-0.5 text-xs font-medium rounded-full border bg-slate-100 text-slate-700 border-slate-200">
                    {s.status}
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
