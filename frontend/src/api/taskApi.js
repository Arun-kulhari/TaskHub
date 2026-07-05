import { TASK_SERVICE_URL } from './config';

export async function fetchTasks(assignedUserId) {
  const url = assignedUserId
    ? `${TASK_SERVICE_URL}/tasks?assignedUserId=${assignedUserId}`
    : `${TASK_SERVICE_URL}/tasks`;
  const res = await fetch(url);
  if (!res.ok) throw new Error('Failed to load tasks');
  return res.json();
}

export async function createTask(task) {
  const res = await fetch(`${TASK_SERVICE_URL}/tasks`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(task),
  });
  if (!res.ok) {
    const body = await res.json().catch(() => null);
    const message = body?.messages?.join(', ') || 'Failed to create task';
    throw new Error(message);
  }
  return res.json();
}

export async function updateTaskStatus(id, status) {
  const res = await fetch(`${TASK_SERVICE_URL}/tasks/${id}/status`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ status }),
  });
  if (!res.ok) throw new Error('Failed to update task status');
  return res.json();
}

export async function deleteTask(id) {
  const res = await fetch(`${TASK_SERVICE_URL}/tasks/${id}`, { method: 'DELETE' });
  if (!res.ok) throw new Error('Failed to delete task');
}
