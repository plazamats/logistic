import { useState } from 'react';
import { MapPin, Route } from 'lucide-react';
import { FleetMap } from '../../components/common/FleetMap';

interface GeoResult { lat: string; lon: string; display_name: string }
interface OsrmResult { routes: { distance: number; duration: number; geometry: { coordinates: [number, number][] } }[] }
const osrmBase = import.meta.env.VITE_OSRM_BASE_URL || 'https://router.project-osrm.org';

export function RoutePlanningPage() {
  const [origin, setOrigin] = useState('Cape Town, South Africa');
  const [destination, setDestination] = useState('Johannesburg, South Africa');
  const [points, setPoints] = useState<{ id: string; label: string; latitude: number; longitude: number }[]>([]);
  const [route, setRoute] = useState<[number, number][]>([]);
  const [summary, setSummary] = useState<{ km: number; hours: number } | null>(null);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const plan = async (event: React.FormEvent) => {
    event.preventDefault(); setBusy(true); setError(''); setSummary(null);
    try {
      const geocode = async (query: string) => {
        const response = await fetch(`https://nominatim.openstreetmap.org/search?format=jsonv2&limit=1&q=${encodeURIComponent(query)}`);
        if (!response.ok) throw new Error('Location lookup is temporarily unavailable.');
        const results = await response.json() as GeoResult[];
        if (!results[0]) throw new Error(`Could not find ${query}. Try a more specific address.`);
        return results[0];
      };
      const [from, to] = await Promise.all([geocode(origin), geocode(destination)]);
      const response = await fetch(`${osrmBase}/route/v1/driving/${from.lon},${from.lat};${to.lon},${to.lat}?overview=full&geometries=geojson`);
      if (!response.ok) throw new Error('Route service is temporarily unavailable.');
      const data = await response.json() as OsrmResult;
      const planned = data.routes?.[0];
      if (!planned) throw new Error('No driving route was found for these locations.');
      setPoints([{ id: 'origin', label: from.display_name, latitude: Number(from.lat), longitude: Number(from.lon) }, { id: 'destination', label: to.display_name, latitude: Number(to.lat), longitude: Number(to.lon) }]);
      setRoute(planned.geometry.coordinates.map(([longitude, latitude]) => [latitude, longitude]));
      setSummary({ km: planned.distance / 1000, hours: planned.duration / 3600 });
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : 'Unable to plan this route.');
      setRoute([]); setPoints([]);
    } finally { setBusy(false); }
  };

  return <div className="space-y-6">
    <div><h1 className="text-2xl font-bold text-slate-900">Route Planning</h1><p className="text-sm text-slate-500">Preview a road route using OpenStreetMap and OSRM.</p></div>
    <form onSubmit={plan} className="grid gap-3 rounded-xl border border-slate-200 bg-white p-5 shadow-sm md:grid-cols-[1fr_1fr_auto]">
      <label className="text-xs font-semibold text-slate-600">From<input required value={origin} onChange={(e) => setOrigin(e.target.value)} className="mt-1 block w-full rounded-lg border border-slate-300 px-3 py-2.5 text-sm font-normal" /></label>
      <label className="text-xs font-semibold text-slate-600">To<input required value={destination} onChange={(e) => setDestination(e.target.value)} className="mt-1 block w-full rounded-lg border border-slate-300 px-3 py-2.5 text-sm font-normal" /></label>
      <button disabled={busy} className="mt-auto inline-flex h-11 items-center justify-center gap-2 rounded-lg bg-navy-900 px-5 text-sm font-semibold text-white disabled:opacity-60"><Route size={16} />{busy ? 'Planning…' : 'Plan route'}</button>
    </form>
    {error && <p role="alert" className="rounded-lg border border-red-200 bg-red-50 p-3 text-sm text-red-700">{error}</p>}
    {summary && <div className="flex flex-wrap items-center gap-x-8 gap-y-2 rounded-xl border border-sky-200 bg-sky-50 p-4 text-sm"><span className="inline-flex items-center gap-2 font-semibold text-sky-900"><MapPin size={16} />{summary.km.toFixed(0)} km</span><span className="text-slate-600">Estimated driving time: {Math.floor(summary.hours)} h {Math.round((summary.hours % 1) * 60)} min</span></div>}
    <FleetMap points={points} route={route} />
    <p className="text-xs text-slate-400">Route estimates are supplied by the configured OSRM service. Confirm road conditions and restrictions before dispatch.</p>
  </div>;
}
