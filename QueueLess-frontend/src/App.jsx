import Login from './Login.jsx'
import Customer from './Customer.jsx'
import Staff from './Staff.jsx'
import Admin from './Admin.jsx'
import { getUser, logout } from './api.js'

export default function App() {
  const user = getUser()
  if (!user) return <Login />
  const Dashboard = { CUSTOMER: Customer, STAFF: Staff, ADMIN: Admin }[user.role]
  return (
    <>
      <header>
        <strong>QueueLess</strong>
        <span>{user.name} ({user.role})</span>
        <button onClick={logout}>Logout</button>
      </header>
      <main><Dashboard /></main>
    </>
  )
}
