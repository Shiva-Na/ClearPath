import Register from './pages/Register'
import { Routes, Route, Navigate } from 'react-router-dom'
import './App.css'
import AcademicInformation from './pages/AcademicInformation'
import Sidebar from './components/Sidebar'
import Navbar from './components/Navbar'

import Login from './pages/Login'
import Dashboard from './pages/Dashboard'
import Analytics from './pages/Analytics'
import Backlogs from './pages/Backlogs'
import ExamAttempts from './pages/ExamAttempts'
import Notifications from './pages/Notifications'
import Profile from './pages/Profile'
import CreateAcademicProfile from './pages/CreateAcademicProfile'
function App() {
  return (
    <Routes>

      {/* Login */}
      <Route path="/login" element={<Login />} />

      <Route path="/register" element={<Register />} />

      {/* Main application */}
      <Route
        path="/*"
        element={
          <div className="app-layout">

            <Sidebar />

            <div className="main-section">

              <Navbar />

              <main className="page-content">
                <Routes>
                  <Route path="/" element={<Navigate to="/dashboard" replace />} />
                  <Route path="/dashboard" element={<Dashboard />} />
                  <Route path="/analytics" element={<Analytics />} />
                  <Route path="/backlogs" element={<Backlogs />} />
                  <Route path="/exam-attempts" element={<ExamAttempts />} />
                  <Route path="/notifications" element={<Notifications />} />
                  <Route path="/profile" element={<Profile />} />
                  <Route path="/academic-information" element={<AcademicInformation />} />
                  <Route path="/create-academic-profile"element={<CreateAcademicProfile />}/>
                </Routes>
              </main>

            </div>

          </div>
        }
      />

    </Routes>
  )
}

export default App