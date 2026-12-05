
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../api/axios'

function AcademicInformation() {
  const navigate = useNavigate()

  const [completed, setCompleted] = useState({
    profile: false,
    backlog: false,
    examAttempt: false,
  })

  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    const fetchAcademicInformation = async () => {
      try {
        setError('')

        const [profileResponse, backlogResponse, examResponse] =
          await Promise.all([
            api.get('/api/student/profile'),
            api.get('/api/student/backlogs'),
            api.get('/api/student/exam-attempts'),
          ])

        const backlogs = backlogResponse.data.data || []
        const examAttempts = examResponse.data.data || []

        setCompleted({
          profile: profileResponse.data.success === true,
          backlog: backlogs.length > 0,
          examAttempt: examAttempts.length > 0,
        })

      } catch (err) {
        console.error('Academic information error:', err)
        setError(
          err.response?.data?.message ||
          'Unable to load your academic information.'
        )
      } finally {
        setLoading(false)
      }
    }

    fetchAcademicInformation()
  }, [])

  const completedSteps = [
    completed.profile,
    completed.backlog,
    completed.examAttempt,
  ].filter(Boolean).length

  const progressPercentage = (completedSteps / 3) * 100

  const handleBacklog = () => {
    navigate('/backlogs')
  }

  const handleExamAttempt = () => {
    navigate('/exam-attempts')
  }

  const handleContinue = () => {
    if (completedSteps !== 3) return

    navigate('/dashboard')
  }

  if (loading) {
    return (
      <div className="academic-information-page">
        <div className="academic-information-container">
          <p>Loading your academic information...</p>
        </div>
      </div>
    )
  }

  return (
    <div className="academic-information-page">
      <div className="academic-information-container">

        <div className="academic-information-header">
          <p className="academic-information-eyebrow">
            ACADEMIC SETUP
          </p>

          <h1>Complete your academic information</h1>

          <p>
            Provide your academic details so ClearPath can
            understand your current situation and generate
            meaningful recovery insights.
          </p>
        </div>

        {error && (
          <div className="login-message error">
            {error}
          </div>
        )}

        <div className="academic-progress-card">
          <div className="academic-progress-top">
            <div>
              <span>ACADEMIC SETUP</span>

              <h2>
                {completedSteps === 3
                  ? 'Setup complete'
                  : 'Complete your information'}
              </h2>
            </div>

            <strong>{completedSteps} / 3</strong>
          </div>

          <div className="academic-progress-bar">
            <div
              className="academic-progress-fill"
              style={{ width: `${progressPercentage}%` }}
            />
          </div>

          <p>
            {completedSteps === 3
              ? 'Your academic information is complete.'
              : 'Complete all academic information before entering your dashboard.'}
          </p>
        </div>

        <div className="academic-steps">

          {/* STEP 1 - PROFILE */}
          <div className={`academic-step ${completed.profile ? 'completed' : ''}`}>
            <div className="academic-step-number">
              {completed.profile ? '✓' : '1'}
            </div>

            <div className="academic-step-content">
              <div className="academic-step-title">
                <h3>Basic Academic Profile</h3>

                {completed.profile && (
                  <span className="academic-completed-badge">
                    Completed
                  </span>
                )}
              </div>

              <p>
                Your branch, current semester and CGPA
                have been saved successfully.
              </p>
            </div>
          </div>

          {/* STEP 2 - BACKLOG */}
          <div className={`academic-step ${completed.backlog ? 'completed' : ''}`}>
            <div className="academic-step-number">
              {completed.backlog ? '✓' : '2'}
            </div>

            <div className="academic-step-content">
              <div className="academic-step-title">
                <h3>Add Your Backlogs</h3>

                {completed.backlog && (
                  <span className="academic-completed-badge">
                    Completed
                  </span>
                )}
              </div>

              <p>
                Tell ClearPath which subjects you need to
                clear and how many attempts you have made.
              </p>

              <button
                className="academic-step-button"
                onClick={handleBacklog}
              >
                {completed.backlog ? 'Manage Backlogs' : 'Add Backlogs'}
              </button>
            </div>
          </div>

          {/* STEP 3 - EXAM ATTEMPTS */}
          <div className={`academic-step ${completed.examAttempt ? 'completed' : ''}`}>
            <div className="academic-step-number">
              {completed.examAttempt ? '✓' : '3'}
            </div>

            <div className="academic-step-content">
              <div className="academic-step-title">
                <h3>Record Exam Attempts</h3>

                {completed.examAttempt && (
                  <span className="academic-completed-badge">
                    Completed
                  </span>
                )}
              </div>

              <p>
                Add your examination attempts and marks so
                ClearPath can analyze your academic performance.
              </p>

              <button
                className="academic-step-button"
                onClick={handleExamAttempt}
              >
                {completed.examAttempt
                  ? 'Manage Exam Attempts'
                  : 'Add Exam Attempts'}
              </button>
            </div>
          </div>

        </div>

        <div className="academic-purpose-card">
          <div className="academic-purpose-icon">✦</div>

          <div>
            <h3>Why do we need this information?</h3>

            <p>
              ClearPath uses your academic information to
              calculate your performance, identify academic
              risks, understand backlogs and generate
              personalized recovery recommendations.
            </p>
          </div>
        </div>

        <div className="academic-information-footer">
          <button
            className="academic-dashboard-button"
            onClick={handleContinue}
            disabled={completedSteps !== 3}
          >
            {completedSteps === 3
              ? 'Continue to Dashboard'
              : 'Complete All Steps'}
          </button>

          <p>
            {completedSteps === 3
              ? 'Your academic setup is complete.'
              : 'Complete your backlog and exam attempt information to continue.'}
          </p>
        </div>

      </div>
    </div>
  )
}

export default AcademicInformation
