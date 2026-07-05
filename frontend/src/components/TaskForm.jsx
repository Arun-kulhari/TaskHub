import { useState } from 'react';

export default function TaskForm({ users, onSubmit }) {
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [assignedUserId, setAssignedUserId] = useState('');
  const [error, setError] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    setSubmitting(true);
    try {
      await onSubmit({
        title,
        description,
        assignedUserId: Number(assignedUserId),
      });
      setTitle('');
      setDescription('');
      setAssignedUserId('');
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <form onSubmit={handleSubmit} className="form">
      <input
        type="text"
        placeholder="Title"
        value={title}
        onChange={(e) => setTitle(e.target.value)}
        required
      />
      <input
        type="text"
        placeholder="Description"
        value={description}
        onChange={(e) => setDescription(e.target.value)}
      />
      <select
        value={assignedUserId}
        onChange={(e) => setAssignedUserId(e.target.value)}
        required
      >
        <option value="" disabled>Assign to...</option>
        {users.map((user) => (
          <option key={user.id} value={user.id}>{user.name}</option>
        ))}
      </select>
      <button type="submit" disabled={submitting || users.length === 0}>
        {submitting ? 'Adding...' : 'Add Task'}
      </button>
      {users.length === 0 && <p className="error">Add a user first before assigning tasks.</p>}
      {error && <p className="error">{error}</p>}
    </form>
  );
}
