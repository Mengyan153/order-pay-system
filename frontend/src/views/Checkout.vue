<script setup>
import { computed, onUnmounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowRight, BadgeCheck, CircleCheckBig, CircleX, CreditCard, FlaskConical, Landmark, LoaderCircle, MessageCircle, RefreshCw, Search, Undo2, Wallet } from 'lucide-vue-next'
import { api } from '../api'
import { useAction, useResource, toast } from '../composables/useData'
import { canClose, channelLabel, checkoutLink, date, isCard, lastOrder, money, remember, ruleName, savings, statusLabel } from '../utils/status'
import CopyValue from '../components/CopyValue.vue'
import LoadState from '../components/LoadState.vue'
import Steps from '../components/Steps.vue'
import StatusPill from '../components/StatusPill.vue'
import RecentOrders from '../components/RecentOrders.vue'
import Modal from '../components/Modal.vue'
import AmountPanel from '../components/AmountPanel.vue'

const route = useRoute()
const router = useRouter()
const admin = route.meta.admin
const orderNo = computed(() => String(route.query.orderNo || (admin ? '' : lastOrder())).trim().toUpperCase())
const query = ref(orderNo.value)
const channel = ref('WECHAT')
const card = ref('')
const modal = ref('')
const revision = ref(0)
const now = ref(Date.now())
const { busy, run } = useAction()
const { data: order, error, pending, reload } = useResource(
  signal => orderNo.value ? api.detail(orderNo.value, signal) : null, [orderNo],
)
const available = useResource(signal => admin ? [] : api.channels(signal))
const channelIcons = { WECHAT: MessageCircle, ALIPAY: Wallet, BANK: CreditCard, DCEP: Landmark }
const channels = computed(() => {
  const values = available.data.value || []
  const known = Object.keys(channelIcons)
  return [...known.filter(key => values.includes(key)), ...values.filter(key => !known.includes(key))]
})
const status = computed(() => order.value?.status)
const refunded = computed(() => status.value === 'REFUNDED')
const refunding = computed(() => status.value === 'REFUNDING')
const closed = computed(() => status.value === 'CLOSED')
const step = computed(() => !status.value || canClose(status.value) ? 1 : 2)
const paymentLabel = computed(() => ({
  PAID: '实付金额', REFUNDING: '退款金额', REFUNDED: '退款金额', CLOSED: '订单金额',
}[status.value]))
const validCard = computed(() => channel.value !== 'BANK' || isCard(card.value))
const expireAt = computed(() => order.value?.expireAt ? Date.parse(order.value.expireAt) : 0)
const expireLeft = computed(() => {
  if (!expireAt.value || !canClose(status.value)) return ''
  const sec = Math.max(0, Math.floor((expireAt.value - now.value) / 1000))
  if (!sec) return '已超时，系统将自动关单'
  const m = Math.floor(sec / 60)
  const s = String(sec % 60).padStart(2, '0')
  return `剩余支付时间 ${m}:${s}`
})

let clock
let poll
function stopPoll() { clearInterval(poll); poll = null }
function startPoll() {
  stopPoll()
  poll = setInterval(() => {
    if (!document.hidden) reload()
  }, 1500)
}
watch(channels, list => { if (!list.includes(channel.value)) channel.value = list[0] })
watch(order, value => { if (value && !admin) remember(value.orderNo) })
watch(orderNo, value => {
  query.value = value
  modal.value = ''
  channel.value = channels.value[0] || 'WECHAT'
  card.value = ''
})
watch(channel, () => { card.value = '' })
watch(status, value => {
  if (value === 'PAYING' || value === 'REFUNDING') startPoll()
  else {
    stopPoll()
    if (value === 'PAID' || value === 'REFUNDED' || value === 'CLOSED') revision.value++
  }
}, { immediate: true })

clock = setInterval(() => { now.value = Date.now() }, 1000)
onUnmounted(() => { clearInterval(clock); stopPoll() })

