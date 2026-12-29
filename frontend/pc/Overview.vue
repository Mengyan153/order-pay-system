<script setup>
import { computed,ref } from 'vue'
import { ArrowUpRight, ArrowRight, RefreshCw, Wallet, ShoppingBag, Timer, MailWarning } from 'lucide-vue-next'
import { api } from '../src/api'
import { useResource } from '../src/composables/useData'
import { money, statusLabel, orderStates } from '../src/utils/status'
import { distribution, series } from './analytics'
import { onReturn } from './onReturn'
import LoadState from '../src/components/LoadState.vue'
import OrderRows from './OrderRows.vue'
import OrderDrawer from './OrderDrawer.vue'

const days=ref(7)
const metric=ref('quantity')
const detail=ref('')
const focus=ref(null)
const {data,pending,error,reload}=useResource(signal=>api.dashboard(days.value,signal),[days])
onReturn(reload)
const colors=['#ffaf45','#40b6db','#4565ed','#ae76df','#8c81ea','#cbd4e4']
const stats=computed(()=>distribution(data.value.summary,orderStates))
const legend=computed(()=>stats.value.rows.map((r,i)=>({...r,color:colors[i]})))
const donut=computed(()=>stats.value.total ? 'conic-gradient('+legend.value.map(r=>r.color+' '+r.start+'% '+r.end+'%').join(',')+')' : '#e8ecf5')
const cards=computed(()=>{
  const by=status=>stats.value.rows.find(row=>row.status===status)
  return [
    {label:'已支付金额',value:money(by('PAID').amount),icon:Wallet,status:'PAID'},
    {label:'累计订单',value:stats.value.total,icon:ShoppingBag,status:''},
    {label:'待支付订单',value:by('PENDING').quantity,icon:Timer,status:'PENDING'},
    {label:'失败通知',value:data.value.failed,icon:MailWarning,status:'FAIL'},
  ]
})
const points=computed(()=>series(data.value,days.value))
const peak=computed(()=>Math.max(...points.value.map(p=>p[metric.value]),1))
const step=computed(()=>Math.max(1,Math.ceil(peak.value/4)))
const target=status=>({path:status==='FAIL'?'/admin/notify':'/admin/orders',query:status?{status}:{}})
</script>
<template>
  <div class="page-head"><h1>运营概览</h1>
    <button class="btn" @click="reload" :disabled="pending"><RefreshCw :size="15" :class="{spin:pending}"/>刷新数据</button>
  </div>
  <LoadState :pending="pending && !data" :error="error" @retry="reload">
    <div class="kpis">
      <RouterLink class="card kpi" v-for="k in cards" :key="k.label" :to="target(k.status)">
        <span><component :is="k.icon" :size="21"/></span>
        <div>{{ k.label }}<strong class="num">{{ k.value }}</strong></div><ArrowUpRight :size="16"/>
      </RouterLink>
    </div>
    <div class="plots">
      <section class="card plot">
        <header class="row"><h2>订单趋势</h2>
          <div class="segments"><button v-for="key in ['quantity','paid']" :key="key" :aria-pressed="metric===key" @click="metric=key">{{ key==='paid'?'已付金额':'订单数' }}</button></div>
          <select aria-label="统计周期" v-model.number="days" @change="focus=null" :disabled="pending"><option value="7">近 7 天</option><option value="30">近 30 天</option></select>
        </header>
        <div class="chart" :aria-busy="pending">
          <div v-for="n in [0,1,2,3,4]" :key="n" class="gridline" :style="{bottom:n*25+'%'}"><span>{{ n*step }}</span></div>
          <div class="column" v-for="(p,i) in points" :key="p.day" tabindex="0" @focus="focus=i" @blur="focus=null" @mouseenter="focus=i" @mouseleave="focus=null" :aria-label="p.day+'，'+p.quantity+' 单，已付 '+money(p.paid)">
            <i :style="{height:p[metric]*25/step+'%'}"></i>
            <time v-if="days===7 || i%5===0 || i===29">{{ p.day.slice(5).replace('-','/') }}</time>
            <div class="tip" v-if="focus===i" :class="{right:i>points.length*.65,left:i<points.length*.2}">
              {{ p.day }}<br/>订单 {{ p.quantity }} 笔<br/>已付 {{ money(p.paid) }}
            </div>
          </div>
        </div>
        <small>按创建日期统计，已付金额仅含当前已支付的订单</small>
      </section>
      <section class="card plot">
        <header class="row"><h2>订单状态分布</h2><small>全部时间</small></header>
        <div class="breakdown">
          <div class="donut" :style="{background:donut}"><div><strong class="num">{{ stats.total }}</strong>总订单</div></div>
          <div class="key">
            <RouterLink v-for="r in legend" :key="r.status" :to="target(r.status)">
              <i :style="{background:r.color}"/>{{ statusLabel(r.status) }}<b>{{ r.quantity }}</b>
            </RouterLink>
          </div>
        </div>
      </section>
    </div>
    <section class="card records">
      <header class="section-head"><h2>最新订单</h2><RouterLink class="text-btn" to="/admin/orders">全部订单 <ArrowRight :size="15"/></RouterLink></header>
      <LoadState :empty="!data.recent.length" hint="暂无订单">
        <OrderRows :rows="data.recent" @detail="detail=$event"/>
      </LoadState>
    </section>
  </LoadState>
  <OrderDrawer v-if="detail" :id="detail" @close="detail=''" @changed="reload"/>
