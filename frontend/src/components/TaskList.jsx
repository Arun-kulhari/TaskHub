const STATUSES = ['TODO', 'IN_PROGRESS', 'DONE'];

export default function TaskList({ tasks, usersById, onStatusChange, onDelete }) {
  if (tasks.length === 0) {
    return <p>No tasks match this filter.</p>;
  }

  return (
    <table className="table">
      <thead>
        <tr>
          <th>Title</th>
          <th>Description</th>
          <th>Assignee</th>
          <th>Status</th>
          <th></th>
        </tr>
      </thead>
      <tbody>
        {tasks.map((task) => (
          <tr key={task.id}>
            <td>{task.title}</td>
            <td>{task.description}</td>
            {/* Task Service only knows the user's id. We already fetched
                the full user list on this page, so we look the name up
                from that instead of asking the backend for it. */}
            <td>{usersById[task.assignedUserId]?.name ?? `User #${task.assignedUserId}`}</td>
            <td>
              <select
                value={task.status}
                onChange={(e) => onStatusChange(task.id, e.target.value)}
              >
                {STATUSES.map((s) => (
                  <option key={s} value={s}>{s}</option>
                ))}
              </select>
            </td>
            <td>
              <button onClick={() => onDelete(task.id)}>Delete</button>
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}
