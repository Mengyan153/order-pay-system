<script setup>
import { computed, ref } from 'vue'
import { ArrowRight, RefreshCw, ReceiptText, Wallet, Clock3, MailWarning } from 'lucide-vue-next'
import { api } from '../api'
import { useResource } from '../composables/useData'
import { money, orderStates, statusLabel } from '../utils/status'
import { distribution, series } from '../utils/dashboard'
import OrderTable from '../components/OrderTable.vue'
import LoadState from '../components/LoadState.vue'

const days = ref(7)
const { data, error, pending, reload } = useResource(signal => api.dashboard(days.value, signal), [days])
const ring = computed(() => distribution(data.value.summary, orderStates))
const orderLink = status => ({ path: '/admin/orders', query: { status } })
const stats = computed(() => {
  const get = status => data.value.summary.find(s => s.status === status)
  return [
    ['已支付金额', money(get('PAID')?.amount || 0), Wallet, orderLink('PAID')],
    ['全部订单', ring.value.total, ReceiptText, '/admin/orders'],
    ['待支付订单', get('PENDING')?.quantity || 0, Clock3, orderLink('PENDING')],
    ['失败通知', data.value.failed, MailWarning, { path: '/admin/notify', query: { status: 'FAIL' } }],
  ]
})
const metric = ref('quantity')
const trend = computed(() => series(data.value.start, days.value, data.value.trend))
const ceiling = computed(() => Math.max(1, ...trend.value.map(row => row[metric.value])))
const label = row => metric.value === 'paid' ? money(row.paid) : row.quantity + ' 单'
</script>

<template>
  <div class="page-head"><h1>经营概览</h1>
    <button class="btn" :disabled="pending" @click="reload"><RefreshCw :size="15" :class="{spin:pending}" />刷新数据</button>
  </div>
  <LoadState :pending="pending" :error="error" @retry="reload">
    <div class="stack">
      <div class="stats">
        <RouterLink class="card metric" v-for="[title,value,icon,to] of stats" :key="title" :to="to">
          <div class="row">{{ title }}<span><component :is="icon" :size="19" /></span></div>
          <strong class="num">{{ value }}</strong>
        </RouterLink>
      </div>
      <div class="charts">
        <section class="card padded trend">
          <div class="row"><h2>订单趋势</h2><select aria-label="统计周期" v-model.number="days"><option value="7">近 7 天</option><option value="30">近 30 天</option></select></div>
          <div class="metrics">
            <button :aria-pressed="metric === 'quantity'" @click="metric='quantity'">订单量</button>
            <button :aria-pressed="metric === 'paid'" @click="metric='paid'">已支付金额</button>
          </div>
          <div class="bars" :class="{ dense: days === 30 }">
            <button v-for="(r,i) of trend" :key="r.day" :aria-label="r.day + ' ' + label(r)">
              <em v-if="days === 7 && metric === 'quantity'" :style="{ bottom: (r[metric] / ceiling * 85) + '%' }">{{ r.quantity }}</em>
              <i :style="{ height: (r[metric] / ceiling * 85) + '%' }"></i>
              <span v-if="days===7 || i%6===0 || i===29">{{ r.day.slice(5).replace('-','/') }}</span>
              <b>{{ r.day.slice(5) }} · {{ label(r) }}</b>
            </button>
          </div>
          <small>按下单日期统计，已支付金额不含退款。</small>
        </section>
        <section class="card padded">
          <h2>订单状态分布</h2>
          <div class="mix">
            <div class="ring" :style="{ background:ring.fill }">
              <div><strong class="num">{{ ring.total }}</strong><small>全部订单</small></div>
            </div>
            <div class="legend">
              <RouterLink v-for="item of ring.items" :key="item.status" :to="orderLink(item.status)">
                <i :style="{background:item.color}"></i>{{ statusLabel(item.status) }}<b class="num">{{ item.quantity }}</b>
              </RouterLink>
            </div>
          </div>
        </section>
      </div>
      <section class="card records">
        <header class="section-head"><h2>最新订单</h2><RouterLink class="text-btn" to="/admin/orders">全部订单 <ArrowRight :size="16" /></RouterLink></header>
        <LoadState :empty="!data.recent.length" hint="还没有订单"><OrderTable :orders="data.recent" /></LoadState>
      </section>
    </div>
  </LoadState>
