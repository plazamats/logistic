export function LogistiqLogo({ light = false }: { light?: boolean }) {
  return (
    <div className="flex items-center gap-2.5">
      <svg width="32" height="32" viewBox="0 0 36 36" fill="none" aria-label="LOGISTIQ logo">
        <rect width="36" height="36" rx="9" fill={light ? '#2563EB' : '#0B1629'} />
        <path d="M9 23L18 9L27 23H22L18 16.5L14 23H9Z" fill="white" />
        <circle cx="18" cy="25.5" r="2.5" fill={light ? '#DBEAFE' : '#3B82F6'} />
      </svg>
      <span className={`text-lg font-bold tracking-tight ${light ? 'text-white' : 'text-navy-900'}`}>
        LOGIST<span className="text-electric-500">IQ</span>
      </span>
    </div>
  );
}
