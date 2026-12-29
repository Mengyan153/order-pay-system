const states = {
  PENDING: ['待支付', 'amber'], PAYING: ['支付中', 'blue'], PAID: ['已支付', 'green'],
  REFUNDING: ['退款中', 'purple'], REFUNDED: ['已退款', 'purple'], CLOSED: ['已关闭', 'gray'],
  INIT: ['待确认', 'blue'], SUCCESS: ['成功', 'green'], FAIL: ['失败', 'red'],
}
export const orderStates = ['PENDING', 'PAYING', 'PAID', 'REFUNDING', 'REFUNDED', 'CLOSED']
export const channels = {
  WECHAT: '微信支付', ALIPAY: '支付宝', BANK: '银行卡', DCEP: '数字人民币',
  INBOX: '站内信', EMAIL: '邮件', SMS: '短信',
}
export const channelLabel = channel => channels[channel] || channel || '—'
export const statusLabel = status => states[status]?.[0] || status || '—'
export const tone = status => states[status]?.[1] || 'gray'
export const canClose = status => ['PENDING', 'PAYING'].includes(status)
export const checkoutLink = orderNo => ({ name: 'checkout', query: { orderNo } })
export const isPhone = value => /^1[3-9]\d{9}$/.test(value)
export const isCard = value => /^\d{16,19}$/.test(value)
export const date = value => value ? value.replace('T', ' ').slice(0, 19) : '—'
const decimal = new Intl.NumberFormat('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
export const amount = value => decimal.format(value)
export const money = value => '¥' + amount(value)
export const savings = (price, payAmount) => (Math.round(price * 100) - Math.round(payAmount * 100)) / 100
export const best = item => item.offers.find(offer => offer.eligible && offer.payAmount < item.price) ?? null
export const ruleName = name => name?.replace('全场85折', '全场8.5折').replace('全场', '全场 ')
export const lastOrder = () => sessionStorage.getItem('currentOrderNo') || ''
export const remember = orderNo => sessionStorage.setItem('currentOrderNo', orderNo)
