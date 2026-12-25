import { useCallback, useEffect, useState } from 'react'

const BASE = import.meta.env.VITE_API_URL || ''

export function getUser() {
  try { return JSON.parse(localStorage.getItem('user')) } catch { return null }
}

export function logout() {
  localStorage.removeItem('user')
  window.location.reload()
}

export async function api(path, method = 'GET', body) {
  const user = getUser()
  const headers = { 'Content-Type': 'application/json' }
  if (user) headers.Authorization = `Bearer ${user.token}`
  const res = await fetch(BASE + path, { method, headers, body: body && JSON.stringify(body) })
  if (res.status === 401 && user) logout() // session expired
  const data = res.status === 204 ? null : await res.json().catch(() => null)
  if (!res.ok) throw new Error(data?.message || `Request failed (${res.status}). Is the backend running?`)
  return data
}

// Loads a list and refreshes it every 5 seconds
export function useList(path) {
  const [state, setState] = useState({ path, data: [] })
  const [error, setError] = useState('')
  const reload = useCallback(() => {
    if (!path) return
    api(path)
      .then((data) => { setState({ path, data }); setError('') })
      .catch((e) => setError(e.message))
  }, [path])
  useEffect(() => {
    reload()
    const timer = setInterval(reload, 5000)
    return () => clearInterval(timer)
  }, [reload])
  // never show rows that belong to a previously selected path
  return [state.path === path ? state.data : [], reload, error]
}

// Runs a button action and shows its error
export function useAction() {
  const [message, setMessage] = useState('')
  const run = async (action) => {
    setMessage('')
    try { await action(); return true } catch (e) { setMessage(e.message); return false }
  }
  return [run, message]
}
