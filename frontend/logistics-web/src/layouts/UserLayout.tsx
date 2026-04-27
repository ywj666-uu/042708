import React from 'react';
import { Outlet, Navigate } from 'react-router-dom';
import { useUserStore } from '../store/userStore';

const UserLayout: React.FC = () => {
  const { token } = useUserStore();

  if (token) {
    return <Navigate to="/dashboard" replace />;
  }

  return <Outlet />;
};

export default UserLayout;
