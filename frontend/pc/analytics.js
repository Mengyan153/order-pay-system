export function series({start,trend},days) {
  const points = new Map(trend.map(row=>[row.day,row]))
  const cursor = new Date(start+'T00:00:00Z')
  return Array.from({length:days},()=>{
    const day=cursor.toISOString().slice(0,10)
    cursor.setUTCDate(cursor.getUTCDate()+1)
    return points.get(day) || {day,paid:0,quantity:0}
  })
}
export function distribution(summary,states) {
  const total=summary.reduce((n,r)=>n+r.quantity,0)
  let end=0
  const rows=states.map(status=>{
    const row=summary.find(r=>r.status===status)
    const start=end
    const quantity=row?.quantity || 0
    end+=total?100*quantity/total:0
    return {status,quantity,start,end,amount:row?.amount || 0}
  })
  return {total,rows}
}
