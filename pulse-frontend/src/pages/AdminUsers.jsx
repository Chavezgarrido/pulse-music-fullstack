import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { apiFetch } from '../services/api';

export default function AdminUsers() {
  const [users, setUsers] = useState([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    apiFetch('/admin/users')
      .then((data) => setUsers(data || []))
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, []);

  return (
    <>
      <div className="d-flex align-items-center justify-content-between mb-4">
        <h4 className="text-white fw-bold mb-0">Administración de usuarios</h4>
        <Link to="/" className="btn btn-outline-secondary text-white rounded-0 px-3 btn-sm">
          <i className="bi bi-arrow-left me-1"></i> Volver al Inicio
        </Link>
      </div>

      {error && (
        <div className="alert alert-danger rounded-0 py-2 small" role="alert">
          {error}
        </div>
      )}

      <section className="table-responsive">
        <table className="table table-dark table-hover align-middle mb-0">
          <caption className="text-muted-pulse extra-small">
            {loading ? 'Cargando usuarios...' : `${users.length} usuarios registrados`}
          </caption>
          <thead>
            <tr>
              <th scope="col">ID</th>
              <th scope="col">Nombre</th>
              <th scope="col">Correo</th>
              <th scope="col">Rol</th>
            </tr>
          </thead>
          <tbody>
            {users.map((u) => (
              <tr key={u.id}>
                <td>{u.id}</td>
                <td>{u.name}</td>
                <td>{u.email}</td>
                <td>
                  <span className={`badge rounded-0 ${u.role === 'ADMIN' ? 'bg-warning text-dark' : 'bg-secondary'}`}>
                    {u.role}
                  </span>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>
    </>
  );
}
