
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import axios from 'axios'
import api from '../api/axios'

function ExamAttempts() {
  const navigate = useNavigate()

  const [subjects, setSubjects] = useState([])
  const [subjectsLoading, setSubjectsLoading] = useState(true)

  const [formData, setFormData] = useState({
    subjectId: '',
    attemptNumber: 1,
    internalMarks: '',
    externalMarks: '',
  })

  const [loading, setLoading] = useState(false)
  const [message, setMessage] = useState('')
  const [messageType, setMessageType] = useState('')

  // Load available subjects using the shared Axios instance
  useEffect(() => {
    const fetchSubjects = async () => {
      try {
        setSubjectsLoading(true)

        const response = await api.get('/api/subjects')

        if (response.data?.success) {
          setSubjects(response.data.data || [])
        } else {
          setMessage(
            response.data?.message || 'Unable to load subjects.'
          )
          setMessageType('error')
        }
      } catch (error) {
        console.error('Subject loading error:', error)

        setMessage(
          error.response?.data?.message ||
          'Unable to load subjects. Please try again.'
        )
        setMessageType('error')
      } finally {
        setSubjectsLoading(false)
      }
    }

    fetchSubjects()
  }, [])

  const handleChange = (e) => {
    const { name, value } = e.target

    setFormData((prev) => ({
      ...prev,
      [name]: value,
    }))
  }

  const handleSubmit = async (e) => {
    e.preventDefault()

    setMessage('')
    setMessageType('')

    if (!formData.subjectId) {
      setMessage('Please select a subject.')
      setMessageType('error')
      return
    }

    if (
      !formData.attemptNumber ||
      Number(formData.attemptNumber) < 1
    ) {
      setMessage('Attempt number must be at least 1.')
      setMessageType('error')
      return
    }

    if (
      formData.internalMarks === '' ||
      Number(formData.internalMarks) < 0
    ) {
      setMessage('Please enter valid internal marks.')
      setMessageType('error')
      return
    }

    if (
      formData.externalMarks === '' ||
      Number(formData.externalMarks) < 0
    ) {
      setMessage('Please enter valid external marks.')
      setMessageType('error')
      return
    }

    try {
      setLoading(true)

      const token = localStorage.getItem('token')

      const response = await axios.post(
        'http://localhost:8080/api/student/exam-attempts',
        {
          subjectId: Number(formData.subjectId),
          attemptNumber: Number(formData.attemptNumber),
          internalMarks: Number(formData.internalMarks),
          externalMarks: Number(formData.externalMarks),
        },
        {
          headers: {
            Authorization: `Bearer ${token}`,
            'Content-Type': 'application/json',
          },
        }
      )

      console.log('Exam attempt response:', response.data)

      if (response.data?.success) {
        setMessage(
          response.data?.message ||
          'Exam attempt recorded successfully.'
        )

        setMessageType('success')

        // Mark exam attempts as completed only after successful save
        localStorage.setItem('examAttemptCompleted', 'true')

        // Clear form after successful submission
        setFormData({
          subjectId: '',
          attemptNumber: 1,
          internalMarks: '',
          externalMarks: '',
        })
      } else {
        setMessage(
          response.data?.message ||
          'Unable to record exam attempt.'
        )

        setMessageType('error')
      }
    } catch (error) {
      console.error('Exam attempt error:', error)

      setMessage(
        error.response?.data?.message ||
        'Unable to record exam attempt.'
      )

      setMessageType('error')
    } finally {
      setLoading(false)
    }
  }

  // Return to Academic Information
  const handleContinue = () => {
    navigate('/academic-information')
  }

  return (
    <div className="exam-attempts-page">

      {/* HEADER */}
      <div className="exam-attempts-header">
        <div>
          <p className="exam-attempts-eyebrow">
            ACADEMIC PERFORMANCE
          </p>

          <h1>Exam Attempts</h1>

          <p>
            Record your examination attempts and marks so
            ClearPath can analyze your academic performance.
          </p>
        </div>

        <div className="exam-attempts-summary">
          <span>EXAM RECORD</span>
          <strong>Track your performance</strong>
        </div>
      </div>

      {/* MAIN CONTENT */}
      <div className="exam-attempts-content">

        {/* FORM CARD */}
        <div className="exam-attempt-card">

          <div className="exam-attempt-card-header">
            <div>
              <h2>Record an exam attempt</h2>

              <p>
                Enter the marks obtained in an examination
                attempt for a subject.
              </p>
            </div>

            <div className="exam-attempt-icon">
              ✓
            </div>
          </div>

          <form
            onSubmit={handleSubmit}
            className="exam-attempt-form"
          >

            {/* SUBJECT DROPDOWN */}
            <div className="exam-attempt-form-group">

              <label htmlFor="subjectId">
                Select Subject
              </label>

              <select
                id="subjectId"
                name="subjectId"
                className="exam-attempt-select"
                value={formData.subjectId}
                onChange={handleChange}
                required
                disabled={
                  subjectsLoading ||
                  subjects.length === 0
                }
              >
                <option value="">
                  {subjectsLoading
                    ? 'Loading subjects...'
                    : subjects.length === 0
                      ? 'No subjects available'
                      : 'Choose a subject'}
                </option>

                {subjects.map((subject) => (
                  <option
                    key={subject.id}
                    value={subject.id}
                  >
                    {subject.subjectCode} - {subject.subjectName}
                    {' '}(Semester {subject.semester})
                  </option>
                ))}
              </select>

              <span className="exam-attempt-help">
                {subjectsLoading
                  ? 'Please wait while subjects are loading.'
                  : subjects.length === 0
                    ? 'No subjects were returned by the server.'
                    : 'Select the subject for this examination attempt.'}
              </span>

            </div>

            {/* ATTEMPT NUMBER */}
            <div className="exam-attempt-form-group">

              <label htmlFor="attemptNumber">
                Attempt Number
              </label>

              <input
                id="attemptNumber"
                name="attemptNumber"
                type="number"
                min="1"
                value={formData.attemptNumber}
                onChange={handleChange}
                required
              />

              <span className="exam-attempt-help">
                Enter the examination attempt number.
              </span>

            </div>

            {/* MARKS ROW */}
            <div className="exam-marks-row">

              {/* INTERNAL MARKS */}
              <div className="exam-attempt-form-group">

                <label htmlFor="internalMarks">
                  Internal Marks
                </label>

                <input
                  id="internalMarks"
                  name="internalMarks"
                  type="number"
                  min="0"
                  value={formData.internalMarks}
                  onChange={handleChange}
                  placeholder="e.g. 10"
                  required
                />

                <span className="exam-attempt-help">
                  Marks obtained in internal assessment.
                </span>

              </div>

              {/* EXTERNAL MARKS */}
              <div className="exam-attempt-form-group">

                <label htmlFor="externalMarks">
                  External Marks
                </label>

                <input
                  id="externalMarks"
                  name="externalMarks"
                  type="number"
                  min="0"
                  value={formData.externalMarks}
                  onChange={handleChange}
                  placeholder="e.g. 40"
                  required
                />

                <span className="exam-attempt-help">
                  Marks obtained in external examination.
                </span>

              </div>

            </div>

            {/* MESSAGE */}
            {message && (
              <div
                className={`exam-attempt-message ${messageType}`}
              >
                {message}
              </div>
            )}

            {/* SUBMIT */}
            <button
              type="submit"
              className="exam-attempt-submit"
              disabled={
                loading ||
                subjectsLoading ||
                subjects.length === 0
              }
            >
              {loading
                ? 'Recording attempt...'
                : 'Record Exam Attempt'}
            </button>

          </form>

        </div>

        {/* INFORMATION CARD */}
        <div className="exam-attempt-card exam-attempt-info-card">

          <div className="exam-attempt-card-header">
            <div>
              <h2>Why record exam attempts?</h2>

              <p>
                Your examination history helps ClearPath
                understand your academic performance.
              </p>
            </div>
          </div>

          <div className="exam-attempt-info-list">

            <div className="exam-attempt-info-item">
              <span className="exam-info-number">
                01
              </span>

              <div>
                <h3>Track your attempts</h3>

                <p>
                  Keep a record of how many times you have
                  appeared for a subject.
                </p>
              </div>
            </div>

            <div className="exam-attempt-info-item">
              <span className="exam-info-number">
                02
              </span>

              <div>
                <h3>Record your marks</h3>

                <p>
                  Add your internal and external examination
                  marks for better academic analysis.
                </p>
              </div>
            </div>

            <div className="exam-attempt-info-item">
              <span className="exam-info-number">
                03
              </span>

              <div>
                <h3>Improve your insights</h3>

                <p>
                  ClearPath can use your performance data
                  to generate meaningful recommendations.
                </p>
              </div>
            </div>

          </div>

        </div>

      </div>

      {/* CONTINUE */}
      <div className="exam-attempts-footer">

        <button
          type="button"
          className="exam-attempt-continue"
          onClick={handleContinue}
        >
          Continue to Academic Information
        </button>

        <p>
          You can continue managing your examination
          records from the dashboard.
        </p>

      </div>

    </div>
  )
}

export default ExamAttempts
