import { request } from './http'

const post = (path, body, params) => request(path, { method: 'POST', body, params })
const id = encodeURIComponent

export const api = {
  session: signal => request('/session', { signal }),
  login: password => post('/session/login', { password }),
  logout: () => post('/session/logout'),
  me: signal => request('/auth/me', { signal }),
  register: body => post('/auth/register', body),
  loginUser: body => post('/auth/login', body),
  logoutUser: () => post('/auth/logout'),
  dashboard: (days, signal) => request('/order/dashboard', { params: { days }, signal }),
  recent: signal => request('/order/list', { params: { limit: 5 }, signal }),
  summary: signal => request('/order/summary', { signal }),
  catalog: signal => request('/order/catalog', { signal }),
  quote: values => post('/order/quote', values),
  create: order => post('/order/create', order),
  page: (module, params, signal) => request('/' + module + '/page', { params, signal }),
  detail: (orderNo, signal) => request('/order/detail/' + id(orderNo), { signal }),
  channels: signal => request('/order/channels', { signal }),
  pay: payment => post('/order/pay', payment),
  confirm: ({ orderNo, tradeNo, channel }) => post('/pay/callback/mock-success', { orderNo, tradeNo, channel }),
  reject: ({ orderNo, tradeNo, channel }) => post('/pay/callback/mock-fail', { orderNo, tradeNo, channel }),
  refund: orderNo => post('/order/refund/' + id(orderNo)),
  close: orderNo => post('/order/close/' + id(orderNo)),
  rules: signal => request('/promo/list', { signal }),
  toggle: (ruleId, enabled) => post('/promo/toggle/' + ruleId, { enabled }),
  mockFail: orderNo => post('/notify/mock-fail', null, { orderNo, channel: 'SMS' }),
  smsFault: signal => request('/notify/sms-fault', { signal }),
  setSmsFault: enabled => post('/notify/sms-fault', { enabled }),
  retry: notifyId => post('/notify/retry/' + notifyId),
  retryAll: () => post('/notify/retry-failed'),
}
