import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Link, useNavigate } from 'react-router-dom';
import { useState } from 'react';
import { useAuth } from '../../context/AuthContext';
import { LogistiqLogo } from '../../components/common/LogistiqLogo';

const schema = z.object({
  organisationName: z.string().min(2, 'Organisation name is required'),
  firstName: z.string().min(2, 'First name is required'),
  lastName: z.string().min(2, 'Last name is required'),
  email: z.string().email('Enter a valid email'),
  phone: z.string().optional(),
  city: z.string().optional(),
  province: z.string().optional(),
  password: z.string().min(8, 'Password must be at least 8 characters'),
});

type FormValues = z.infer<typeof schema>;

export function RegisterPage() {
  const { register: registerAccount } = useAuth();
  const navigate = useNavigate();
  const [error, setError] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({ resolver: zodResolver(schema) });

  const onSubmit = async (values: FormValues) => {
    setError(null);
    try {
      await registerAccount(values as unknown as Record<string, string>);
      navigate('/dashboard');
    } catch (err: unknown) {
      const msg = (err as { response?: { data?: { message?: string } } })?.response?.data?.message;
      setError(msg || 'Registration failed.');
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-navy-950 p-4">
      <div className="w-full max-w-lg bg-white rounded-2xl shadow-xl p-8">
        <LogistiqLogo />
        <h1 className="mt-6 text-2xl font-bold text-slate-900">Create your organisation</h1>
        <p className="mt-1 text-sm text-slate-500">Set up your isolated logistics workspace in seconds.</p>

        {error && (
          <div className="mt-4 p-3 rounded-lg bg-red-50 border border-red-200 text-sm text-red-700">{error}</div>
        )}

        <form onSubmit={handleSubmit(onSubmit)} className="mt-6 grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div className="sm:col-span-2">
            <label className="block text-sm font-medium text-slate-700 mb-1">Company name</label>
            <input {...register('organisationName')} className="w-full px-3.5 py-2 rounded-lg border border-slate-300 text-sm" />
            {errors.organisationName && <p className="mt-1 text-xs text-red-600">{errors.organisationName.message}</p>}
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">First name</label>
            <input {...register('firstName')} className="w-full px-3.5 py-2 rounded-lg border border-slate-300 text-sm" />
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Last name</label>
            <input {...register('lastName')} className="w-full px-3.5 py-2 rounded-lg border border-slate-300 text-sm" />
          </div>
          <div className="sm:col-span-2">
            <label className="block text-sm font-medium text-slate-700 mb-1">Work email</label>
            <input type="email" {...register('email')} className="w-full px-3.5 py-2 rounded-lg border border-slate-300 text-sm" />
            {errors.email && <p className="mt-1 text-xs text-red-600">{errors.email.message}</p>}
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">City</label>
            <input {...register('city')} placeholder="Pretoria" className="w-full px-3.5 py-2 rounded-lg border border-slate-300 text-sm" />
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Province</label>
            <input {...register('province')} placeholder="Gauteng" className="w-full px-3.5 py-2 rounded-lg border border-slate-300 text-sm" />
          </div>
          <div className="sm:col-span-2">
            <label className="block text-sm font-medium text-slate-700 mb-1">Password</label>
            <input type="password" {...register('password')} className="w-full px-3.5 py-2 rounded-lg border border-slate-300 text-sm" />
            {errors.password && <p className="mt-1 text-xs text-red-600">{errors.password.message}</p>}
          </div>
          <div className="sm:col-span-2 pt-2">
            <button
              type="submit"
              disabled={isSubmitting}
              className="w-full py-2.5 rounded-lg bg-electric-500 hover:bg-electric-600 text-white font-semibold text-sm transition-colors disabled:opacity-60"
            >
              {isSubmitting ? 'Creating workspace...' : 'Create workspace'}
            </button>
          </div>
        </form>

        <p className="mt-6 text-center text-sm text-slate-500">
          Already have an account?{' '}
          <Link to="/login" className="text-electric-600 font-medium hover:underline">
            Sign in
          </Link>
        </p>
      </div>
    </div>
  );
}
