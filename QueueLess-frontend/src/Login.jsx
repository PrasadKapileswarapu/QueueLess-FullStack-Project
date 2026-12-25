import { useState } from 'react'
import { api, useAction } from './api.js'

export default function Login() {
  const [isRegister, setRegister] = useState(false)
  const [form, setForm] = useState({ name: '', email: '', password: '' })
  const [run, message] = useAction()
  const field = (key) => ({ value: form[key], required: true, onChange: (e) => setForm({ ...form, [key]: e.target.value }) })

  function submit(e) {
    e.preventDefault()
    run(async () => {
      const user = await api(isRegister ? '/api/auth/register' : '/api/auth/login', 'POST', form)
      localStorage.setItem('user', JSON.stringify(user))
      window.location.reload()
    })
  }

  return (
    <main className="narrow">
      <h1>QueueLess</h1>
      <form className="card" onSubmit={submit}>
        <h2>{isRegister ? 'Create account' : 'Login'}</h2>
        {isRegister && <input placeholder="Name" {...field('name')} />}
        <input type="email" placeholder="Email" {...field('email')} />
        <input type="password" placeholder="Password" minLength={isRegister ? 6 : undefined} {...field('password')} />
        <button>{isRegister ? 'Register' : 'Login'}</button>
        {message && <p className="error">{message}</p>}
        <button type="button" className="link" onClick={() => setRegister(!isRegister)}>
          {isRegister ? 'I already have an account' : 'New customer? Register'}
        </button>
      </form>
    </main>
  )
}
