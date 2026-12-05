
import { useEffect, useState } from 'react'
import api from '../api/axios'
import '../Analytics.css'

const formatValue = (value, suffix = '') =>
  value === null || value === undefined || value === ''
    ? '—'
    : `${value}${suffix}`

function Analytics() {
  const [analytics, setAnalytics] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true

    const fetchAnalytics = async () => {
      try {
        const response = await api.get('/api/analytics')
        const result = response.data

        if (result?.success === false) {
          throw new Error(result.message || 'Unable to load analytics')
        }

        if (active) {
          setAnalytics(result?.data ?? result)
        }
      } catch (err) {
        if (active) {
          setError(
            err.response?.data?.message ||
            err.message ||
            'Unable to load analytics'
          )
        }
      } finally {
        if (active) setLoading(false)
      }
    }

    fetchAnalytics()

    return () => {
      active = false
    }
  }, [])

  if (loading) {
    return (
      <div className="analytics-state">
        <span className="analytics-spinner" />
        <p>Preparing your academic insights...</p>
      </div>
    )
  }

  if (error) {
    return (
      <div className="analytics-state analytics-error">
        <h2>Unable to load analytics</h2>
        <p>{error}</p>
      </div>
    )
  }

  if (!analytics) {
    return (
      <div className="analytics-state">
        <p>No analytics data is available.</p>
      </div>
    )
  }

  const readiness = analytics.academicReadiness || {}
  const roadmap = analytics.recoveryRoadmap || {}
  const studyPlan = analytics.studyPlan || []
  const weakSubjects = analytics.weakSubjects || []
  const recommendations =
    analytics.recommendation || analytics.recommendations || []

  const prioritizedBacklogs = roadmap.prioritizedSubjects || []

  const hasExamData = analytics.analyticsStatus !== 'NO_EXAM_DATA'
  const risk = analytics.academicRiskLevel || 'NOT_ASSESSED'

  const subjectRows = weakSubjects.length
    ? weakSubjects.map(item => ({
        ...item,
        sourceLabel: 'Exam performance',
      }))
    : prioritizedBacklogs.map(item => ({
        subjectName: item.subjectName,
        semester: item.semester,
        attempts: item.totalAttempts,
        sourceLabel: 'Active backlog',
      }))

  const metrics = [
    {
      label: 'CGPA',
      value: formatValue(analytics.cgpa),
      detail: 'Cumulative academic score',
      state: analytics.cgpa == null ? 'pending' : 'ready',
    },
    {
      label: 'Average marks',
      value: formatValue(analytics.averageMarks),
      detail: 'Latest recorded subject marks',
      state: analytics.averageMarks == null ? 'pending' : 'ready',
    },
    {
      label: 'Pass rate',
      value: formatValue(analytics.passPercentage, '%'),
      detail: 'Latest recorded exam outcomes',
      state: analytics.passPercentage == null ? 'pending' : 'ready',
    },
    {
      label: 'Academic readiness',
      value:
            readiness.dataStatus === 'AVAILABLE'
              ? readiness.readinessLevel
              : 'Awaiting exam results',
      state:
        readiness.dataStatus === 'AVAILABLE' ? 'ready' : 'pending',
    },
  ]

  return (
    <main className="analytics-page">
      <header className="analytics-header">
        <div>
          <div className="analytics-eyebrow">ACADEMIC ANALYTICS</div>
          <h1>Performance insights</h1>
          <p>
            Understand your academic standing and what to focus on next.
          </p>
        </div>

        <span className={`analytics-risk risk-${risk.toLowerCase()}`}>
          <span className="risk-dot" />
          {risk === 'NOT_ASSESSED'
            ? 'Risk not assessed'
            : `${risk.toLowerCase()} risk`}
        </span>
      </header>

      <section className="analytics-overview">
        <article className="analytics-panel health-panel">
          <div className="panel-heading">
            <div>
              <span className="panel-kicker">OVERVIEW</span>
              <h2>Academic health</h2>
            </div>

            <span
              className={`status-pill ${
                hasExamData ? 'status-live' : 'status-pending'
              }`}
            >
              {hasExamData ? 'Exam data available' : 'Building your record'}
            </span>
          </div>

          <div className="health-main">
            <div className="health-score">
              <strong>{analytics.performanceIndex ?? '—'}</strong>
              <span>Performance index</span>
            </div>

            <div className="health-copy">
              <strong>
                {analytics.performanceCategory ||
                  'Performance assessment pending'}
              </strong>

              <p>
                {hasExamData
                  ? 'Your index combines available academic performance indicators and active backlogs.'
                  : 'Your profile and active backlogs are being used for recovery planning. Performance metrics will appear when examination outcomes are recorded.'}
              </p>
            </div>
          </div>
        </article>

        <article className="analytics-panel risk-panel">
          <span className="panel-kicker">CURRENT STATUS</span>
          <h2>Academic risk</h2>

          <div className="risk-value">{risk}</div>

          <p>
            {analytics.academicRiskReason ||
              'Risk assessment is not available from the current information.'}
          </p>

          <div className="risk-foot">
            {roadmap.totalActiveBacklogs ?? prioritizedBacklogs.length}
            {' '}active backlog(s)
          </div>
        </article>
      </section>

      <section className="analytics-section">
        <div className="section-heading">
          <div>
            <span className="panel-kicker">YOUR RECORD</span>
            <h2>Performance breakdown</h2>
          </div>
          <p>Metrics are shown only when supporting data exists.</p>
        </div>

        <div className="analytics-metrics">
          {metrics.map(metric => (
            <article className="metric-card" key={metric.label}>
              <span className="metric-label">{metric.label}</span>
              <strong
                className={
                  metric.state === 'pending' ? 'metric-pending' : ''
                }
              >
                {metric.value}
              </strong>
              <span className="metric-detail">{metric.detail}</span>
            </article>
          ))}
        </div>
      </section>

      <section className="analytics-section">
        <div className="section-heading">
          <div>
            <span className="panel-kicker">WHAT NEEDS ATTENTION</span>
            <h2>Subject analysis</h2>
          </div>
          <p>Weak subjects and active backlogs are distinguished below.</p>
        </div>

        {subjectRows.length ? (
          <div className="analytics-table-wrap">
            <table className="analytics-table">
              <thead>
                <tr>
                  <th>Subject</th>
                  <th>Semester</th>
                  <th>Attempts</th>
                  <th>Latest marks</th>
                  <th>Highest marks</th>
                  <th>Record</th>
                </tr>
              </thead>

              <tbody>
                {subjectRows.map((subject, index) => (
                  <tr key={`${subject.subjectName}-${index}`}>
                    <td className="subject-cell">
                      {subject.subjectName || 'Subject'}
                    </td>
                    <td>{subject.semester ?? '—'}</td>
                    <td>{subject.attempts ?? '—'}</td>
                    <td>{formatValue(subject.latestMarks)}</td>
                    <td>{formatValue(subject.highestMarks)}</td>
                    <td>
                      <span className="table-tag">
                        {subject.sourceLabel}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <div className="analytics-empty">
            <strong>No subjects need attention yet</strong>
            <p>
              Active backlogs will appear here when recorded. Examination
              attempts help identify performance-based weak subjects.
            </p>
          </div>
        )}
      </section>

      <section className="analytics-section">
        <div className="section-heading">
          <div>
            <span className="panel-kicker">NEXT ACTIONS</span>
            <h2>Personalized study priorities</h2>
          </div>
          <p>Prioritized from your active backlogs and exam history.</p>
        </div>

        {studyPlan.length ? (
          <div className="priority-list">
            {studyPlan.map((item, index) => (
              <article
                className="priority-card"
                key={`${item.subjectName}-${index}`}
              >
                <span className="priority-index">
                  {String(index + 1).padStart(2, '0')}
                </span>

                <div className="priority-content">
                  <div className="priority-title-row">
                    <h3>{item.subjectName}</h3>
                    <span
                      className={`priority-tag priority-${(
                        item.priority || 'medium'
                      ).toLowerCase()}`}
                    >
                      {item.priority || 'MEDIUM'} priority
                    </span>
                  </div>

                  <p>{item.reason}</p>
                </div>

                {item.recommendedHoursPerWeek != null && (
                  <div className="priority-hours">
                    <strong>{item.recommendedHoursPerWeek}</strong>
                    <span>hrs / week</span>
                  </div>
                )}
              </article>
            ))}
          </div>
        ) : (
          <div className="analytics-empty">
            <strong>No study priorities generated</strong>
            <p>
              Add an active backlog or examination attempt to create a
              focused study plan.
            </p>
          </div>
        )}
      </section>

      <section className="analytics-section">
        <div className="section-heading">
          <div>
            <span className="panel-kicker">GUIDANCE</span>
            <h2>Academic recommendations</h2>
          </div>
        </div>

        {recommendations.length ? (
          <div className="recommendation-cards">
            {recommendations.map((item, index) => (
              <article className="recommendation-card" key={index}>
                <span>{String(index + 1).padStart(2, '0')}</span>
                <p>{item}</p>
              </article>
            ))}
          </div>
        ) : (
          <div className="analytics-empty">
            <p>No recommendations are available yet.</p>
          </div>
        )}
      </section>

      <section className="analytics-section recovery-section">
        <div className="section-heading">
          <div>
            <span className="panel-kicker">BACKLOG MANAGEMENT</span>
            <h2>Recovery roadmap</h2>
          </div>
          <p>A planning estimate, not an official university schedule.</p>
        </div>

        <div className="recovery-metrics">
          <article>
            <span>Active backlogs</span>
            <strong>
              {roadmap.totalActiveBacklogs ?? prioritizedBacklogs.length}
            </strong>
          </article>

          <article>
            <span>Total backlog credits</span>
            <strong>{roadmap.totalBacklogCredits ?? '—'}</strong>
          </article>

          <article>
            <span>Estimated recovery cycles</span>
            <strong>{roadmap.estimatedRecoveryCycles ?? '—'}</strong>
          </article>

          <article>
            <span>Subjects per cycle</span>
            <strong>{roadmap.recommendedSubjectsPerCycle ?? '—'}</strong>
          </article>

          <article>
            <span>Recovery difficulty</span>
            <strong className="difficulty-value">
              {roadmap.recoveryDifficulty || '—'}
            </strong>
          </article>
        </div>

        {roadmap.strategy && (
          <div className="roadmap-note">
            <span className="panel-kicker">RECOMMENDED APPROACH</span>
            <p>{roadmap.strategy}</p>
          </div>
        )}

        {roadmap.assumptions?.length > 0 && (
          <details className="assumptions-details">
            <summary>View planning assumptions</summary>
            <ul>
              {roadmap.assumptions.map((item, index) => (
                <li key={index}>{item}</li>
              ))}
            </ul>
          </details>
        )}
      </section>
    </main>
  )
}

export default Analytics
