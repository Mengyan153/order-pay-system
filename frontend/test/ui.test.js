import { series, distribution } from '../src/utils/dashboard.js'
import test from 'node:test'
import assert from 'node:assert/strict'
import { best, canClose, checkoutLink, date, isCard, isPhone, money, savings } from '../src/utils/status.js'

test('the cheapest eligible offer is used from the sorted catalog', () => {
  const item = { price: 199, offers: [
    { eligible: false, payAmount: 149 }, { eligible: true, payAmount: 169.15 },
    { eligible: true, payAmount: 179 },
  ] }
  assert.equal(best(item), item.offers[1])
  assert.equal(best({ price: 100, offers: [] }), null)
  assert.equal(best({ price: 100, offers: [{ eligible: true, payAmount: 100 }] }), null)
})
test('money rounds at the cent boundary', () => {
  assert.equal(savings(199, 169.15), 29.85)
  assert.equal(savings(89, 80.1), 8.9)
  assert.equal(money(1234.5), '¥1,234.50')
  assert.equal(money(0), '¥0.00')
})
test('invalid or unmasked partial fields are not submitted', () => {
  assert.ok(isPhone('13900009999'))
  assert.ok(!isPhone('10900009999'))
  assert.ok(!isPhone('139****9999'))
  for (let n = 15; n <= 20; n++) assert.equal(isCard('8'.repeat(n)), n >= 16 && n <= 19)
  assert.equal(isCard('6222********8888'), false)
})
test('payment links and actions reflect order state', () => {
  assert.deepEqual(checkoutLink('O123'), { name: 'checkout', query: { orderNo: 'O123' } })
  assert.ok(canClose('PENDING') && canClose('PAYING'))
  for (const state of ['CLOSED', 'PAID', 'REFUNDED', 'REFUNDING']) assert.equal(canClose(state), false)
  assert.equal(date('2026-01-01T13:24:05.433'), '2026-01-01 13:24:05')
  assert.equal(date(null), '—')
})

test('trend fills gaps across year boundaries without changing dates', () => {
  const rows = series('2025-12-31', 3, [{ day: '2026-01-01', quantity: 2, paid: 12 }])
  assert.deepEqual(rows.map(s => s.day), ['2025-12-31', '2026-01-01', '2026-01-02'])
  assert.deepEqual(rows.map(s => s.paid), [0, 12, 0])
})
test('empty distributions and zero count states are supported', () => {
  const states = ['PENDING', 'PAID']
  assert.equal(distribution([], states).total, 0)
  const ring = distribution([{status:'PAID',quantity:3}], states)
  assert.deepEqual(ring.items.map(i => i.quantity), [0, 3])
  assert.match(ring.fill, /100%/)
})
