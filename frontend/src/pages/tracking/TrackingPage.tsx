import { useState } from 'react';
import { api } from '../../api/client';
import { MapPin, Radio } from 'lucide-react';
import { FleetMap } from '../../components/common/FleetMap';

interface TrackingResult {
  trackingNumber: string;
  status: string;
  pickupAddress: string;
  deliveryAddress: string;
  latestLocation?: {
    latitude: number;
    longitude: number;
    speedKmh: number;
    simulated: boolean;
    recordedAt: string;
  };
}

export function TrackingPage() {
  const [trackingNo, setTrackingNo] = useState('LGQ-2026-104821');
  const [result, setResult] = useState<TrackingResult | null>(null);
  const [error, setError] = useState<string | null>(null);

  const lookup = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    try {
      const { data } = await api.get<TrackingResult>(`/tracking/${trackingNo.trim()}`);
      setResult(data);
    } catch {
      setResult(null);
      setError('Shipment tracking number not found.');
    }
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">Live Vehicle Tracking</h1>
        <p className="text-sm text-slate-500">WebSocket-backed telemetry along South African N1 corridors.</p>
      </div>

      <form onSubmit={lookup} className="flex gap-3 max-w-lg">
        <input
          value={trackingNo}
          onChange={(e) => setTrackingNo(e.target.value)}
          placeholder="Enter tracking number (e.g. LGQ-2026-104821)"
          className="flex-1 px-3.5 py-2.5 border border-slate-300 rounded-lg text-sm bg-white"
        />
        <button type="submit" className="px-5 py-2.5 rounded-lg bg-navy-900 text-white text-sm font-semibold">
          Track
        </button>
      </form>

      {error && <div className="p-3 rounded-lg bg-red-50 border border-red-200 text-sm text-red-700">{error}</div>}

      {result && (
        <div className="bg-white rounded-xl border border-slate-200 p-6 shadow-sm space-y-4">
          <div className="flex items-center justify-between flex-wrap gap-2">
            <h2 className="text-lg font-bold text-navy-900">{result.trackingNumber}</h2>
            <span className="px-3 py-1 rounded-full text-xs font-semibold bg-blue-50 text-blue-700 border border-blue-200">
              {result.status}
            </span>
          </div>
          <div className="text-sm text-slate-600 flex items-center gap-2">
            <MapPin className="w-4 h-4 text-electric-500" />
            <span>{result.pickupAddress} &rarr; {result.deliveryAddress}</span>
          </div>
          {result.latestLocation ? (
            <>
            <FleetMap points={[{ id: result.trackingNumber, label: result.trackingNumber, latitude: result.latestLocation.latitude, longitude: result.latestLocation.longitude, simulated: result.latestLocation.simulated }]} />
            <div className="p-4 rounded-lg bg-slate-50 border border-slate-200 text-sm space-y-1">
              <div className="flex items-center gap-2 font-semibold text-slate-900">
                <Radio className="w-4 h-4 text-emerald-500" />
                {result.latestLocation.simulated ? 'SIMULATED GPS TELEMETRY (DEV MODE)' : 'LIVE HARDWARE GPS'}
              </div>
              <p className="tabular-nums text-slate-600">
                Coords: {result.latestLocation.latitude.toFixed(4)}, {result.latestLocation.longitude.toFixed(4)} &middot; Speed: {result.latestLocation.speedKmh} km/h
              </p>
              <p className="text-xs text-slate-400">Updated: {new Date(result.latestLocation.recordedAt).toLocaleString()}</p>
            </div>
            </>
          ) : (
            <p className="text-sm text-slate-500">No telemetry points recorded yet for this shipment.</p>
          )}
        </div>
      )}
    </div>
  );
}
