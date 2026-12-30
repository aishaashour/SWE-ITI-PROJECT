import { expect, test } from 'vitest';
import { checkEmail, checkNewPassword } from './validation';

test.each([
  ['1234567', /8 characters/],
  [' password', /space/],
  ['password ', /space/],
  ['a'.repeat(73), /shorter/],
  ['é'.repeat(37), /shorter/], // 37 characters, 74 bytes
])('rejects the password %j', (value, message) => {
  expect(checkNewPassword(value)).toMatch(message);
});

test.each(['12345678', 'pass word', 'a'.repeat(72)])('accepts the password %j', (value) => {
  expect(checkNewPassword(value)).toBeUndefined();
});

test('checks email shape', () => {
  expect(checkEmail(' dev@gym.local ')).toBeUndefined();
  expect(checkEmail('dev@')).toBeDefined();
  expect(checkEmail('')).toBeDefined();
});
