import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'

function Register() {
  const navigate = useNavigate()

  const [fullName, setFullName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')

  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const handleSubmit = async (e) => {
    e.preventDefault()

    setMessage('')
    setError('')

    if (password !== confirmPassword) {
      setError('Passwords do not match.')
      return
    }

    setLoading(true)

    try {
      const response = await fetch(
        'http://localhost:8080/api/v1/auth/register',
        {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            Accept: '*/*',
          },
          body: JSON.stringify({
            fullName,
            email,
            password,
          }),
        }
      )

      const result = await response.json()

      console.log('Registration response:', result)

      if (!response.ok || result.success === false) {
        setError(result.message || 'Registration failed.')
        return
      }

      setMessage('Registration successful! Redirecting to login...')

      setTimeout(() => {
        navigate('/login')
      }, 1500)
    } catch (err) {
      console.error('Registration error:', err)
      setError('Unable to connect to the server.')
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

          <p>
            Academic Recovery
          </p>

        </div>


        <div className="login-intro">

          <h2>
            Start your journey
            <br />
            toward academic recovery.
          </h2>

          <p>
            Create your ClearPath account and take control
            of your academic performance, backlogs and recovery plan.
          </p>

        </div>


        <div className="login-footer">
          © 2026 ClearPath. Academic Recovery Platform.
        </div>

      </div>


      {/* RIGHT SIDE */}

      <div className="login-right">

        <div className="login-card">

          {/* Mobile brand */}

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
              Create your account
            </h2>

            <p>
              Enter your details to get started with ClearPath.
            </p>

          </div>


          <form
            className="login-form"
            onSubmit={handleSubmit}
          >

            {/* Full Name */}

            <div className="form-group">

              <label>
                Full Name
              </label>

              <input
                type="text"
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
                placeholder="Enter your full name"
                required
              />

            </div>


            {/* Email */}

            <div className="form-group">

              <label>
                Email
              </label>

              <input
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="Enter your email"
                required
              />

            </div>


            {/* Password */}

            <div className="form-group">

              <label>
                Password
              </label>

              <input
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="Create a password"
                minLength={8}
                required
              />

            </div>


            {/* Confirm Password */}

            <div className="form-group">

              <label>
                Confirm Password
              </label>

              <input
                type="password"
                value={confirmPassword}
                onChange={(e) => setConfirmPassword(e.target.value)}
                placeholder="Confirm your password"
                minLength={8}
                required
              />

            </div>


            <button
              type="submit"
              className="login-button"
              disabled={loading}
            >
              {loading ? 'Creating account...' : 'Create Account'}
            </button>

          </form>


          {/* Success */}

          {message && (
            <div className="login-message success">
              {message}
            </div>
          )}


          {/* Error */}

          {error && (
            <div className="login-message error">
              {error}
            </div>
          )}


          <div className="login-note">

            Already have an account?{' '}

            <Link
              to="/login"
              style={{
                color: '#60a5fa',
                textDecoration: 'none',
                fontWeight: '600',
              }}
            >
              Sign in
            </Link>

          </div>

        </div>

      </div>

    </div>
  )
}

export default Register