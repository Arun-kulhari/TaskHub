import { useEffect, useState } from 'react';
import UserList from '../components/UserList';
import UserForm from '../components/UserForm';
import { fetchUsers, createUser, deleteUser } from '../api/userApi';

export default function UsersPage() {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const loadUsers = async () => {
    try {
      setLoading(true);
      setError(null);
      const data = await fetchUsers();
      setUsers(data);
    } catch (err) {
      // Simulated microservice-failure handling: if User Service is down,
      // say so clearly instead of leaving a blank page.
      setError('Could not reach the User Service. Is it running on port 8081?');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadUsers();
  }, []);

  const handleAddUser = async (user) => {
    await createUser(user);
    await loadUsers();
  };

  const handleDeleteUser = async (id) => {
    await deleteUser(id);
    await loadUsers();
  };

  return (
    <div className="page">
      <h2>Users</h2>
      {loading && <p>Loading users...</p>}
      {error && <p className="error">{error}</p>}
      {!loading && !error && <UserList users={users} onDelete={handleDeleteUser} />}
      <h3>Add a user</h3>
      <UserForm onSubmit={handleAddUser} />
    </div>
  );
}
