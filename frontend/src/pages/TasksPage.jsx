import { useEffect, useMemo, useState } from 'react';
import TaskList from '../components/TaskList';
import TaskForm from '../components/TaskForm';
import { fetchTasks, createTask, updateTaskStatus, deleteTask } from '../api/taskApi';
import { fetchUsers } from '../api/userApi';

export default function TasksPage() {
  const [tasks, setTasks] = useState([]);
  const [users, setUsers] = useState([]);
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  // id -> user lookup, built once per load so TaskList can show names
  // instead of raw ids without asking the backend for anything extra.
  const usersById = useMemo(
    () => Object.fromEntries(users.map((u) => [u.id, u])),
    [users]
  );

  const loadAll = async () => {
    try {
      setLoading(true);
      setError(null);
      const [taskData, userData] = await Promise.all([fetchTasks(), fetchUsers()]);
      setTasks(taskData);
      setUsers(userData);
    } catch (err) {
      setError('Could not reach one of the services. Make sure both User Service (8081) and Task Service (8082) are running.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadAll();
  }, []);

  const handleAddTask = async (task) => {
    await createTask(task);
    await loadAll();
  };

  const handleStatusChange = async (id, status) => {
    await updateTaskStatus(id, status);
    await loadAll();
  };

  const handleDelete = async (id) => {
    await deleteTask(id);
    await loadAll();
  };

  const visibleTasks = tasks.filter(
    (t) => statusFilter === 'ALL' || t.status === statusFilter
  );

  return (
    <div className="page">
      <h2>Tasks</h2>
      {loading && <p>Loading tasks...</p>}
      {error && <p className="error">{error}</p>}
      {!loading && !error && (
        <>
          <div className="filter-bar">
            <label>Filter by status: </label>
            <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
              <option value="ALL">All</option>
              <option value="TODO">TODO</option>
              <option value="IN_PROGRESS">IN_PROGRESS</option>
              <option value="DONE">DONE</option>
            </select>
          </div>
          <TaskList
            tasks={visibleTasks}
            usersById={usersById}
            onStatusChange={handleStatusChange}
            onDelete={handleDelete}
          />
        </>
      )}
      <h3>Add a task</h3>
      <TaskForm users={users} onSubmit={handleAddTask} />
    </div>
  );
}
