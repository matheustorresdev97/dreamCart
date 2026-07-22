import type { CSSProperties } from 'react'

export const colors = {
  bg: 'oklch(0.985 0.004 85)',
  text: 'oklch(0.18 0.015 85)',
  muted: 'oklch(0.52 0.02 85)',
  mutedText: 'oklch(0.32 0.012 90)',
  accent: 'oklch(0.64 0.16 55)',
  accentSoft: 'oklch(0.7 0.14 75)',
  accentText: 'oklch(0.18 0.03 55)',
  accentBadgeBg: 'oklch(0.95 0.03 55)',
  accentBadgeText: 'oklch(0.4 0.1 55)',
  navy: 'oklch(0.17 0.02 250)',
  navyMuted: 'oklch(0.26 0.015 250)',
  navyBorder: 'oklch(0.32 0.02 250)',
  navyBorderSoft: 'oklch(0.4 0.02 250)',
  navyLinkMuted: 'oklch(0.75 0.01 250)',
  border: 'oklch(0.91 0.008 85)',
  borderLight: 'oklch(0.95 0.005 85)',
  card: 'oklch(0.995 0.003 85)',
  imgPlaceholderA: 'oklch(0.93 0.01 85)',
  imgPlaceholderB: 'oklch(0.96 0.006 85)',
  success: 'oklch(0.45 0.12 152)',
  danger: 'oklch(0.55 0.18 25)',
  warn: 'oklch(0.6 0.14 80)',
  info: 'oklch(0.55 0.15 250)',
  modalOverlay: 'oklch(0.1 0.01 250 / 0.5)',
} as const

export const statusLabels: Record<string, string> = {
  PENDING: 'Pendente',
  PROCESSING: 'Processando',
  SHIPPED: 'Enviado',
  DELIVERED: 'Entregue',
  CANCELLED: 'Cancelado',
}

export const statusColors: Record<string, string> = {
  PENDING: colors.warn,
  PROCESSING: colors.info,
  SHIPPED: colors.accent,
  DELIVERED: colors.success,
  CANCELLED: colors.danger,
}

export function formatBRL(value: number): string {
  return value.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' })
}

export const formStyles = {
  input: {
    height: 'auto',
    padding: '11px 13px',
    border: `1px solid ${colors.border}`,
    borderRadius: 8,
    fontSize: 14,
  } satisfies CSSProperties,
  label: { fontSize: 12.5, fontWeight: 600 } satisfies CSSProperties,
  fieldError: { fontSize: 12, color: colors.danger } satisfies CSSProperties,
  primaryButton: {
    border: 'none',
    borderRadius: 8,
    background: colors.accent,
    color: colors.accentText,
    fontWeight: 800,
    fontSize: 14,
    cursor: 'pointer',
  } satisfies CSSProperties,
  secondaryButton: {
    border: `1px solid ${colors.border}`,
    background: 'none',
    borderRadius: 8,
    fontSize: 14,
    fontWeight: 500,
    color: colors.text,
    cursor: 'pointer',
  } satisfies CSSProperties,
}
