import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { Bell, Check } from 'lucide-react';
import { api } from '../../api/client';
import type { PageResponse } from '../../types';

interface NotificationRow {
  id: string;
  type: string;
  severity: string;
  title: string;
  message: string;
  readFlag: boolean;
  createdAt: string;
}

export function NotificationsPage() {
  const qc = useQueryClient();
  const { data } = useQuery({
    queryKey: ['notifications'],
    queryFn: async () => (await api.get<PageResponse<NotificationRow>>('/notifications')).data,
  });

  const markRead = useMutation({
    mutationFn: (id: string) => api.patch(`/notifications/${id}/read`),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['notifications'] }),
  });

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">Notifications &amp; Alerts</h1>
        <p className="text-sm text-slate-500">Maintenance reminders, expiring licences, and dispatch alerts.</p>
      </div>
      <div className="space-y-3">
        {data?.content.map((n) => (
          <div
            key={n.id}
            className={`p-4 rounded-xl border flex items-start justify-between gap-4 ${
              n.readFlag ? 'bg-slate-50 border-slate-200' : 'bg-white border-electric-400/50 shadow-sm'
            }`}
          >
            <div className="flex gap-3">
              <Bell className={`w-5 h-5 mt-0.5 ${n.severity === 'WARNING' ? 'text-amber-500' : 'text-electric-500'}`} />
              <div>
                <p className="font-semibold text-sm text-slate-900">{n.title}</p>
                <p className="text-sm text-slate-600 mt-0.5">{n.message}</p>
                <p className="text-xs text-slate-400 mt-1">{new Date(n.createdAt).toLocaleString()}</p>
              </div>
            </div>
            {!n.readFlag && (
              <button
                onClick={() => markRead.mutate(n.id)}
                className="inline-flex items-center gap-1 text-xs font-medium text-electric-600 hover:underline shrink-0"
              >
                <Check className="w-3.5 h-3.5" /> Mark read
              </button>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}
