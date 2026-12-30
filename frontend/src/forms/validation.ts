// Mirrors the backend's request rules (com.gym.backend.auth.dto).
type Check = string | undefined;

export function checkFullName(value: string): Check {
  if (!value.trim()) return 'Enter your full name.';
  if (value.trim().length > 150) return 'Shorten your name to 150 characters or fewer.';
}

export function checkEmail(value: string): Check {
  const email = value.trim();
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) return 'Enter an email address like name@example.com.';
  if (email.length > 254) return 'Use an email address of 254 characters or fewer.';
}

export function checkPhone(value: string): Check {
  if (!value.trim()) return 'Enter your phone number.';
  if (value.trim().length > 30) return 'Shorten the phone number to 30 characters or fewer.';
}

export function checkCurrentPassword(value: string): Check {
  if (!value) return 'Enter your password.';
}

export function checkNewPassword(value: string): Check {
  if (value.length < 8) return 'Use at least 8 characters.';
  if (/^\s|\s$/.test(value)) return 'Remove the space at the start or end.';
  // BCrypt accepts at most 72 bytes, and some characters take more than one.
  if (new TextEncoder().encode(value).length > 72) return 'Use a shorter password (72 bytes at most).';
}
