export interface StoredAuthTokens {
  accessToken: string;
  refreshToken: string;
  expiresAt: number;
  userId: string;
}

const STORAGE_KEY = "benji.auth.tokens";

const isBrowser = (): boolean => typeof window !== "undefined";

export function getStoredTokens(): StoredAuthTokens | null {
  if (!isBrowser()) {
    return null;
  }
  try {
    const raw = window.localStorage.getItem(STORAGE_KEY);
    if (!raw) {
      return null;
    }
    const parsed: unknown = JSON.parse(raw);
    if (!isValidTokens(parsed)) {
      return null;
    }
    return parsed;
  } catch {
    return null;
  }
}

export function setStoredTokens(tokens: StoredAuthTokens): void {
  if (!isBrowser()) {
    return;
  }
  try {
    window.localStorage.setItem(STORAGE_KEY, JSON.stringify(tokens));
  } catch {
    // Storage may be unavailable (private mode); auth state stays in memory.
  }
}

export function clearStoredTokens(): void {
  if (!isBrowser()) {
    return;
  }
  try {
    window.localStorage.removeItem(STORAGE_KEY);
  } catch {
    // Ignore storage failures on clear.
  }
}

function isValidTokens(value: unknown): value is StoredAuthTokens {
  if (typeof value !== "object" || value === null) {
    return false;
  }
  const candidate = value as Record<string, unknown>;
  return (
    typeof candidate.accessToken === "string" &&
    typeof candidate.refreshToken === "string" &&
    typeof candidate.userId === "string"
  );
}
