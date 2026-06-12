import { createBrowserRouter, RouterProvider, Navigate } from 'react-router-dom';
import { storage } from '@/utils/storage';
import Login from '@/views/auth/Login';
import Register from '@/views/auth/Register';
import Home from '@/views/dashboard/Home';
import ProjectEditor from '@/views/editor/ProjectEditor';
import Profile from '@/views/settings/Profile';
import Settings from '@/views/settings/Settings';
import Layout from '@/components/Layout';

const router = createBrowserRouter([
  {
    path: '/login',
    element: <Login />,
  },
  {
    path: '/register',
    element: <Register />,
  },
  {
    path: '/',
    element: (
      storage.getToken() ? <Layout /> : <Navigate to="/login" />
    ),
    children: [
      {
        path: '',
        element: <Home />,
      },
      {
        path: 'projects/:id',
        element: <ProjectEditor />,
      },
      {
        path: 'profile',
        element: <Profile />,
      },
      {
        path: 'settings',
        element: <Settings />,
      },
    ],
  },
]);

export { router };
