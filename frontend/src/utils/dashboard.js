export function series(start, days, trend) {
  const rows = new Map(trend.map(row => [row.day, row]))
  const date = new Date(start + 'T00:00:00Z')
  return Array.from({ length: days }, () => {
    const day = date.toISOString().slice(0, 10)
    date.setUTCDate(date.getUTCDate() + 1)
    return rows.get(day) ?? { day, quantity: 0, paid: 0 }
  })
}

export function distribution(summary, states) {
  const colors = ['#fab347','#4a9cfc','#395ef7','#be83fb','#9063ee','#c7d1e5']
  const total = summary.reduce((n, s) => n + s.quantity, 0)
  let current = 0
  const items = states.map((status, i) => {
    const quantity = summary.find(s => s.status === status)?.quantity ?? 0
    const from = current
    current += total ? quantity * 100 / total : 0
    return { status, quantity, color: colors[i], arc: colors[i] + ' ' + from + '% ' + current + '%' }
  })
  return { total, items, fill: total ? 'conic-gradient(' + items.map(s => s.arc).join(',') + ')' : '#edf0f8' }
}
