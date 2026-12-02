import { useState } from "react";
import { NavLink, Outlet, useLocation, useNavigate } from "react-router-dom";

import {
  GitBranch,
  Home,
  LogOut,
  Menu,
  Moon,
  Network,
  Sun,
  Users,
  UserRound,
  X,
} from "lucide-react";

import { useTheme } from "../app/theme/useTheme";
import { useAuth } from "../features/auth/context/useAuth";

import "./AppLayout.css";

const navigationItems = [
  {
    label: "Dashboard",
    path: "/",
    icon: Home,
  },
  {
    label: "My Profile",
    path: "/my-profile",
    icon: UserRound,
  },
  {
    label: "Family Members",
    path: "/family-members",
    icon: Users,
  },
  {
    label: "Family Tree",
    path: "/family-tree",
    icon: Network,
  },
  {
    label: "Relationships",
    path: "/relationships",
    icon: GitBranch,
  },
];

export default function AppLayout() {
  const [isSidebarOpen, setIsSidebarOpen] = useState(false);

  const { theme, toggleTheme } = useTheme();
  const { user, logout } = useAuth();

  const location = useLocation();
  const navigate = useNavigate();

  const currentPage =
    navigationItems.find(item => item.path === location.pathname)?.label ??
    "Family Relationship Manager";

  const closeSidebar = () => {
    setIsSidebarOpen(false);
  };

  function handleLogout() {
    logout();
    navigate("/login", { replace: true });
  }

  return (
    <div className="app-shell">
      <div
        className={`app-sidebar-backdrop ${isSidebarOpen ? "visible" : ""}`}
        onClick={closeSidebar}
        aria-hidden="true"
      />

      <aside className={`app-sidebar ${isSidebarOpen ? "open" : ""}`}>
        <div className="app-brand">
          <div className="app-brand-icon">
            <GitBranch size={23} />
          </div>

          <div>
            <div className="app-brand-name">Family Roots</div>
            <div className="app-brand-caption">Your family, connected</div>
          </div>

          <button
            type="button"
            className="app-icon-button app-mobile-menu-button"
            onClick={closeSidebar}
            aria-label="Close navigation menu"
          >
            <X size={19} />
          </button>
        </div>

        <div className="app-nav-label">Workspace</div>

        <nav className="app-nav" aria-label="Main navigation">
          {navigationItems.map(item => {
            const Icon = item.icon;

            return (
              <NavLink
                key={item.path}
                to={item.path}
                end={item.path === "/"}
                className={({ isActive }) =>
                  `app-nav-link ${isActive ? "active" : ""}`
                }
                onClick={closeSidebar}
              >
                <Icon size={19} strokeWidth={1.8} />
                <span>{item.label}</span>
              </NavLink>
            );
          })}
        </nav>

        <div className="app-sidebar-footer">
          Bringing generations together.
          <br />
          Every family has a story.
        </div>
      </aside>

      <div className="app-main">
        <header className="app-header">
          <div className="app-header-actions">
            <button
              type="button"
              className="app-icon-button app-mobile-menu-button"
              onClick={() => setIsSidebarOpen(true)}
              aria-label="Open navigation menu"
              aria-expanded={isSidebarOpen}
            >
              <Menu size={20} />
            </button>

            <h1 className="app-header-title">{currentPage}</h1>
          </div>

          <div className="app-header-actions">
            {user && (
              <span className="app-user-email" title={user.email}>
                {user.email}
              </span>
            )}

            <button
              type="button"
              className="app-icon-button"
              onClick={toggleTheme}
              aria-label={`Switch to ${theme === "light" ? "dark" : "light"} mode`}
              title={`Switch to ${theme === "light" ? "dark" : "light"} mode`}
            >
              {theme === "light" ? <Moon size={19} /> : <Sun size={19} />}
            </button>

            <button
              type="button"
              className="app-logout-button"
              onClick={handleLogout}
              title="Sign out"
            >
              <LogOut size={17} />
              <span>Logout</span>
            </button>
          </div>
        </header>

        <main className="app-content">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
