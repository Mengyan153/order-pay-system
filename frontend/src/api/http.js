const base = (import.meta.env.VITE_API_BASE || '/api').replace(/\/$/, '')

function clientKey() {
  const key = localStorage.getItem('paysafe.customer')
  if (/^[0-9a-f]{64}$/.test(key)) return key
  const bytes = crypto.getRandomValues(new Uint8Array(32))
  const next = Array.from(bytes, b => b.toString(16).padStart(2, '0')).join('')
  localStorage.setItem('paysafe.customer', next)
  return next
}

export async function request(path, { method = 'GET', body, params, signal } = {}) {
  const admin = location.pathname.startsWith('/admin') && !['/session','/session/login'].includes(path)
  const headers = admin ? { 'X-Portal': 'admin' } : { 'X-Client-Key': clientKey() }
  const query = params ? '?' + new URLSearchParams(params) : ''
  const timeout = AbortSignal.timeout(15000)
  let response
  try {
    response = await fetch(base + path + query, {
      method,
      credentials: 'include',
      signal: signal ? AbortSignal.any([signal, timeout]) : timeout,
      headers: { ...headers, ...(body && { 'Content-Type': 'application/json' }) },
      body: body && JSON.stringify(body),
    })
  } catch (error) {
    if (signal?.aborted) throw error
    if (timeout.aborted) throw new Error('响应超时，请先刷新确认最新状态')
    throw new Error('无法连接订单服务，请检查网络或服务状态')
  }
  if (response.status === 401 && admin) {
    window.dispatchEvent(new Event('session-expired'))
    throw new Error('管理会话已过期，请重新登录')
  }
  if (!response.ok) throw new Error('服务暂时不可用，请检查后端连接')
  const result = await response.json().catch(() => null)
  if (result?.code !== 0) throw new Error(result?.message || '无法读取数据，请检查服务版本')
  return result.data
}
