import { useState } from 'react'
import { api, useAction, useList } from './api.js'
import Table from './Table.jsx'

export default function Staff() {
  const [services, , servicesError] = useList('/api/services')
  const [selected, setSelected] = useState('')
  const serviceId = selected || services[0]?.id
  const [queue, reload, queueError] = useList(serviceId ? `/api/queue/${serviceId}` : null)
  const [run, message] = useAction()

  const current = queue.find((a) => a.status === 'CALLED')
  const waiting = queue.filter((a) => a.status === 'WAITING')
  const act = (path, method, body) => run(async () => {
    await api(path, method, body)
    reload()
  })
  const finish = (status) => act(`/api/queue/appointments/${current.id}/status`, 'PUT', { status })

  return (
    <>
      <p className="error">{message || servicesError || queueError}</p>
      <label>Service{' '}
        <select value={serviceId || ''} onChange={(e) => setSelected(e.target.value)}>
          {services.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
        </select>
      </label>
      <div className="card">
        <h2>{current ? `Now serving #${current.tokenNumber} – ${current.customerName}` : 'No one is being served'}</h2>
        {current ? (
          <div>
            <button onClick={() => finish('COMPLETED')}>Completed</button>{' '}
            <button className="danger" onClick={() => finish('NO_SHOW')}>No show</button>
          </div>
        ) : (
          <button disabled={!waiting.length} onClick={() => act(`/api/queue/${serviceId}/next`, 'POST')}>Call next</button>
        )}
      </div>
      <h2>Waiting today ({waiting.length})</h2>
      <Table head={['Token', 'Customer']} empty="No customers are waiting."
        rows={waiting.map((a) => [a.id, `#${a.tokenNumber}`, a.customerName])} />
    </>
  )
}
