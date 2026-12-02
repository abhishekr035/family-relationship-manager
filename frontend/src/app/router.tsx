import { createBrowserRouter } from "react-router-dom";

import AppLayout from "../layouts/AppLayout";
import SelfProfilePage from "../features/familymember/pages/SelfProfilePage";

import DashboardPage from "../features/dashboard/pages/DashboardPage";
import FamilyMembersPage from "../features/familymember/pages/FamilyMembersPage";
import AddFamilyMemberPage from "../features/familymember/pages/AddFamilyMemberPage";
import FamilyTreePage from "../features/familymember/pages/FamilyTreePage";
import RelationshipsPage from "../features/familymember/pages/RelationshipsPage";

import LoginPage from "../features/auth/pages/LoginPage";
import RegisterPage from "../features/auth/pages/RegisterPage";

import ProtectedRoute from "../features/auth/routes/ProtectedRoute";
import PublicOnlyRoute from "../features/auth/routes/PublicOnlyRoute";

export const router = createBrowserRouter([
  {
    element: <PublicOnlyRoute />,
    children: [
      {
        path: "/login",
        element: <LoginPage />,
      },
      {
        path: "/register",
        element: <RegisterPage />,
      },
    ],
  },
  {
    element: <ProtectedRoute />,
    children: [
      {
        path: "/",
        element: <AppLayout />,
        children: [
          {
            index: true,
            element: <DashboardPage />,
          },
          {
            path: "family-members",
            element: <FamilyMembersPage />,
          },
          {
            path: "family-members/new",
            element: <AddFamilyMemberPage />,
          },
          {
            path: "family-tree",
            element: <FamilyTreePage />,
          },
          {
            path: "relationships",
            element: <RelationshipsPage />,
          },
          {
            path: "my-profile",
            element: <SelfProfilePage />,
          },
        ],
      },
    ],
  },
]);
