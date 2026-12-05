
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../api/axios'

function Navbar() {
  const navigate = useNavigate()

  const [user, setUser] = useState(null)

  useEffect(() => {
    const fetchUser = async () => {
      try {
        const token = localStorage.getItem('token')

        if (!token) return

        const response = await api.get('/api/user/profile')

        if (response.data?.success) {
          setUser(response.data.data)
        }
      } catch (error) {
        console.error('Unable to load navbar user:', error)
      }
    }

    fetchUser()
  }, [])

  const handleLogout = () => {
    localStorage.removeItem('token')
    navigate('/login')
  }

  const fullName = user?.fullName || 'Student'
  const email = user?.email || 'Loading account...'
  const avatar = fullName.charAt(0).toUpperCase()

  return (
    <header className="navbar">
      <div className="navbar-left">
        <div>
          <h2>Dashboard</h2>
          <p>Academic Recovery</p>
        </div>
      </div>

      <div className="navbar-right">
        
        <button
          className="notification-button"
          onClick={() => navigate('/notifications')}
          aria-label="View notifications"
        >
          🔔
          <span className="notification-dot"></span>
        </button>

        <div className="navbar-profile">
          <div className="navbar-avatar">
            {avatar}
          </div>

          <div className="navbar-user">
            <strong>{fullName}</strong>
            <span>{email}</span>
          </div>
        </div>

        <button
          className="logout-button"
          onClick={handleLogout}
        >
          Logout
        </button>
      </div>
    </header>
  )
}

export default Navbar
