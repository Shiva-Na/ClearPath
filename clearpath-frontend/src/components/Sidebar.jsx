import { NavLink } from 'react-router-dom'

function Sidebar() {
  return (
    <aside className="sidebar">

      {/* Brand */}
      <div className="sidebar-brand">

        <div className="sidebar-logo">
          CP
        </div>

        <div>
          <h1>ClearPath</h1>
          <p>Academic Recovery</p>
        </div>

      </div>

      {/* Navigation */}
      <nav className="sidebar-nav">

        <NavLink
          to="/dashboard"
          className={({ isActive }) =>
            `sidebar-link ${isActive ? 'active' : ''}`
          }
        >
          <span>⌂</span>
          Dashboard
        </NavLink>

        <NavLink
          to="/analytics"
          className={({ isActive }) =>
            `sidebar-link ${isActive ? 'active' : ''}`
          }
        >
          <span>◈</span>
          Analytics
        </NavLink>

        <NavLink
          to="/backlogs"
          className={({ isActive }) =>
            `sidebar-link ${isActive ? 'active' : ''}`
          }
        >
          <span>▣</span>
          Backlogs
        </NavLink>

        <NavLink
          to="/exam-attempts"
          className={({ isActive }) =>
            `sidebar-link ${isActive ? 'active' : ''}`
          }
        >
          <span>✓</span>
          Exam Attempts
        </NavLink>

        <NavLink
          to="/notifications"
          className={({ isActive }) =>
            `sidebar-link ${isActive ? 'active' : ''}`
          }
        >
          <span>♢</span>
          Notifications
        </NavLink>

          <NavLink
            to="/academic-information"
            className={({ isActive }) =>
             `sidebar-link ${isActive ? 'active' : ''}`
            }
            >
            <span>▤</span>
            Academic Information
        </NavLink>

        <NavLink
          to="/profile"
          className={({ isActive }) =>
            `sidebar-link ${isActive ? 'active' : ''}`
          }
        >
          <span>◎</span>
          Profile
        </NavLink>

      </nav>

      {/* Bottom */}
      <div className="sidebar-bottom">
        <p>ClearPath</p>
        <span>Academic Recovery Platform</span>
      </div>

    </aside>
  )
}

export default Sidebar