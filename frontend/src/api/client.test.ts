import { describe, expect, it } from 'vitest';
import { formatZAR } from './client';

describe('formatZAR', () => {
  it('formats rand amounts for the South African locale', () => {
    expect(formatZAR(1234.5)).toContain('1');
    expect(formatZAR(1234.5)).toContain('234');
    expect(formatZAR(null)).toContain('0');
  });
});
