
import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { login } from '../api/authApi'
import api from '../api/axios'

function Login() {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [message, setMessage] = useState('')
  const [loading, setLoading] = useState(false)

  const navigate = useNavigate()

  const handleSubmit = async (e) => {
    e.preventDefault()

    setLoading(true)
    setMessage('')

    // Clear any previous user's authentication
    localStorage.removeItem('token')
    localStorage.removeItem('userEmail')

    try {
      const result = await login(email, password)

      console.log('Login response:', result)

      if (result.success) {
        // Store the new user's JWT
        localStorage.setItem('token', result.data)
        localStorage.setItem('userEmail', email)

        try {
          // Check whether the academic profile exists
          await api.get('/api/student/profile')

          // Profile exists
          navigate('/dashboard')

        } catch (profileError) {
         if (profileError.response?.status === 404) {
             navigate('/create-academic-profile')
          } else {
            // Do not treat other server errors as missing profiles
            throw profileError
          }
        }

      } else {
        setMessage(result.message || 'Login failed')
      }

    } catch (error) {
      console.error('Login error:', error)

      localStorage.removeItem('token')
      localStorage.removeItem('userEmail')

      if (error.response?.data?.message) {
        setMessage(error.response.data.message)
      } else {
        setMessage('Unable to connect to the server.')
      }

    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="login-page">

      {/* LEFT SIDE */}
      <div className="login-left">

        <div className="brand">
          <div className="brand-logo">
            CP
          </div>

          <h1>ClearPath</h1>
          <p>Academic Recovery</p>
        </div>

        <div className="login-intro">
          <h2>
            Turn academic setbacks
            <br />
            into a clear path forward.
          </h2>

          <p>
            Track your academic performance, manage backlogs,
            and get personalized insights to improve your results.
          </p>
        </div>

        <div className="login-footer">
          Intelligent Academic Analytics & Backlog Recovery Platform
        </div>

      </div>

      {/* RIGHT SIDE */}
      <div className="login-right">

        <div className="login-card">

          <div className="mobile-brand">
            <div className="brand-logo">
              CP
            </div>

            <span>
              ClearPath
            </span>
          </div>

          <div className="login-heading">
            <h2>
              Welcome back
            </h2>

            <p>
              Sign in to continue to your academic dashboard.
            </p>
          </div>

          <form
            onSubmit={handleSubmit}
            className="login-form"
          >

            {/* EMAIL */}
            <div className="form-group">
              <label htmlFor="email">
                Email
              </label>

              <input
                id="email"
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="Enter your email"
                required
              />
            </div>

            {/* PASSWORD */}
            <div className="form-group">
              <label htmlFor="password">
                Password
              </label>

              <input
                id="password"
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="Enter your password"
                required
              />
            </div>

            {/* LOGIN BUTTON */}
            <button
              type="submit"
              className="login-button"
              disabled={loading}
            >
              {loading ? 'Signing in...' : 'Sign in'}
            </button>

          </form>

          {/* MESSAGE */}
          {message && (
            <div
              className={`login-message ${
                message.toLowerCase().includes('successful')
                  ? 'success'
                  : 'error'
              }`}
            >
              {message}
            </div>
          )}

          {/* REGISTER LINK */}
          <div className="login-note">
            Don't have an account?{' '}

            <Link
              to="/register"
              style={{
                color: '#60a5fa',
                textDecoration: 'none',
                fontWeight: '600',
              }}
            >
              Create one
            </Link>
          </div>

          <p className="login-note">
            Your academic journey starts here.
          </p>

        </div>

      </div>

    </div>
  )
}

export default Login
