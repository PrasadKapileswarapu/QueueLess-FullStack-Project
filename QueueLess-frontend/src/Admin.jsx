import { useState } from 'react'
import { api, useAction, useList } from './api.js'
import Table from './Table.jsx'
import Staff from './Staff.jsx'

const TABS = ['Services', 'Customers', 'Appointments', 'Staff', 'Queue']

export default function Admin() {
  const [tab, setTab] = useState(TABS[0])
  return (
    <>
      <nav>{TABS.map((t) => <button key={t} className={t === tab ? '' : 'link'} onClick={() => setTab(t)}>{t}</button>)}</nav>
      {tab === 'Services' && <Services />}
      {tab === 'Customers' && <Customers />}
      {tab === 'Appointments' && <Appointments />}
      {tab === 'Staff' && <StaffAccounts />}
      {tab === 'Queue' && <Staff />}
    </>
  )
}

const blankService = { name: '', description: '', durationMinutes: 10 }

function Services() {
  const [services, reload, error] = useList('/api/services')
  const [form, setForm] = useState(blankService)
  const [run, message] = useAction()
  const field = (key) => ({ value: form[key] ?? '', onChange: (e) => setForm({ ...form, [key]: e.target.value }) })

  function save(e) {
    e.preventDefault()
    run(async () => {
      await api(form.id ? `/api/services/${form.id}` : '/api/services', form.id ? 'PUT' : 'POST', form)
      setForm(blankService)
      reload()
    })
  }
  const remove = (id) => window.confirm('Delete this service?') && run(async () => {
    await api(`/api/services/${id}`, 'DELETE')
    reload()
  })

  return (
    <>
      <form className="card" onSubmit={save}>
        <h2>{form.id ? 'Edit service' : 'Add service'}</h2>
        <input placeholder="Name" required {...field('name')} />
        <input placeholder="Description" {...field('description')} />
        <label>Minutes <input type="number" min="1" max="480" required {...field('durationMinutes')} /></label>
        <button>Save</button>
        {form.id && <button type="button" className="link" onClick={() => setForm(blankService)}>Cancel edit</button>}
      </form>
      <p className="error">{message || error}</p>
      <Table head={['Name', 'Description', 'Minutes', '']}
        rows={services.map((s) => [s.id, s.name, s.description, s.durationMinutes, <>
          <button onClick={() => setForm(s)}>Edit</button>{' '}
          <button className="danger" onClick={() => remove(s.id)}>Delete</button>
        </>])} />
    </>
  )
}

function Customers() {
  const [customers, , error] = useList('/api/admin/customers')
  return (
    <>
      <p className="error">{error}</p>
      <Table head={['Name', 'Email']} rows={customers.map((c) => [c.id, c.name, c.email])} />
    </>
  )
}

function Appointments() {
  const [list, , error] = useList('/api/admin/appointments')
  return (
    <>
      <p className="error">{error}</p>
      <Table head={['Date', 'Service', 'Token', 'Customer', 'Status']}
        rows={list.map((a) => [a.id, a.date, a.serviceName, `#${a.tokenNumber}`, a.customerName, a.status])} />
    </>
  )
}

const blankStaff = { name: '', email: '', password: '' }

function StaffAccounts() {
  const [staff, reload, error] = useList('/api/admin/staff')
  const [form, setForm] = useState(blankStaff)
  const [run, message] = useAction()
  const field = (key) => ({ value: form[key], required: true, onChange: (e) => setForm({ ...form, [key]: e.target.value }) })

  function add(e) {
    e.preventDefault()
    run(async () => {
      await api('/api/admin/staff', 'POST', form)
      setForm(blankStaff)
      reload()
    })
  }
  const toggle = (s) => run(async () => {
    await api(`/api/admin/staff/${s.id}/active`, 'PUT', { active: !s.active })
    reload()
  })

  return (
    <>
      <form className="card" onSubmit={add}>
        <h2>Add staff</h2>
        <input placeholder="Name" {...field('name')} />
        <input type="email" placeholder="Email" {...field('email')} />
        <input type="password" placeholder="Password (min 6)" minLength={6} {...field('password')} />
        <button>Add</button>
      </form>
      <p className="error">{message || error}</p>
      <Table head={['Name', 'Email', 'Status', '']}
        rows={staff.map((s) => [s.id, s.name, s.email, s.active ? 'Active' : 'Disabled',
          <button onClick={() => toggle(s)}>{s.active ? 'Disable' : 'Enable'}</button>])} />
    </>
  )
}
