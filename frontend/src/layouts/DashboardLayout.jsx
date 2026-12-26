import { useState } from 'react';
import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import {
  LayoutDashboard,
  Upload,
  FileSearch,
  Briefcase,
  GitCompare,
  GraduationCap,
  History,
  User,
  LogOut,
  Menu,
  X,
  ChevronLeft,
  ChevronRight
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export default function DashboardLayout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [collapsed, setCollapsed] = useState(false);

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  const navItems = [
    { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
    { to: '/upload-resume', label: 'Upload Resume', icon: Upload },
    { to: '/analysis', label: 'Resume Analysis', icon: FileSearch },
    { to: '/recommendations', label: 'Job Recommendations', icon: Briefcase },
    { to: '/job-matcher', label: 'Job Matcher', icon: GitCompare },
    { to: '/learning-roadmap', label: 'Learning Roadmap', icon: GraduationCap },
    { to: '/history', label: 'Analysis History', icon: History },
    { to: '/profile', label: 'Profile', icon: User }
  ];

  return (
    <div className="app-shell">
      <div
        className={`sidebar-backdrop ${sidebarOpen ? 'open' : ''}`}
        onClick={() => setSidebarOpen(false)}
      />

      <aside className={`sidebar ${sidebarOpen ? 'open' : ''} ${collapsed ? 'collapsed' : ''}`}>
        <div className="sidebar-brand">
          <div className="sidebar-brand-left">
            <div className="sidebar-brand-icon">CL</div>
            {!collapsed && (
              <div>
                <div style={{ fontWeight: 700, fontSize: '1rem', color: '#FFFFFF' }}>CareerLens AI</div>
                <div style={{ fontSize: '0.72rem', color: '#9AA5B1' }}>Universal Resume Suite</div>
              </div>
            )}
          </div>
          <button
            type="button"
            className="sidebar-collapse-btn"
            onClick={() => setCollapsed(!collapsed)}
            title={collapsed ? 'Expand Sidebar' : 'Collapse Sidebar'}
            aria-label="Toggle Sidebar Width"
          >
            {collapsed ? <ChevronRight size={15} /> : <ChevronLeft size={15} />}
          </button>
        </div>

        <nav className="sidebar-nav">
          {navItems.map((item, idx) => {
            const Icon = item.icon;
            return (
              <NavLink
                key={item.to}
                to={item.to}
                title={collapsed ? item.label : undefined}
                onClick={() => setSidebarOpen(false)}
                style={{ animationDelay: `${idx * 40}ms` }}
                className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}
              >
                <Icon size={18} className="nav-icon" />
                {!collapsed && <span>{item.label}</span>}
              </NavLink>
            );
          })}

          <button
            type="button"
            onClick={handleLogout}
            title={collapsed ? 'Logout' : undefined}
            style={{ animationDelay: `${navItems.length * 40}ms` }}
            className="sidebar-link logout-link"
          >
            <LogOut size={18} className="nav-icon" />
            {!collapsed && <span>Logout</span>}
          </button>
        </nav>
      </aside>

      <div className={`main-area ${collapsed ? 'collapsed' : ''}`}>
        <header className="topbar">
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
            <button
              type="button"
              className="mobile-menu-btn"
              onClick={() => setSidebarOpen(!sidebarOpen)}
              aria-label="Toggle Menu"
            >
              {sidebarOpen ? <X size={20} /> : <Menu size={20} />}
            </button>
            <span style={{ fontWeight: 600, color: 'var(--text-main)' }}>
              AI Resume Analyzer &amp; Universal Job Matcher
            </span>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
            <span className="badge badge-blue">{user?.industryPreference || 'All Industries'}</span>
            <span style={{ fontSize: '0.9rem', fontWeight: 600 }}>{user?.fullName || 'Candidate'}</span>
          </div>
        </header>

        <main className="page-content">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
