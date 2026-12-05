
import { useEffect, useState } from 'react'
import { getDashboard } from '../api/dashboardApi'

function Dashboard() {
  const [dashboard, setDashboard] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const displayValue = (value) => {
    if (value === null || value === undefined || value === '') {
      return '—'
    }
    return value
  }

  const validHours = (value) => {
    if (value === null || value === undefined || value === '') {
      return null
    }

    const number = Number(value)
    return Number.isFinite(number) && number > 0 ? number : null
  }

  const formatNumber = (value, digits = 1) => {
    if (value === null || value === undefined || value === '') {
      return '—'
    }

    const number = Number(value)
    return Number.isFinite(number)
      ? Number(number.toFixed(digits)).toString()
      : '—'
  }

  useEffect(() => {
    let mounted = true

    const fetchDashboard = async () => {
      try {
        setLoading(true)
        setError('')

        const response = await getDashboard()
        const payload = response?.data ?? response

        if (payload?.success === false) {
          throw new Error(
            payload.message || 'Unable to load dashboard'
          )
        }

        const dashboardData = payload?.data ?? payload

        if (!dashboardData || typeof dashboardData !== 'object') {
          throw new Error('Invalid dashboard response received.')
        }

        if (mounted) {
          setDashboard(dashboardData)
        }
      } catch (err) {
        console.error('Dashboard error:', err)

        if (mounted) {
          setError(
            err?.response?.data?.message ||
            err?.message ||
            'Unable to load dashboard data.'
          )
        }
      } finally {
        if (mounted) {
          setLoading(false)
        }
      }
    }

    fetchDashboard()

    return () => {
      mounted = false
    }
  }, [])

  if (loading) {
    return (
      <div className="dashboard-loading">
        <div className="loading-spinner"></div>
        <p>Loading your academic dashboard...</p>
      </div>
    )
  }

  if (error) {
    return (
      <div className="dashboard-error">
        <h2>Unable to load dashboard</h2>
        <p>{error}</p>
      </div>
    )
  }

  if (!dashboard) {
    return (
      <div className="dashboard-error">
        <h2>No dashboard data available</h2>
        <p>Please try again later.</p>
      </div>
    )
  }

  const passProbability = dashboard.passProbability

  const hasProbability =
    passProbability?.probability !== null &&
    passProbability?.probability !== undefined &&
    Number.isFinite(Number(passProbability.probability)) &&
    passProbability?.probabilityLevel

  const roadmap = dashboard.recoveryRoadmap

  const studyPlan = Array.isArray(dashboard.studyPlan)
    ? dashboard.studyPlan
    : []

  const weakSubjects = Array.isArray(dashboard.weakSubjects)
    ? dashboard.weakSubjects
    : []

  const recommendations = Array.isArray(dashboard.recommendations)
    ? dashboard.recommendations
    : []

  const notifications = Array.isArray(dashboard.latestNotifications)
    ? dashboard.latestNotifications
    : []

  return (
    <div className="dashboard">

      {/* Header */}
      <div className="dashboard-header">
        <div>
          <p className="dashboard-eyebrow">ACADEMIC OVERVIEW</p>

          <h1>
            Welcome back, {displayValue(dashboard.studentName)}
          </h1>

          <p className="dashboard-subtitle">
            Here is your current academic performance and recovery overview.
          </p>
        </div>

        <div className="semester-badge">
          Semester {displayValue(dashboard.currentSemester)}
        </div>
      </div>

      {/* Main Stats */}
      <div className="stats-grid">

        <div className="stat-card">
          <span className="stat-label">CGPA</span>
          <strong>{formatNumber(dashboard.cgpa, 2)}</strong>
          <span className="stat-description">
            Current cumulative performance
          </span>
        </div>

        <div className="stat-card">
          <span className="stat-label">Average Marks</span>
          <strong>{formatNumber(dashboard.averageMarks, 1)}</strong>
          <span className="stat-description">
            Average marks in recorded examinations
          </span>
        </div>

        <div className="stat-card">
          <span className="stat-label">Pass Percentage</span>
          <strong>
            {dashboard.passPercentage != null
              ? `${formatNumber(dashboard.passPercentage, 1)}%`
              : '—'}
          </strong>
          <span className="stat-description">
            Percentage of latest recorded outcomes marked as passed
          </span>
        </div>

        <div className="stat-card">
          <span className="stat-label">Active Backlogs</span>
          <strong>{dashboard.activeBacklogs ?? 0}</strong>
          <span className="stat-description">
            Subjects requiring attention
          </span>
        </div>

      </div>

      {/* Performance + Risk */}
      <div className="dashboard-two-column">

        <div className="dashboard-card">
          <div className="card-header">
            <div>
              <h2>Performance</h2>
              <p>Your current academic performance index</p>
            </div>
          </div>

          <div className="performance-content">
            <div className="performance-score">
              {formatNumber(dashboard.performanceIndex, 1)}
            </div>

            <div>
              <span className="performance-label">
                Performance Category
              </span>

              <span className="category-badge">
                {dashboard.performanceCategory ?? 'Insufficient data'}
              </span>
            </div>
          </div>

          {dashboard.performanceStatus !== 'AVAILABLE' && (
            <p className="empty-state">
              Performance index requires CGPA and recorded examination outcomes.
            </p>
          )}
        </div>

        <div className="dashboard-card">
          <div className="card-header">
            <div>
              <h2>Academic Risk</h2>
              <p>Current academic risk assessment</p>
            </div>
          </div>

          <div className="risk-content">
            <span
              className={`risk-badge ${
                dashboard.academicRiskLevel?.toLowerCase() || ''
              }`}
            >
              {dashboard.academicRiskLevel ?? 'Insufficient data'}
            </span>

            <p>
              {dashboard.academicRiskReason ||
                'Risk assessment is based on available academic information and active backlogs.'}
            </p>
          </div>
        </div>

      </div>

      {/* Study Plan */}
      <div className="dashboard-card">
        <div className="card-header">
          <div>
            <h2>Recommended Study Plan</h2>
            <p>Subjects that need your attention</p>
          </div>
        </div>

        {studyPlan.length > 0 ? (
          <div className="study-plan-list">
            {studyPlan.map((item, index) => {
              const hours = validHours(item.recommendedHoursPerWeek)

              return (
                <div
                  className="study-plan-item"
                  key={`${item.subjectName || 'subject'}-${index}`}
                >
                  <div>
                    <h3>{displayValue(item.subjectName)}</h3>
                    <p>
                      {item.reason || 'No additional details available.'}
                    </p>
                  </div>

                  <div className="study-plan-meta">
                    <span>
                      {hours !== null
                        ? `${hours} hrs/week`
                        : 'Hours not specified'}
                    </span>

                    <span
                      className={`priority ${
                        item.priority?.toLowerCase() || ''
                      }`}
                    >
                      {item.priority ?? 'N/A'}
                    </span>
                  </div>
                </div>
              )
            })}
          </div>
        ) : (
          <p className="empty-state">
            No study plan available. Your study plan will appear when weak
            subjects or active backlogs are recorded.
          </p>
        )}
      </div>

      {/* Weak Subjects */}
      <div className="dashboard-card">
        <div className="card-header">
          <div>
            <h2>Weak Subjects</h2>
            <p>Subjects where improvement is needed</p>
          </div>
        </div>

        {weakSubjects.length > 0 ? (
          <div className="weak-subjects">
            {weakSubjects.map((subject, index) => (
              <div
                className="weak-subject-item"
                key={`${subject.subjectName || 'subject'}-${index}`}
              >
                <div>
                  <h3>{displayValue(subject.subjectName)}</h3>
                  <p>
                    Semester {displayValue(subject.semester)} ·{' '}
                    {subject.attempts ?? 0} attempts
                  </p>
                </div>

                <div className="marks">
                  <strong>{displayValue(subject.latestMarks)}</strong>
                  <span>Latest marks</span>
                </div>

                <div className="marks">
                  <strong>
                    {subject.improvement != null
                      ? `${subject.improvement > 0 ? '+' : ''}${subject.improvement}`
                      : 'Not enough attempts'}
                  </strong>
                  <span>Improvement</span>
                </div>
              </div>
            ))}
          </div>
        ) : (
          <p className="empty-state">
            No weak subjects identified from the available examination records.
          </p>
        )}
      </div>

      {/* Recommendations + Academic Readiness Estimate */}
      <div className="dashboard-two-column">

        <div className="dashboard-card">
          <div className="card-header">
            <div>
              <h2>Recommendations</h2>
              <p>Personalized academic guidance</p>
            </div>
          </div>

          {recommendations.length > 0 ? (
            <div className="recommendation-list">
              {recommendations.map((recommendation, index) => (
                <div className="recommendation-item" key={index}>
                  <span className="recommendation-number">
                    {index + 1}
                  </span>
                  <p>{recommendation}</p>
                </div>
              ))}
            </div>
          ) : (
            <p className="empty-state">
              No recommendations available.
            </p>
          )}
        </div>

        <div className="dashboard-card">
          <div className="card-header">
            <div>
              <h2>Academic Readiness Estimate</h2>
              <p>Rule-based estimate from recorded academic indicators</p>
            </div>
          </div>

          <div className="probability">
            {hasProbability ? (
              <>
                <strong>
                  {formatNumber(passProbability.probability, 1)}%
                </strong>

                <span className="probability-level">
                  {passProbability.probabilityLevel}
                </span>

                <p>{passProbability.reason}</p>
              </>
            ) : (
              <>
                <strong>—</strong>

                <span className="probability-level">
                  Insufficient data
                </span>

                <p>
                  {passProbability?.reason ||
                    'CGPA and at least one recorded examination outcome are required for this estimate.'}
                </p>
              </>
            )}
          </div>

          <p className="stat-description">
            This is a rule-based estimate, not a statistically validated
            prediction of future examination results.
          </p>
        </div>

      </div>

      {/* Recovery Roadmap */}
      {roadmap && (
        <div className="dashboard-card roadmap-card">

          <div className="card-header">
            <div>
              <h2>Recovery Roadmap</h2>
              <p>Your recommended path toward academic recovery</p>
            </div>
          </div>

          {/* Roadmap Statistics */}
          <div className="roadmap-grid">

            <div>
              <span>Active Backlogs</span>
              <strong>
                {displayValue(roadmap.totalActiveBacklogs)}
              </strong>
            </div>

            <div>
              <span>Backlog Credits</span>
              <strong>
                {displayValue(roadmap.totalBacklogCredits)}
              </strong>
            </div>

            <div>
              <span>Estimated Recovery Cycles</span>
              <strong>
                {displayValue(roadmap.estimatedRecoveryCycles)}
              </strong>
            </div>

            <div>
              <span>Subjects / Cycle</span>
              <strong>
                {displayValue(roadmap.recommendedSubjectsPerCycle)}
              </strong>
            </div>

            <div>
              <span>Study Hours / Week</span>
              <strong>
                {validHours(roadmap.targetStudyHoursPerWeek) !== null
                  ? roadmap.targetStudyHoursPerWeek
                  : 'Not specified'}
              </strong>
            </div>

            <div>
              <span>Difficulty</span>
              <strong>
                {displayValue(roadmap.recoveryDifficulty)}
              </strong>
            </div>

          </div>

          {/* Recommended Strategy */}
          <div className="roadmap-strategy">
            <span>Recommended Strategy</span>
            <p>
              {roadmap.strategy ||
                'Recovery strategy is not available yet.'}
            </p>
          </div>

          {/* Prioritized Backlog Subjects */}
          {roadmap.prioritizedSubjects?.length > 0 && (
            <div className="roadmap-strategy">
              <span>Prioritized Backlog Subjects</span>

              <div className="study-plan-list">
                {roadmap.prioritizedSubjects.map((subject, index) => (
                  <div
                    className="study-plan-item"
                    key={subject.subjectId ?? index}
                  >
                    <div>
                      <h3>
                        {subject.subjectCode
                          ? `${subject.subjectCode} - `
                          : ''}
                        {displayValue(subject.subjectName)}
                      </h3>

                      <p>
                        Semester {displayValue(subject.semester)} ·{' '}
                        {subject.credits ?? 0} credits ·{' '}
                        {subject.totalAttempts ?? 0} attempts
                      </p>

                      <p>{subject.reason}</p>
                    </div>

                    <div className="study-plan-meta">
                      <span>
                        Score: {displayValue(subject.priorityScore)}
                      </span>

                      <span
                        className={`priority ${
                          subject.priority?.toLowerCase() || ''
                        }`}
                      >
                        {subject.priority ?? 'N/A'}
                      </span>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* Planning Assumptions */}
          {roadmap.assumptions?.length > 0 && (
            <div className="roadmap-assumptions">

              <div className="roadmap-assumptions-header">
                <h3>Planning Assumptions</h3>
                <p>
                  Important details about your recovery estimate
                </p>
              </div>

              <ul>
                {roadmap.assumptions.map((assumption, index) => (
                  <li key={index}>
                    <span className="assumption-dot"></span>
                    <span>{assumption}</span>
                  </li>
                ))}
              </ul>

            </div>
          )}

        </div>
      )}

      {/* Notifications */}
      {notifications.length > 0 && (
        <div className="dashboard-card">

          <div className="card-header">
            <div>
              <h2>Recent Notifications</h2>
              <p>
                You have {dashboard.unreadNotificationCount ?? 0} unread
                notifications
              </p>
            </div>
          </div>

          <div className="recommendation-list">
            {notifications.map((notification, index) => (
              <div
                className="recommendation-item"
                key={notification.id ?? index}
              >
                <span className="recommendation-number">
                  {index + 1}
                </span>

                <p>
                  {notification.message ||
                    notification.title ||
                    'You have a new notification.'}
                </p>
              </div>
            ))}
          </div>

        </div>
      )}

    </div>
  )
}

export default Dashboard
