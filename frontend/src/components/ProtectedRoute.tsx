import React from 'react';
import { Navigate } from 'react-router-dom';
import { useSelector } from 'react-redux';
import { RootState } from '../store';

interface Props {
  children: React.ReactNode;
  requireRole?: 'ADMIN' | 'CUSTOMER';
}

const ProtectedRoute: React.FC<Props> = ({ children, requireRole }) => {
  const { isAuthenticated, currentUser } = useSelector((state: RootState) => state.auth);
  if (!isAuthenticated) return <Navigate to="/login" replace />;
  if (requireRole && currentUser?.role !== requireRole && currentUser?.role !== 'ADMIN') {
    return <Navigate to="/" replace />;
  }
  return <>{children}</>;
};

export default ProtectedRoute;
