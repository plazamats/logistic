import axios from 'axios';

const baseURL = import.meta.env.VITE_API_BASE_URL || '/api/v1';

export const api = axios.create({
  baseURL,
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('logistiq_access_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (res) => res,
  async (error) => {
    const original = error.config;
    if (error.response?.status === 401 && !original._retry && !original.url?.includes('/auth/')) {
      original._retry = true;
      const refreshToken = localStorage.getItem('logistiq_refresh_token');
      if (refreshToken) {
        try {
          const { data } = await axios.post(`${baseURL}/auth/refresh`, { refreshToken });
          localStorage.setItem('logistiq_access_token', data.accessToken);
          localStorage.setItem('logistiq_refresh_token', data.refreshToken);
          localStorage.setItem('logistiq_user', JSON.stringify(data.user));
          original.headers.Authorization = `Bearer ${data.accessToken}`;
          return api(original);
        } catch {
          localStorage.removeItem('logistiq_access_token');
          localStorage.removeItem('logistiq_refresh_token');
          localStorage.removeItem('logistiq_user');
          window.location.href = '/login';
        }
      }
    }
    return Promise.reject(error);
  }
);

export const formatZAR = (amount: number | undefined | null) =>
  new Intl.NumberFormat('en-ZA', { style: 'currency', currency: 'ZAR' }).format(Number(amount || 0));
