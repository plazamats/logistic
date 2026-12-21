/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  theme: {
    extend: {
      colors: {
        navy: {
          950: '#070E1B',
          900: '#0B1629',
          800: '#11223D',
          700: '#1A3154',
        },
        electric: {
          500: '#2563EB',
          400: '#3B82F6',
          600: '#1D4ED8',
        },
      },
      fontFamily: {
        sans: ['Inter', 'system-ui', '-apple-system', 'sans-serif'],
      },
    },
  },
  plugins: [],
};