</template>
<style scoped>
.kpis,.plots { display:grid; grid-template-columns:repeat(4,minmax(0,1fr)); gap:18px; margin-bottom:18px }
.kpi { display:flex; align-items:center; gap:15px; padding:21px; color:var(--secondary); --wash:#eaf0ff; --accent:#3f5fec }
.kpi:nth-child(2) { --wash:#e2f8f2; --accent:#0ca382 }
.kpi:nth-child(3) { --wash:#fff2de; --accent:#e59021 }
.kpi:nth-child(4) { --wash:#f3ecff; --accent:#9160dc }
.kpi:hover { border-color:var(--accent); box-shadow:0 6px 12px #2035660c }
.kpi span { display:grid; place-items:center; width:45px; height:45px; border-radius:13px; background:var(--wash); color:var(--accent); flex-shrink:0 }
.kpi strong { display:block; font-size:clamp(23px,1.85vw,30px); line-height:1.35; color:var(--text); overflow-wrap:anywhere; margin-top:4px }
.kpi>svg { margin-left:auto; align-self:start; color:#98a3b8 }
.plots { grid-template-columns:1.55fr minmax(340px,1fr) }
.plot { padding:20px 22px 15px }
header { min-height:33px }
.segments { margin-left:auto; background:#f1f3f8; padding:3px; border-radius:8px; font-size:12px; color:var(--secondary) }
.segments button { padding:4px 11px; border-radius:6px }
.segments [aria-pressed=true] { color:var(--primary); background:white; box-shadow:0 1px 5px #182b5712 }
select { border:1px solid var(--stroke); border-radius:7px; color:var(--secondary); font-size:13px; padding:5px 7px; cursor:pointer }
.chart { position:relative; height:148px; margin:30px 8px 36px 36px; display:flex }
.gridline { position:absolute; width:100%; border-top:1px dashed #e2e7f2; left:0; color:var(--muted); font-size:12px }
.gridline span { position:absolute; right:calc(100% + 10px); transform:translateY(-50%) }
.column { flex:1; position:relative; display:flex; align-items:end; justify-content:center }
.column i { display:block; width:64%; max-width:32px; border-radius:5px 5px 0 0; background:linear-gradient(#4565ed,#899eff); transition:height .25s }
.column:is(:hover,:focus) { background:#4262ef0a }
.column time { position:absolute; top:calc(100% + 8px); font-size:12px; color:var(--muted) }
.tip { position:absolute; white-space:nowrap; bottom:62%; padding:8px 14px; background:#18203af2; color:white; border-radius:8px; font-size:12px; pointer-events:none; z-index:2 }
.tip.right { right:0 }
.tip.left { left:0 }
.breakdown { display:flex; gap:7%; align-items:center; padding-top:21px; justify-content:space-around }
.donut { width:48%; max-width:182px; aspect-ratio:1; border-radius:50%; display:grid; place-items:center }
.donut div { width:74%; height:74%; background:white; border-radius:50%; display:flex; flex-direction:column; justify-content:center; align-items:center; color:var(--muted); font-size:12px }
.donut strong { font-size:26px; color:var(--text) }
.key { width:42%; max-width:174px }
.key a { display:flex; align-items:center; gap:10px; padding:6px 8px; font-size:13px; color:var(--secondary); border-radius:6px }
.key a:hover { background:var(--tint) }
.key b { margin-left:auto; color:var(--text) }
.key i { width:9px; height:9px; border-radius:3px }
@media(max-width:1250px) {
  .kpis,.plots { gap:12px }
  .kpi,.plot { padding:16px; gap:10px }
  .kpi>svg { display:none }
  .kpi span { width:36px; height:36px }
}
</style>
