import { CircleMarker, MapContainer, Polyline, TileLayer, Tooltip, useMap } from 'react-leaflet';
import { useEffect } from 'react';
import type { LatLngExpression } from 'leaflet';
import { latLngBounds } from 'leaflet';

export interface MapPoint {
  id: string;
  label: string;
  latitude: number;
  longitude: number;
  simulated?: boolean;
}

export function FleetMap({ points, route = [] }: { points: MapPoint[]; route?: [number, number][] }) {
  const positions = points.map((point) => [point.latitude, point.longitude] as LatLngExpression);
  const center: LatLngExpression = positions[0] ?? [-29.0, 24.0];
  const bounds = [...positions, ...route];
  return (
    <div className="h-[420px] overflow-hidden rounded-xl border border-slate-200 bg-slate-100">
      <MapContainer center={center} zoom={positions.length ? 6 : 5} scrollWheelZoom className="h-full w-full">
        <FitBounds bounds={bounds} />
        <TileLayer attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors' url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png" />
        {route.length > 1 && <Polyline positions={route} pathOptions={{ color: '#0ea5e9', weight: 5 }} />}
        {points.map((point) => <CircleMarker key={point.id} center={[point.latitude, point.longitude]} radius={9} pathOptions={{ color: point.simulated ? '#d97706' : '#0369a1', fillColor: point.simulated ? '#f59e0b' : '#0ea5e9', fillOpacity: 0.9 }}><Tooltip>{point.label}{point.simulated ? ' · simulated' : ''}</Tooltip></CircleMarker>)}
      </MapContainer>
    </div>
  );
}

function FitBounds({ bounds }: { bounds: LatLngExpression[] }) {
  const map = useMap();
  useEffect(() => {
    if (bounds.length > 1) map.fitBounds(latLngBounds(bounds), { padding: [28, 28] });
    else if (bounds.length === 1) map.setView(bounds[0], 12);
  }, [bounds, map]);
  return null;
}
