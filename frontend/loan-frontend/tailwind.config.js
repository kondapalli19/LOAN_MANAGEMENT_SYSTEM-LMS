// tailwind.config.js
/** @type {import('tailwindcss').Config} */
module.exports = {
  // Enable class-based dark mode (toggle via .dark on <html>)
  darkMode: 'class',

  content: [
    './src/**/*.{html,ts,tsx}',
  ],

  theme: {
    extend: {
      fontFamily: {
        sans: ['DM Sans', 'system-ui', '-apple-system', 'sans-serif'],
        mono: ['DM Mono', 'Fira Code', 'monospace'],
      },

      colors: {
        // Primary blue — institutional
        primary: {
          50:  '#eff6ff',
          100: '#dbeafe',
          200: '#bfdbfe',
          300: '#93c5fd',
          400: '#60a5fa',
          500: '#3b82f6',
          600: '#2563eb',
          700: '#1d4ed8',
          800: '#1e40af',
          900: '#1e3a8a',
        },

        // Design system surface tokens (maps to CSS vars at runtime)
        surface: {
          base:   'var(--color-surface-base)',
          card:   'var(--color-surface-card)',
          raised: 'var(--color-surface-raised)',
          subtle: 'var(--color-surface-subtle)',
          hover:  'var(--color-surface-hover)',
        },

        border: {
          subtle:  'var(--color-border-subtle)',
          default: 'var(--color-border-default)',
          strong:  'var(--color-border-strong)',
        },

        text: {
          primary:   'var(--color-text-primary)',
          secondary: 'var(--color-text-secondary)',
          tertiary:  'var(--color-text-tertiary)',
          inverse:   'var(--color-text-inverse)',
        },

        status: {
          'success-bg':   'var(--color-status-success-bg)',
          'success-text': 'var(--color-status-success-text)',
          'success-dot':  'var(--color-status-success-dot)',
          'warning-bg':   'var(--color-status-warning-bg)',
          'warning-text': 'var(--color-status-warning-text)',
          'warning-dot':  'var(--color-status-warning-dot)',
          'danger-bg':    'var(--color-status-danger-bg)',
          'danger-text':  'var(--color-status-danger-text)',
          'danger-dot':   'var(--color-status-danger-dot)',
        },
      },

      borderRadius: {
        sm:   'var(--radius-sm)',
        md:   'var(--radius-md)',
        lg:   'var(--radius-lg)',
        xl:   'var(--radius-xl)',
        full: 'var(--radius-full)',
        DEFAULT: 'var(--radius-md)',
      },

      boxShadow: {
        card:   'var(--shadow-card)',
        raised: 'var(--shadow-raised)',
        modal:  'var(--shadow-modal)',
      },

      fontSize: {
        '2xs': ['0.6875rem', { lineHeight: '1rem' }],
        xs:    ['0.75rem',   { lineHeight: '1.125rem' }],
        sm:    ['0.8125rem', { lineHeight: '1.25rem' }],
        base:  ['0.9375rem', { lineHeight: '1.5rem' }],
        lg:    ['1.0625rem', { lineHeight: '1.625rem' }],
        xl:    ['1.1875rem', { lineHeight: '1.75rem' }],
        '2xl': ['1.375rem',  { lineHeight: '1.875rem' }],
        '3xl': ['1.75rem',   { lineHeight: '2.125rem' }],
      },

      spacing: {
        4.5: '1.125rem',
        5.5: '1.375rem',
        6.5: '1.625rem',
        13:  '3.25rem',
        15:  '3.75rem',
        18:  '4.5rem',
      },

      transitionDuration: {
        DEFAULT: '150ms',
        fast: '100ms',
        slow: '300ms',
      },

      keyframes: {
        fadeIn: {
          from: { opacity: '0', transform: 'translateY(4px)' },
          to:   { opacity: '1', transform: 'translateY(0)' },
        },
        slideUp: {
          from: { opacity: '0', transform: 'translateY(12px)' },
          to:   { opacity: '1', transform: 'translateY(0)' },
        },
        shimmer: {
          '0%':   { backgroundPosition: '200% 0' },
          '100%': { backgroundPosition: '-200% 0' },
        },
      },

      animation: {
        'fade-in':  'fadeIn 0.25s ease forwards',
        'slide-up': 'slideUp 0.3s cubic-bezier(0.16, 1, 0.3, 1) forwards',
        shimmer:    'shimmer 1.5s infinite',
      },
    },
  },

  plugins: [],
};
