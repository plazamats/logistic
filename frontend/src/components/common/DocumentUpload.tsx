import { useEffect, useState } from 'react';
import { api } from '../../api/client';

type DocumentInfo = { id: string; originalName: string; size: number; createdAt: string };
export function DocumentUpload({ entityId, entityType }: { entityId: string; entityType: 'vehicle' | 'expense' | 'shipment' }) {
  const [message, setMessage] = useState(''); const [busy, setBusy] = useState(false); const [files, setFiles] = useState<DocumentInfo[]>([]);
  const refresh = async () => { try { setFiles((await api.get<DocumentInfo[]>('/documents', { params: { entityId, entityType } })).data); } catch { setFiles([]); } };
  useEffect(() => { void refresh(); }, [entityId, entityType]);
  const upload = async (file?: File) => {
    if (!file) return; setBusy(true); setMessage('');
    const body = new FormData(); body.append('file', file); body.append('entityId', entityId); body.append('entityType', entityType);
    try { await api.post('/documents', body); setMessage('File uploaded successfully.'); await refresh(); } catch { setMessage('Upload failed. Use a PDF or image up to 10 MB.'); } finally { setBusy(false); }
  };
  const download = async (file: DocumentInfo) => { const response = await api.get(`/documents/${file.id}/download`, { responseType: 'blob' }); const url = URL.createObjectURL(response.data); const link = document.createElement('a'); link.href = url; link.download = file.originalName; link.click(); URL.revokeObjectURL(url); };
  return <div className="space-y-2"><div className="flex flex-wrap items-center gap-3"><label className="cursor-pointer rounded-lg border border-slate-300 px-3 py-2 text-sm font-medium hover:bg-slate-50">{busy ? 'Uploading…' : 'Attach file'}<input hidden type="file" accept="application/pdf,image/jpeg,image/png,image/webp" disabled={busy} onChange={e => { void upload(e.target.files?.[0]); e.currentTarget.value = ''; }} /></label>{message && <span role="status" className="text-xs text-slate-500">{message}</span>}</div>{files.map(file => <button key={file.id} onClick={() => void download(file)} className="block max-w-64 truncate text-left text-xs text-sky-700 hover:underline" title={`Download ${file.originalName}`}>{file.originalName} · {(file.size / 1024).toFixed(0)} KB</button>)}</div>;
}
