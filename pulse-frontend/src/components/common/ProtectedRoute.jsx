import React from 'react';
import { Navigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

/**
 * Protege una ruta del frontend.
 * - Sin sesión: redirige a /login.
 * - Con adminOnly y rol distinto de ADMIN: redirige al inicio.
 * La protección real sigue estando en el backend (403 sin token o sin rol).
 */
export default function ProtectedRoute({ children, adminOnly = false }) {
  const { user, isAdmin } = useAuth();

  if (!user) {
    return <Navigate to="/login" replace />;
  }
  if (adminOnly && !isAdmin) {
    return <Navigate to="/" replace />;
  }
  return children;
}