function find() {
  if (!query.value || busy.value) return
  query.value = query.value.toUpperCase()
  if (orderNo.value === query.value) reload()
  else router.push(checkoutLink(query.value))
}
function transact(action) {
  const target = order.value
  if (busy.value || pending.value || !target || target.orderNo !== orderNo.value) return
  modal.value = ''
  run(async () => {
    try {
      if (action === 'pay') {
        await api.pay({
          orderNo: target.orderNo, channel: channel.value,
          bankCardNo: channel.value === 'BANK' ? card.value : null,
        })
        card.value = ''
        toast('已发起支付，等待第三方回调（可手动模拟成功/失败）')
      } else if (action === 'confirm') {
        await api.confirm(target)
        toast('第三方回调成功，订单已支付')
      } else if (action === 'reject') {
        await api.reject(target)
        toast('第三方回调失败，订单已关闭')
      } else if (action === 'refund') {
        await api.refund(target.orderNo)
        toast('退款已受理，等待渠道确认到账')
      } else if (action === 'close') {
        await api.close(target.orderNo)
        toast('订单已关闭')
      }
    } finally {
      revision.value++
      if (orderNo.value === target.orderNo) await reload()
    }
  })
}
</script>

<template>
  <div class="page-head"><h1>{{ route.meta.title }}</h1><RouterLink v-if="admin" class="btn" to="/admin/orders">返回订单管理</RouterLink><Steps v-else :active="step" :status="status" /></div>
  <div class="stack">
    <form v-if="!admin" class="card lookup" role="search" @submit.prevent="find">
      <label class="field"><Search :size="17" /><input v-model.trim="query" aria-label="订单号" placeholder="输入订单号，或在最近订单中选择" maxlength="64" :disabled="busy" /></label>
      <button class="btn" :disabled="busy || !query || pending"><RefreshCw v-if="orderNo && query === orderNo" :size="15" />{{ orderNo && query === orderNo ? '刷新订单' : '查询订单' }}</button>
    </form>
    <div v-if="error || pending || !order" class="card">
      <LoadState :pending="pending" :error="error" :empty="!order" hint="选择下方订单，或输入订单号开始支付" @retry="reload" />
    </div>
    <div v-else class="split">
      <section class="card padded payment">
        <template v-if="!admin && status === 'PENDING'">
          <h2>选择支付渠道</h2>
          <p v-if="expireLeft" class="deadline">{{ expireLeft }}</p>
          <LoadState :pending="available.pending.value" :error="available.error.value" :empty="!channels.length" hint="暂无可用渠道" @retry="available.reload">
            <div class="channels" role="radiogroup" aria-label="支付渠道">
              <label v-for="name of channels" :key="name" :class="{ selected: channel === name }">
                <input type="radio" name="channel" :value="name" v-model="channel" :disabled="busy" />
                <span :class="name"><component :is="channelIcons[name] || Wallet" :size="23" /></span>
                {{ channelLabel(name) }}
              </label>
            </div>
            <div v-if="channel === 'BANK'" class="bank">
              <label class="field-label" for="card">银行卡号</label>
              <div class="field"><CreditCard :size="17" />
                <input id="card" v-model.trim="card" placeholder="请输入 16 至 19 位银行卡号" inputmode="numeric" autocomplete="cc-number" maxlength="19" :disabled="busy" />
              </div>
              <p v-if="card && !validCard" class="field-error">请输入 16 至 19 位数字</p>
            </div>
          </LoadState>
        </template>
        <div v-else class="result" :class="{ ended: closed || refunded }">
          <span>
            <LoaderCircle v-if="status === 'PAYING' || refunding" class="spin" />
            <CircleCheckBig v-else-if="status === 'PAID'" />
            <CircleX v-else-if="closed" />
            <Undo2 v-else-if="refunded" />
            <BadgeCheck v-else />
          </span>
          <h2>{{ status === 'PAYING' ? '等待第三方回调' : statusLabel(status) }}</h2>
          <p v-if="admin">创建时间 {{ date(order.createdAt) }}</p>
          <p v-else-if="status === 'PAYING'">可点击下方按钮模拟渠道回调；未操作时系统也会在数秒后自动确认成功。</p>
          <p v-else-if="refunding">退款申请已提交，等待渠道确认到账。</p>
          <p v-else-if="closed">订单已关闭（超时或支付失败），无法继续支付。</p>
          <p v-else-if="refunded">已按原支付金额完成退款。</p>
          <p v-else-if="status === 'PAID'">支付成功，可在我的订单中查看交易记录。</p>
          <p v-if="status === 'PAYING' && expireLeft" class="deadline">{{ expireLeft }}</p>
          <dl v-if="order.tradeNo">
            <div class="row"><dt>支付渠道</dt><dd>{{ channelLabel(order.channel) }}</dd></div>
            <div class="row"><dt>支付流水</dt><dd><CopyValue :value="order.tradeNo" label="支付流水号" /></dd></div>
            <div class="row" v-if="order.callbackAt"><dt>回调时间</dt><dd>{{ date(order.callbackAt) }}</dd></div>
          </dl>
          <div v-if="!admin && status === 'PAYING'" class="callback-actions">
            <button class="btn primary" :disabled="busy || !order.tradeNo" @click="transact('confirm')">
              <FlaskConical :size="16" />模拟第三方回调成功
            </button>
            <button class="btn danger-outline" :disabled="busy || !order.tradeNo" @click="transact('reject')">
              模拟第三方回调失败
            </button>
          </div>
          <RouterLink class="text-btn" v-if="status === 'PAID' || refunded"  :to="admin ? {path:'/admin/notify', query:{q:order.orderNo}} : '/orders'">{{ admin ? '查看通知' : '我的订单' }} <ArrowRight :size="15" /></RouterLink>
        </div>
      </section>
      <section class="card checkout-summary">
        <AmountPanel :total="order.payAmount" :label="paymentLabel" />
        <div class="padded">
          <div class="row"><h2>{{ order.productName }}</h2><StatusPill :value="status" /></div>
          <dl>
            <div class="row"><dt>订单号</dt><dd><CopyValue :value="order.orderNo" /></dd></div>
            <div class="row"><dt>手机号</dt><dd>{{ order.userPhone }}</dd></div>
            <div class="row"><dt>原价</dt><dd>{{ money(order.originalAmount) }}</dd></div>
            <div class="row"><dt>优惠方案</dt><dd>{{ ruleName(order.promoName) || '无' }}</dd></div>
            <div class="row"><dt>优惠减免</dt><dd>{{ money(savings(order.originalAmount, order.payAmount)) }}</dd></div>
            <div class="row" v-if="order.expireAt && canClose(status)"><dt>支付截止</dt><dd>{{ date(order.expireAt) }}</dd></div>
          </dl>
          <RouterLink v-if="admin" class="btn primary wide" :to="{path:'/admin/audit', query:{q:order.orderNo}}">查看交易流水</RouterLink>
          <button v-else-if="status === 'PENDING'" class="btn primary wide" :disabled="busy || !validCard || !channels.includes(channel)" @click="transact('pay')">
            <LoaderCircle v-if="busy" class="spin" :size="20" />立即支付 {{ money(order.payAmount) }}
          </button>
          <button v-else-if="refunding" class="btn primary wide" disabled>
            <LoaderCircle class="spin" :size="20" />退款处理中…
          </button>
          <button v-else-if="status === 'PAYING'" class="btn wide" disabled>
            <LoaderCircle class="spin" :size="20" />等待回调确认…
          </button>
          <RouterLink v-else to="/order" class="btn primary wide">再下一单 <ArrowRight :size="18" /></RouterLink>
          <button v-if="canClose(status)" class="secondary" :disabled="busy" @click="modal = 'close'">关闭订单</button>
          <button v-if="status === 'PAID'" class="secondary" :disabled="busy" @click="modal = 'refund'">{{ admin ? '办理退款' : '申请退款' }}</button>
        </div>
      </section>
    </div>
    <RecentOrders v-if="!admin" :revision="revision" />
  </div>
  <Modal v-if="modal && order" :title="modal === 'refund' ? '确认退款' : '确认关闭订单'" @close="modal = ''">
    <p>订单 {{ order.orderNo }}<br />{{ modal === 'refund' ? '将全额退回 ' + money(order.payAmount) + '，确认申请退款吗？' : '关闭后无法恢复或继续支付，确认关闭吗？' }}</p>
    <div class="actions">
      <button class="btn" autofocus @click="modal = ''">取消</button>
      <button class="btn danger" @click="transact(modal)">{{ modal === 'refund' ? '确认申请' : '确认关闭' }}</button>
    </div>
  </Modal>
