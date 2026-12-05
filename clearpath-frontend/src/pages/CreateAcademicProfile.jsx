
import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../api/axios'

const branches = [
  'Artificial Intelligence & Data Science',
  'Chemical Engineering',
  'Civil Engineering',
  'Computer Engineering',
  'Computer Science & Engineering',
  'Computer Science & Engineering (Data Science)',
  'Computer Science & Information Technology',
  'Electrical Engineering',
  'Electrical Engineering (Electronics & Power)',
  'Electronics & Computer Engineering',
  'Electronics & Telecommunication Engineering',
  'Information Technology',
  'Mechanical Engineering',
]

function CreateAcademicProfile() {
  const navigate = useNavigate()

  const [branch, setBranch] = useState('')
  const [currentSemester, setCurrentSemester] = useState('')
  const [cgpa, setCgpa] = useState('')

  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')

    if (!branches.includes(branch)) {
      setError('Please select a valid engineering branch.')
      return
    }

    if (
      !currentSemester ||
      Number(currentSemester) < 1 ||
      Number(currentSemester) > 8
    ) {
      setError('Please select a valid semester.')
      return
    }

    if (
      cgpa === '' ||
      Number(cgpa) < 0 ||
      Number(cgpa) > 10
    ) {
      setError('CGPA must be between 0 and 10.')
      return
    }

    setLoading(true)

    try {
      const response = await api.post('/api/student/profile', {
        branch,
        currentSemester: Number(currentSemester),
        cgpa: Number(cgpa),
      })

      if (response.data.success) {
        navigate('/dashboard')
      } else {
        setError(
          response.data.message || 'Unable to create academic profile.'
        )
      }
    } catch (err) {
      console.error('Academic profile creation error:', err)

      setError(
        err.response?.data?.message ||
        'Unable to create academic profile. Please try again.'
      )
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="profile-setup-page">
      <div className="profile-setup-card">

        <div className="profile-setup-heading">
          <h2>Complete Your Academic Profile</h2>
          <p>
            Tell us about your academic background to get started
            with ClearPath.
          </p>
        </div>

        <form onSubmit={handleSubmit} className="login-form">

          <div className="form-group">
            <label htmlFor="branch">Branch</label>

            <select
              id="branch"
              value={branch}
              onChange={(e) => setBranch(e.target.value)}
              required
            >
              <option value="">Select your engineering branch</option>

              {branches.map((item) => (
                <option key={item} value={item}>
                  {item}
                </option>
              ))}
            </select>
          </div>

          <div className="form-group">
            <label htmlFor="semester">Current Semester</label>

            <select
              id="semester"
              value={currentSemester}
              onChange={(e) => setCurrentSemester(e.target.value)}
              required
            >
              <option value="">Select your semester</option>

              {[1, 2, 3, 4, 5, 6, 7, 8].map((semester) => (
                <option key={semester} value={semester}>
                  Semester {semester}
                </option>
              ))}
            </select>
          </div>

          <div className="form-group">
            <label htmlFor="cgpa">Current CGPA</label>

            <input
              id="cgpa"
              type="number"
              min="0"
              max="10"
              step="0.01"
              value={cgpa}
              onChange={(e) => setCgpa(e.target.value)}
              placeholder="Enter your CGPA"
              required
            />
          </div>

          {error && (
            <div className="login-message error">
              {error}
            </div>
          )}

          <button
            type="submit"
            className="login-button"
            disabled={loading}
          >
            {loading ? 'Saving Profile...' : 'Save Academic Profile'}
          </button>

        </form>
      </div>
    </div>
  )
}

export default CreateAcademicProfile
