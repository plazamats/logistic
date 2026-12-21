import { Link } from 'react-router-dom';
import { ArrowRight, ShieldCheck, Truck, MapPin, BarChart3 } from 'lucide-react';
import { LogistiqLogo } from '../../components/common/LogistiqLogo';

export function LandingPage() {
  return (
    <div className="min-h-screen bg-navy-950 text-white">
      <header className="max-w-7xl mx-auto px-6 py-5 flex items-center justify-between">
        <LogistiqLogo light />
        <div className="flex items-center gap-4">
          <Link to="/login" className="text-sm font-medium text-slate-300 hover:text-white">
            Sign in
          </Link>
          <Link
            to="/register"
            className="text-sm font-semibold px-4 py-2 rounded-lg bg-electric-500 hover:bg-electric-600 transition-colors"
          >
            Get started
          </Link>
        </div>
      </header>

      <main className="max-w-7xl mx-auto px-6 pt-20 pb-28">
        <div className="max-w-3xl">
          <span className="inline-flex items-center gap-2 text-xs font-semibold uppercase tracking-widest text-electric-400 mb-6">
            Enterprise Fleet &amp; Logistics OS
          </span>
          <h1 className="text-4xl sm:text-5xl font-bold tracking-tight leading-tight text-white">
            Precision dispatch, live tracking, and fleet control built for modern operators.
          </h1>
          <p className="mt-6 text-lg text-slate-300 leading-relaxed max-w-2xl">
            Manage vehicles, drivers, shipments, conflict-free dispatch, maintenance alerts, and ZAR operational costs inside one secure multi-tenant platform.
          </p>
          <div className="mt-10 flex flex-wrap gap-4">
            <Link
              to="/register"
              className="inline-flex items-center gap-2 px-6 py-3 rounded-lg bg-electric-500 hover:bg-electric-600 font-semibold text-sm transition-colors"
            >
              Launch your workspace
              <ArrowRight className="w-4 h-4" />
            </Link>
            <Link
              to="/login"
              className="inline-flex items-center px-6 py-3 rounded-lg border border-navy-700 hover:bg-navy-900 font-semibold text-sm text-slate-200 transition-colors"
            >
              Open operator console
            </Link>
          </div>
        </div>

        <div className="mt-20 grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
          {[
            { icon: Truck, title: 'Fleet & Maintenance', desc: 'Track vehicles, mileage, licence/insurance expiries and scheduled servicing.' },
            { icon: ShieldCheck, title: 'Conflict-Free Dispatch', desc: 'Database-locked assignments prevent overlapping drivers or unavailable trucks.' },
            { icon: MapPin, title: 'Live Telemetry', desc: 'WebSocket updates with clearly labelled N1 corridor GPS simulation mode.' },
            { icon: BarChart3, title: 'ZAR Cost Analytics', desc: 'BigDecimal-accurate fuel, tolls, maintenance, and CSV export reporting.' },
          ].map(({ icon: Icon, title, desc }) => (
            <div key={title} className="p-6 rounded-xl bg-navy-900 border border-navy-800">
              <Icon className="w-6 h-6 text-electric-400 mb-4" />
              <h3 className="font-semibold text-white">{title}</h3>
              <p className="mt-2 text-sm text-slate-400 leading-relaxed">{desc}</p>
            </div>
          ))}
        </div>
      </main>
    </div>
  );
}