</template>

<style scoped>
.stats,.charts { display:grid; grid-template-columns:repeat(4,minmax(0,1fr)); gap:18px }
.metric { padding:17px 21px; --ink:#3861ef; --soft:#eaf0ff; color:var(--secondary) }
.metric:hover { border-color:var(--ink) }
.metric:nth-child(2) { --ink:#7f51d9; --soft:#f3edff }
.metric:nth-child(3) { --ink:#ce7915; --soft:#fff4dc }
.metric:nth-child(4) { --ink:#da4b64; --soft:#ffeff3 }
.metric span { display:grid; place-items:center; width:35px; height:35px; border-radius:11px; color:var(--ink); background:var(--soft) }
.metric strong,.ring strong { display:block; font-size:clamp(22px,2.1vw,32px); margin-top:4px; color:var(--text); overflow-wrap:anywhere }
.charts { grid-template-columns:minmax(0,1.45fr) minmax(346px,1fr) }
.trend select,.metrics button { border-radius:7px; padding:5px 10px; border:1px solid var(--line); background:white; color:var(--secondary); font-size:13px }
.metrics { display:flex; gap:6px; margin:12px 0 4px }
.metrics button { border-color:transparent }
.metrics button[aria-pressed=true] { background:var(--tint); color:var(--primary) }
.bars { display:flex; height:138px; margin:12px 0 34px; border-bottom:1px solid var(--line); background:repeating-linear-gradient(#edf1f9 0 1px,transparent 1px 25%) }
.bars button { position:relative; display:flex; flex:1; justify-content:center; align-items:flex-end }
.bars i { width:min(54%,36px); min-height:2px; background:linear-gradient(#4167ff,#adc6ff); border-radius:5px 5px 0 0 }
.bars em { position:absolute; font:600 12px "Segoe UI",sans-serif; color:var(--secondary); margin-bottom:4px }
.bars span { position:absolute; top:105%; color:var(--muted); font-size:12px }
.bars b { display:none; position:absolute; z-index:1; bottom:86%; background:#18294a; color:white; padding:6px 9px; border-radius:6px; font-size:12px; white-space:nowrap }
.bars button:nth-child(-n+5) b { left:0 }
.bars button:nth-last-child(-n+5) b { right:0; left:auto }
.bars button:is(:hover,:focus) b { display:block }
.bars button:is(:hover,:focus) i { background:#3055dd }
.mix { display:flex; align-items:center; justify-content:space-evenly; gap:8%; margin-top:28px }
.ring { display:grid; place-items:center; width:49%; max-width:188px; aspect-ratio:1; border-radius:50% }
.ring div { display:grid; align-content:center; text-align:center; width:74%; height:74%; background:white; border-radius:50% }
.legend { flex:1 }
.legend a { display:flex; gap:8px; align-items:center; padding:7px 0; color:var(--secondary); font-size:13px }
.legend i { width:9px; height:9px; border-radius:50% }
.legend b { margin-left:auto }
.legend a:hover { color:var(--primary) }
@media(max-width:1040px){.charts{grid-template-columns:1fr 1fr}.metric{padding:13px}.stats{gap:10px}}
@media(max-width:940px){.charts{grid-template-columns:1fr}.stats{grid-template-columns:1fr 1fr}.mix{margin-top:12px}}
@media(max-width:520px){.metric{font-size:12px}.metric span{height:28px;width:28px}.metric .row{gap:3px}.metric strong{font-size:20px}.bars span{font-size:10px}}
</style>
