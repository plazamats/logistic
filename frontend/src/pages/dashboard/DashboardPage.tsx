import { useQuery } from '@tanstack/react-query';
import {
  Truck, Users, Package, AlertTriangle, CheckCircle2, Clock, Wallet, TrendingUp
} from 'lucide-react';
import {
  ResponsiveContainer, BarChart, Bar, XAxis, YAxis, Tooltip, CartesianGrid
} from 'recharts';
import { api, formatZAR } from '../../api/client';
import type { DashboardOverview } from '../../types';

export function DashboardPage() {
  const { data, isLoading, isError } = useQuery({
    queryKey: ['dashboard-overview'],
    queryFn: async () => (await api.get<DashboardOverview>('/dashboard/overview')).data,
  });

  if (isLoading) return <div className="p-8 text-sm text-slate-500">Loading live metrics...</div>;
  if (isError || !data) {
    return (
      <div className="p-4 rounded-lg bg-red-50 border border-red-200 text-sm text-red-700">
        Unable to load dashboard metrics. Confirm the backend API is running.
      </div>
    );
  }

  const kpis = [
    { label: 'Total Vehicles', value: data.totalVehicles, sub: `${data.availableVehicles} available`, icon: Truck, tone: 'text-navy-900' },
    { label: 'On Delivery', value: data.vehiclesOnDelivery, sub: `${data.vehiclesInMaintenance} in maintenance`, icon: Clock, tone: 'text-electric-600' },
    { label: 'Active Drivers', value: data.activeDrivers, sub: 'Employment active', icon: Users, tone: 'text-emerald-600' },
    { label: 'Total Shipments', value: data.totalShipments, sub: `${data.pendingShipments} pending`, icon: Package, tone: 'text-navy-900' },
    { label: 'Completed Deliveries', value: data.completedDeliveries, sub: `${data.delayedDeliveries} delayed`, icon: CheckCircle2, tone: 'text-emerald-600' },
    { label: 'Maintenance Alerts', value: data.maintenanceAlerts, sub: 'Due within 14–30 days', icon: AlertTriangle, tone: 'text-amber-600' },
    { label: 'Operational Costs', value: formatZAR(data.monthlyOperationalCosts), sub: 'Fuel, tolls & service', icon: Wallet, tone: 'text-slate-900' },
    { label: 'Delivered Revenue', value: formatZAR(data.deliveredRevenue), sub: 'Completed loads', icon: TrendingUp, tone: 'text-electric-600' },
  ];

  const fleetChart = [
    { name: 'Available', count: data.availableVehicles },
    { name: 'On Delivery', count: data.vehiclesOnDelivery },
    { name: 'Maintenance', count: data.vehiclesInMaintenance },
  ];

  const shipmentChart = [
    { name: 'Pending', count: data.pendingShipments },
    { name: 'Completed', count: data.completedDeliveries },
    { name: 'Delayed', count: data.delayedDeliveries },
  ];

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">Executive Dashboard</h1>
        <p className="text-sm text-slate-500">Live operational snapshot backed by PostgreSQL records.</p>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4">
        {kpis.map(({ label, value, sub, icon: Icon, tone }) => (
          <div key={label} className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm">
            <div className="flex items-center justify-between">
              <span className="text-xs font-semibold uppercase tracking-wide text-slate-500">{label}</span>
              <Icon className="w-4 h-4 text-slate-400" />
            </div>
            <p className={`mt-2 text-2xl font-bold tabular-nums ${tone}`}>{value}</p>
            <p className="mt-1 text-xs text-slate-500">{sub}</p>
          </div>
        ))}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm">
          <h2 className="text-sm font-semibold text-slate-900 mb-4">Fleet Utilisation Status</h2>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={fleetChart}>
                <CartesianGrid strokeDasharray="3 3" stroke="#E2E8F0" />
                <XAxis dataKey="name" tick={{ fontSize: 12 }} />
                <YAxis allowDecimals={false} tick={{ fontSize: 12 }} />
                <Tooltip />
                <Bar dataKey="count" fill="#2563EB" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm">
          <h2 className="text-sm font-semibold text-slate-900 mb-4">Shipment Performance</h2>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={shipmentChart}>
                <CartesianGrid strokeDasharray="3 3" stroke="#E2E8F0" />
                <XAxis dataKey="name" tick={{ fontSize: 12 }} />
                <YAxis allowDecimals={false} tick={{ fontSize: 12 }} />
                <Tooltip />
                <Bar dataKey="count" fill="#0B1629" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>
    </div>
  );
}
