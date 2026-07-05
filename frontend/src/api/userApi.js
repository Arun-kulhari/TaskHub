import { USER_SERVICE_URL } from './config';

export async function fetchUsers() {
  const res = await fetch(`${USER_SERVICE_URL}/users`);
  if (!res.ok) throw new Error('Failed to load users');
  return res.json();
}

export async function createUser(user) {
  const res = await fetch(`${USER_SERVICE_URL}/users`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(user),
  });
  if (!res.ok) {
    const body = await res.json().catch(() => null);
    const message = body?.messages?.join(', ') || 'Failed to create user';
    throw new Error(message);
  }
  return res.json();
}

export async function deleteUser(id) {
  const res = await fetch(`${USER_SERVICE_URL}/users/${id}`, { method: 'DELETE' });
  if (!res.ok) throw new Error('Failed to delete user');
}