</template>

<style scoped>
.lookup { padding: 14px var(--space); display: flex; gap: 12px }
.lookup .field { min-height: 41px }
.lookup .btn { flex: none }
.payment { min-width: 0 }
.deadline { color: #c45c1a; font-size: 13px; margin: 8px 0 0; font-weight: 550 }
.callback-actions { display:grid; gap:10px; width:min(100%,400px); margin-top:18px }
.btn.danger-outline { border:1px solid #f0b4b0; color:#c62828; background:#fff7f7 }
.btn.danger-outline:hover { background:#ffe8e6 }
.btn.wide { width:100% }
.channels { margin-top: 21px; display: grid; grid-template-columns: repeat(2, minmax(0,1fr)); gap: 16px }
.channels label { display: flex; gap: 12px; align-items: center; padding: 18px; font-size: 15px; font-weight: 550; border: 1px solid var(--stroke); border-radius: 12px; cursor: pointer }
.channels label:hover { border-color: #9fb3ff }
.channels .selected { border-color: var(--primary); background: #f2f6ff; box-shadow: inset 0 0 0 .6px var(--primary) }
.channels input { order: 2; margin-left: auto; accent-color: var(--primary); width: 17px; height: 17px }
.channels span { color: white; width: 38px; height: 38px; border-radius: 10px; background: #4162fa; display: grid; place-items: center }
.channels .WECHAT { background: #0cb56b }
.channels .ALIPAY { background: #1987ef }
.channels .DCEP { background: #e3574b }
.bank { margin-top: 25px }
.checkout-summary { overflow: hidden }
.checkout-summary h2 { font-size: 16px; overflow-wrap: anywhere }
dl { margin: 20px 0; display: grid; gap: 11px }
dl .row { font-size: 13px; gap: 6px; flex-wrap: wrap }
dt { color: var(--muted) }
dd { min-width: 0; overflow-wrap: anywhere }
.secondary { margin: 14px auto 0; display: block; color: var(--secondary) }
.secondary:hover { color: var(--danger) }
.result { display: flex; flex-direction: column; min-height: 100%; padding: 18px 0; align-items: center; justify-content: center; text-align: center }
.result > span { display: grid; place-items: center; width: 68px; height: 68px; border-radius: 50%; color: var(--primary); background: var(--tint); margin-bottom: 16px }
.result > span svg { width: 34px; height: 34px }
.ended > span { background: #f0f3f8; color: #64728e }
.result h2 { font-size: 22px }
.result p { color: var(--muted); margin-top: 8px }
.result dl { width: min(100%, 400px); padding: 20px; background: #f7f9fc; border-radius: 12px; text-align: left }
.actions { justify-content: flex-end }
@media (max-width: 1160px) {
  .channels label { padding: 14px; gap: 8px; font-size: 14px }
}
@media (max-width: 640px) {
  .channels { gap: 9px; margin-top: 14px }
  .channels label { padding: 12px 8px; gap: 6px; font-size: 13px }
  .channels span { width: 26px; height: 26px; border-radius: 8px }
  .channels svg { width: 17px; height: 17px }
  .channels input { width: 14px; height: 14px; margin-right: 0 }
  .lookup { padding: 11px; gap: 9px }
  .lookup .field { padding: 0 9px; gap: 7px; min-width: 0 }
  .lookup input { font-size: 13px }
  .lookup .btn svg { display: none }
  .result dl { padding: 12px; margin: 15px 0 }
  .result { padding: 5px 0 }
}
</style>
