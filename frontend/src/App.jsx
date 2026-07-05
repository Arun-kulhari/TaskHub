import { useState } from 'react';
import UsersPage from './pages/UsersPage';
import TasksPage from './pages/TasksPage';

export default function App() {
  const [tab, setTab] = useState('users');

  return (
    <div className="app">
      <h1>TaskHub</h1>
      <nav className="tabs">
        <button
          className={tab === 'users' ? 'active' : ''}
          onClick={() => setTab('users')}
        >
          Users
        </button>
        <button
          className={tab === 'tasks' ? 'active' : ''}
          onClick={() => setTab('tasks')}
        >
          Tasks
        </button>
      </nav>
      {tab === 'users' ? <UsersPage /> : <TasksPage />}
    </div>
  );
}
