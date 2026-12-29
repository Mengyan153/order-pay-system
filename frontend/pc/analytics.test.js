import test from 'node:test'
import assert from 'node:assert/strict'
import { series,distribution } from './analytics.js'

test('trend keeps missing dates at zero through a year boundary',()=>{
  const values=series({start:'2026-12-30',trend:[{day:'2027-01-01',quantity:1,paid:75.65}]},7)
  assert.equal(values.length,7)
  assert.equal(values[0].quantity,0)
  assert.equal(values[2].paid,75.65)
  assert.equal(values[6].day,'2027-01-05')
})
test('empty dashboard has no invented segments',()=>{
  const {rows,total}=distribution([],['PENDING','PAID'])
  assert.equal(total,0)
  assert.ok(rows.every(r=>r.start===0 && r.end===0))
})
test('unpopulated statuses preserve the order and total of the distribution',()=>{
  const {rows,total}=distribution([{status:'PAID',quantity:3,amount:50},{status:'CLOSED',quantity:1}],['CLOSED','PENDING','PAID'])
  assert.equal(total,4)
  assert.deepEqual(rows.map(r=>[r.start,r.end]),[[0,25],[25,25],[25,100]])
  assert.equal(rows[2].amount,50)
})
