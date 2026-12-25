import { useState } from 'react'
import { api, useAction, useList } from './api.js'
import Table from './Table.jsx'

const today = () => {
  const d = new Date()
  return new Date(d - d.getTimezoneOffset() * 60000).toISOString().slice(0, 10)
}

export default function Customer() {
  const [services, , servicesError] = useList('/api/services')
  const [mine, reload, mineError] = useList('/api/appointments/my')
  const [date, setDate] = useState(today())
  const [run, message] = useAction()

  const book = (serviceId) => run(async () => {
    await api('/api/appointments', 'POST', { serviceId, date })
    reload()
  })
  const cancel = (id) => window.confirm('Cancel this appointment?') && run(async () => {
    await api(`/api/appointments/${id}/cancel`, 'PUT')
    reload()
  })

  return (
    <>
      <p className="error">{message || servicesError || mineError}</p>
      <h2>Book an appointment</h2>
      <label>Date <input type="date" value={date} min={today()} onChange={(e) => setDate(e.target.value)} /></label>
      <div className="grid">
        {services.map((s) => (
          <div className="card" key={s.id}>
            <h3>{s.name}</h3>
            <p>{s.description}</p>
            <small>About {s.durationMinutes} minutes</small>
            <button onClick={() => book(s.id)}>Get token</button>
          </div>
        ))}
      </div>
      <h2>My appointments</h2>
      <Table
        head={['Token', 'Service', 'Date', 'Status', 'Queue', '']}
        rows={mine.map((a) => [
          a.id,
          <b>#{a.tokenNumber}</b>,
          a.serviceName,
          a.date,
          a.status,
          a.peopleAhead == null ? '-' :
            `${a.peopleAhead} ahead, about ${a.estimatedWaitMinutes} min${a.nowServing ? `, now serving #${a.nowServing}` : ''}`,
          a.status === 'WAITING' && <button onClick={() => cancel(a.id)}>Cancel</button>,
        ])}
      />
    </>
  )
}
