import { useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { api } from '../../api/client';
import { LogistiqLogo } from '../../components/common/LogistiqLogo';

export function ForgotPasswordPage() {
  const [email, setEmail] = useState(''); const [sent, setSent] = useState(false); const [error, setError] = useState('');
  const submit = async (e: React.FormEvent) => { e.preventDefault(); setError(''); try { await api.post('/auth/forgot-password', { email }); setSent(true); } catch { setError('Unable to request a reset right now. Please try again.'); } };
  return <AuthShell title="Reset your password">{sent ? <p className="text-sm text-slate-600">If an account exists for that email, reset instructions have been sent.</p> : <form onSubmit={submit} className="space-y-4"><label className="block text-sm">Email address<input required type="email" value={email} onChange={e => setEmail(e.target.value)} className="mt-1 w-full rounded-lg border p-3" /></label>{error && <p className="text-sm text-red-600">{error}</p>}<button className="w-full rounded-lg bg-navy-900 p-3 font-semibold text-white">Send reset link</button></form>}<Link className="mt-6 block text-center text-sm text-electric-600" to="/login">Back to sign in</Link></AuthShell>;
}
export function ResetPasswordPage() {
  const [params] = useSearchParams(); const [password, setPassword] = useState(''); const [done, setDone] = useState(false); const [error, setError] = useState('');
  const submit = async (e: React.FormEvent) => { e.preventDefault(); setError(''); try { await api.post('/auth/reset-password', { token: params.get('token'), newPassword: password }); setDone(true); } catch (err: any) { setError(err?.response?.data?.message || 'This reset link is invalid or expired.'); } };
  return <AuthShell title="Choose a new password">{done ? <p className="text-sm text-slate-600">Password updated. You can now sign in.</p> : <form onSubmit={submit} className="space-y-4"><label className="block text-sm">New password<input required minLength={8} type="password" value={password} onChange={e => setPassword(e.target.value)} className="mt-1 w-full rounded-lg border p-3" /></label>{error && <p className="text-sm text-red-600">{error}</p>}<button className="w-full rounded-lg bg-navy-900 p-3 font-semibold text-white">Update password</button></form>}<Link className="mt-6 block text-center text-sm text-electric-600" to="/login">Back to sign in</Link></AuthShell>;
}
function AuthShell({ title, children }: { title: string; children: React.ReactNode }) { return <div className="min-h-screen flex items-center justify-center bg-navy-950 p-4"><div className="w-full max-w-md rounded-2xl bg-white p-8 shadow-xl"><LogistiqLogo /><h1 className="mb-6 mt-6 text-2xl font-bold">{title}</h1>{children}</div></div>; }
