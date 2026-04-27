import React, { useEffect } from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { useUserStore } from './store/userStore';
import BasicLayout from './layouts/BasicLayout';
import UserLayout from './layouts/UserLayout';
import Login from './pages/login';
import Dashboard from './pages/dashboard';
import UserManage from './pages/system/user';
import RoleManage from './pages/system/role';
import MenuManage from './pages/system/menu';
import WarehouseManage from './pages/warehouse/warehouse';
import InventoryManage from './pages/warehouse/inventory';
import Replenishment from './pages/warehouse/replenishment';
import OrderManage from './pages/order/manage';
import OrderTrace from './pages/order/trace';
import DeliveryRoute from './pages/delivery/route';
import DeliveryTask from './pages/delivery/task';
import VehicleManage from './pages/delivery/vehicle';

const App: React.FC = () => {
  const { token, checkAuth } = useUserStore();

  useEffect(() => {
    checkAuth();
  }, [checkAuth]);

  return (
    <BrowserRouter>
      <Routes>
        <Route path="/user" element={<UserLayout />}>
          <Route path="login" element={<Login />} />
          <Route index element={<Navigate to="/user/login" replace />} />
        </Route>

        <Route path="/" element={<BasicLayout />}>
          <Route index element={<Navigate to="/dashboard" replace />} />
          <Route path="dashboard" element={<Dashboard />} />
          
          <Route path="system">
            <Route path="user" element={<UserManage />} />
            <Route path="role" element={<RoleManage />} />
            <Route path="menu" element={<MenuManage />} />
          </Route>

          <Route path="warehouse">
            <Route path="warehouse" element={<WarehouseManage />} />
            <Route path="inventory" element={<InventoryManage />} />
            <Route path="replenishment" element={<Replenishment />} />
          </Route>

          <Route path="order">
            <Route path="manage" element={<OrderManage />} />
            <Route path="trace" element={<OrderTrace />} />
          </Route>

          <Route path="delivery">
            <Route path="route" element={<DeliveryRoute />} />
            <Route path="task" element={<DeliveryTask />} />
            <Route path="vehicle" element={<VehicleManage />} />
          </Route>
        </Route>

        <Route path="*" element={<Navigate to="/dashboard" replace />} />
      </Routes>
    </BrowserRouter>
  );
};

export default App;
