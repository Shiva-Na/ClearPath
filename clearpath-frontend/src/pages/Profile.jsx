
import { useEffect, useState } from 'react'
import api from '../api/axios'

function Profile() {
  const [user, setUser] = useState(null)
  const [academicProfile, setAcademicProfile] = useState(null)
  const [dashboard, setDashboard] = useState(null)

  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    fetchProfile()
  }, [])

  const fetchProfile = async () => {
    try {
      setLoading(true)
      setError('')

      const token = localStorage.getItem('token')

      if (!token) {
        setError('You are not logged in.')
        return
      }

      const [userResult, dashboardResult, academicResult] =
        await Promise.allSettled([
          api.get('/api/user/profile'),
          api.get('/api/dashboard'),
          api.get('/api/student/profile'),
        ])

      // Account Information
      if (userResult.status === 'fulfilled') {
        const response = userResult.value.data

        if (response?.success) {
          setUser(response.data)
        } else {
          setError(
            response?.message ||
              'Unable to load account information.'
          )
        }
      } else {
        setError(
          userResult.reason?.response?.data?.message ||
            'Unable to load account information.'
        )
      }

      // Dashboard Information
      if (dashboardResult.status === 'fulfilled') {
        const response = dashboardResult.value.data

        if (response?.success) {
          setDashboard(response.data)
        } else {
          console.error('Dashboard data unavailable.')
        }
      } else {
        console.error(
          'Dashboard profile error:',
          dashboardResult.reason
        )
      }

      // Academic Profile Information
      if (academicResult.status === 'fulfilled') {
        const response = academicResult.value.data

        if (response?.success) {
          setAcademicProfile(response.data)
        } else {
          console.error(
            'Unable to load academic profile:',
            response?.message
          )
        }
      } else {
        console.error(
          'Academic profile error:',
          academicResult.reason
        )
      }
    } catch (err) {
      console.error('Profile error:', err)

      setError(
        err.response?.data?.message ||
          'Unable to load profile.'
      )
    } finally {
      setLoading(false)
    }
  }

  if (loading) {
    return (
      <div className="profile-page">
        <div className="profile-loading">
          <h2>Loading profile...</h2>
          <p>Please wait while we load your information.</p>
        </div>
      </div>
    )
  }

  const hasAcademicData = dashboard || academicProfile

  // Pass probability is a response object, not a direct number.
  const passProbability =
    dashboard?.passProbability?.probability ??
    (typeof dashboard?.passProbability === 'number'
      ? dashboard.passProbability
      : null)

  const passProbabilityLevel =
    dashboard?.passProbability?.probabilityLevel

  return (
    <div className="profile-page">
      <div className="profile-container">

        {/* HEADER */}
        <div className="profile-header">
          <p className="profile-eyebrow">MY PROFILE</p>
          <h1>Your Profile</h1>
          <p>
            View your account, academic information and performance
            associated with your ClearPath account.
          </p>
        </div>

        {/* ERROR */}
        {error && (
          <div className="profile-error">
            {error}
          </div>
        )}

        {/* ACCOUNT INFORMATION */}
        {user && (
          <div className="profile-card">
            <div className="profile-card-header">
              <div className="profile-avatar">
                {user.fullName
                  ? user.fullName.charAt(0).toUpperCase()
                  : 'S'}
              </div>

              <div>
                <h2>Account Information</h2>
                <p>Your ClearPath account details</p>
              </div>
            </div>

            <div className="profile-info-grid">
              <div className="profile-info-item">
                <span className="profile-info-label">
                  Full Name
                </span>
                <strong>
                  {user.fullName || 'Not available'}
                </strong>
              </div>

              <div className="profile-info-item">
                <span className="profile-info-label">
                  Email
                </span>
                <strong>
                  {user.email || 'Not available'}
                </strong>
              </div>

              <div className="profile-info-item">
                <span className="profile-info-label">
                  Role
                </span>
                <strong>
                  {user.role || 'STUDENT'}
                </strong>
              </div>

              <div className="profile-info-item">
                <span className="profile-info-label">
                  Account ID
                </span>
                <strong>
                  #{user.id ?? 'Not available'}
                </strong>
              </div>
            </div>
          </div>
        )}

        {/* ACADEMIC INFORMATION */}
        <div className="profile-card">
          <div className="profile-card-header">
            <div className="profile-section-icon">🎓</div>

            <div>
              <h2>Academic Information</h2>
              <p>Your current academic profile</p>
            </div>
          </div>

          {hasAcademicData ? (
            <div className="profile-info-grid">

              <div className="profile-info-item">
                <span className="profile-info-label">
                  Branch
                </span>
                <strong>
                  {academicProfile?.branch || 'Not available'}
                </strong>
              </div>

              <div className="profile-info-item">
                <span className="profile-info-label">
                  Current Semester
                </span>
                <strong>
                  {(dashboard?.currentSemester ??
                    academicProfile?.currentSemester) != null
                    ? `Semester ${
                        dashboard?.currentSemester ??
                        academicProfile?.currentSemester
                      }`
                    : 'Not available'}
                </strong>
              </div>

              <div className="profile-info-item">
                <span className="profile-info-label">
                  Current CGPA
                </span>
                <strong className="profile-highlight">
                  {dashboard?.cgpa ??
                    academicProfile?.cgpa ??
                    'Not available'}
                </strong>
              </div>

              <div className="profile-info-item">
                <span className="profile-info-label">
                  Academic Status
                </span>
                <strong className="profile-status">
                  Profile Completed
                </strong>
              </div>

            </div>
          ) : (
            <div className="profile-no-academic">
              <h3>Academic profile not available</h3>
              <p>
                Complete your academic profile to provide ClearPath
                with your academic information.
              </p>
            </div>
          )}
        </div>

        {/* ACADEMIC PERFORMANCE */}
        {dashboard && (
          <div className="profile-card">
            <div className="profile-card-header">
              <div className="profile-section-icon">📊</div>

              <div>
                <h2>Academic Performance</h2>
                <p>Your latest academic performance overview</p>
              </div>
            </div>

            <div className="profile-info-grid">

              <div className="profile-info-item">
                <span className="profile-info-label">
                  Average Marks
                </span>
                <strong className="profile-highlight">
                  {dashboard.averageMarks ?? 'Not available'}
                  {dashboard.averageMarks != null ? '%' : ''}
                </strong>
              </div>

              <div className="profile-info-item">
                <span className="profile-info-label">
                  Pass Percentage
                </span>
                <strong className="profile-highlight">
                  {dashboard.passPercentage ?? 'Not available'}
                  {dashboard.passPercentage != null ? '%' : ''}
                </strong>
              </div>

              <div className="profile-info-item">
                <span className="profile-info-label">
                  Performance Index
                </span>
                <strong>
                  {dashboard.performanceIndex ?? 'Not available'}
                </strong>
              </div>

              <div className="profile-info-item">
                <span className="profile-info-label">
                  Performance Category
                </span>
                <strong>
                  {dashboard.performanceCategory ?? 'Not available'}
                </strong>
              </div>

              <div className="profile-info-item">
                <span className="profile-info-label">
                  Academic Risk Level
                </span>
                <strong>
                  {dashboard.academicRiskLevel ?? 'Not available'}
                </strong>
              </div>

              <div className="profile-info-item">
                <span className="profile-info-label">
                  Active Backlogs
                </span>
                <strong>
                  {dashboard.activeBacklogs ?? 'Not available'}
                </strong>
              </div>

              <div className="profile-info-item">
                <span className="profile-info-label">
                  Pass Probability
                </span>
                <strong className="profile-highlight">
                  {passProbability != null
                    ? `${passProbability}%`
                    : 'Not available'}
                </strong>
                {passProbabilityLevel && (
                  <span className="profile-info-label">
                    {passProbabilityLevel.replaceAll('_', ' ')}
                  </span>
                )}
              </div>

            </div>
          </div>
        )}

        {/* INFORMATION NOTE */}
        <div className="profile-note">
          <span>ℹ</span>
          <p>
            Your academic information is used by ClearPath to generate
            performance analytics, identify academic risks, and recommend
            recovery strategies. Pass probability is a rule-based estimate,
            not a guaranteed examination result.
          </p>
        </div>

      </div>
    </div>
  )
}

export default Profile
