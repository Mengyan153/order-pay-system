<script setup>
import { computed, ref, watch } from 'vue'
import { ArrowRight, ReceiptText, ChevronRight, ShieldCheck, Check, ChevronDown, LoaderCircle, LockKeyhole, Smartphone, Ticket } from 'lucide-vue-next'
import { useRouter } from 'vue-router'
import { api } from '../api'
import { toast, useAction, useResource } from '../composables/useData'
import { amount, best, checkoutLink, money, remember, ruleName, savings } from '../utils/status'
import LoadState from '../components/LoadState.vue'
import Modal from '../components/Modal.vue'
import RecentOrders from '../components/RecentOrders.vue'
const showOffers = ref(false)

const router = useRouter()
const { pending, data: products, error, reload } = useResource(api.catalog)
const { run, busy } = useAction()
const selectedKey = ref('course')
const product = computed(() => products.value?.find(p => p.key === selectedKey.value) || products.value?.[0])
const offerId = ref(null)
const recommended = computed(() => product.value ? best(product.value) : null)
const offer = computed(() => product.value?.offers.find(item => item.id === offerId.value))
const total = computed(() => offer.value?.payAmount ?? product.value?.price)
const saved = computed(() => savings(product.value.price, total.value))
const phone = ref('')
const signedIn = ref(false)

watch(product, () => { offerId.value = recommended.value?.id ?? null }, { immediate: true })
api.me().then(me => {
  signedIn.value = !!me?.authenticated
  if (me?.authenticated) phone.value = me.maskedPhone || ''
}).catch(() => { signedIn.value = false })

function goAuth() {
  return router.push({ path: '/register', query: { next: '/order' } })
}

async function submit() {
  if (!signedIn.value) {
    toast('请先注册或登录后再下单', true)
    return goAuth()
  }
  await run(async () => {
    // 手机号由后端按登录账号强制绑定，前端仅展示脱敏号
    const order = await api.create({
      userPhone: '13800000000', productKey: product.value.key, promoRuleId: offerId.value,
      expectedPayAmount: total.value,
    })
    remember(order.orderNo)
    toast('订单已创建，请确认支付')
    await router.push(checkoutLink(order.orderNo))
  })
}
</script>

<template>
  <section class="banner">
    <img src="/shop.svg" alt="" fetchpriority="high" />
    <h1>数字商品中心</h1>
    <p>架构 / Java / 安全 / 云原生等精选课程</p>
    <button type="button" v-if="product" @click="showOffers = true"><Ticket :size="17"/>查看优惠<ChevronRight :size="15"/></button>
  </section>
  <Modal v-if="showOffers && product" title="商品优惠" @close="showOffers=false">
    <p>{{ product.name }} · 每单限用一项，选择后自动更新应付金额。</p>
    <div class="options">
      <button v-for="item of product.offers" class="row" :key="item.id" :disabled="busy || !item.eligible" @click="offerId=item.id; showOffers=false">
        {{ ruleName(item.ruleName) }}<strong>{{ item.eligible ? '省 ' + money(savings(product.price,item.payAmount)) : '未达门槛' }}</strong>
      </button>
      <button class="row" @click="offerId=null; showOffers=false" :disabled="busy">不使用优惠 <span>原价支付</span></button>
    </div>
  </Modal>
  <div class="stack">
    <div class="card" v-if="pending || error || !product">
      <LoadState :pending="pending" :error="error" :empty="!product" hint="暂无可选商品" @retry="reload" />
    </div>
    <form v-else class="split" @submit.prevent="submit" novalidate>
      <section class="card padded create-fields">
        <div>
          <div class="row"><h2 id="product-label">选择商品</h2><small>共 {{ products.length }} 款商品</small></div>
          <div class="products" role="radiogroup" aria-labelledby="product-label">
            <label v-for="item of products" :key="item.key" :class="{ selected: product.key === item.key }">
              <input type="radio" name="product" v-model="selectedKey" :value="item.key" :disabled="busy" />
              <span class="tick"><Check v-if="product.key === item.key" :size="13" :stroke-width="3" /></span>
              <img :src="'/' + item.key + '.svg'" width="104" height="84" alt="" />
              <strong>{{ item.name }}</strong>
              <b class="num"><span>¥</span>{{ item.price }}</b>
            </label>
          </div>
        </div>
        <div class="details">
        <div>
          <label for="phone" class="field-label">手机号码{{ signedIn ? '（账号绑定）' : '' }}</label>
          <div class="field phone">
            <Smartphone :size="18" /><span>+86</span>
            <input id="phone" :value="signedIn ? phone : ''" class="num" type="text" readonly
              :placeholder="signedIn ? '已绑定注册手机号' : '登录后自动回填'" :disabled="busy" />
          </div>
          <p v-if="!signedIn" class="field-hint">下单前请先 <RouterLink to="/register">注册</RouterLink> 或 <RouterLink to="/login">登录</RouterLink></p>
        </div>
        <div>
          <div class="row labels">
            <label for="offer" class="field-label">优惠方案</label>
            <button v-if="recommended && recommended !== offer" type="button" class="text-btn" :disabled="busy" @click="offerId = recommended.id">使用最优方案</button>
            <button v-else type="button" class="refresh" :disabled="busy" @click="reload">刷新优惠</button>
          </div>
          <div class="field offer">
            <Ticket :size="19" />
            <span>{{ ruleName(offer?.ruleName) || '不使用优惠' }}</span>
            <small v-if="offer && offer === recommended">最优优惠</small>
            <ChevronDown :size="17" />
            <select id="offer" v-model="offerId" :disabled="busy">
              <option :value="null">不使用优惠</option>
              <option v-for="item in product.offers" :key="item.id" :value="item.id" :disabled="!item.eligible">
                {{ ruleName(item.ruleName) }} · {{ item.eligible ? '省 ' + money(savings(product.price, item.payAmount)) : '未达使用门槛' }}
              </option>
            </select>
          </div>
        </div>
        </div>
      </section>

      <section class="card summary">
        <header class="row"><h2><ReceiptText :size="20"/>订单确认</h2><ShieldCheck :size="21"/></header>
        <div class="padded summary-body">
          <dl>
            <div class="row"><dt>商品名称</dt><dd>{{ product.name }}</dd></div>
            <div class="row"><dt>商品原价</dt><dd class="num">{{ money(product.price) }}</dd></div>
            <div class="row"><dt>优惠方案</dt><dd>{{ ruleName(offer?.ruleName) || '无' }}</dd></div>
            <div class="row"><dt>优惠减免</dt><dd class="num" :class="{ saved }">{{ saved ? '−' : '' }}{{ money(saved) }}</dd></div>
          </dl>
          <div class="summary-footer">
            <div class="submit-bar">
            <div class="row due" aria-live="polite">应付金额 <strong class="num"><span>¥</span>{{ amount(total) }}</strong></div>
            <button class="btn primary wide" type="submit" :disabled="busy">
              <LoaderCircle v-if="busy" :size="20" class="spin" />
              <template v-if="busy">提交中…</template>
              <template v-else-if="signedIn">提交订单 <ArrowRight :size="19" /></template>
              <template v-else>注册 / 登录后下单 <ArrowRight :size="19" /></template>
            </button>
            </div>
            <small><LockKeyhole :size="13" />支付信息经加密传输，仅用于本单结算</small>
          </div>
        </div>
      </section>
    </form>
    <RecentOrders v-if="signedIn" hide-empty />
  </div>
</template>

<style scoped>
.create-fields { display: flex; flex-direction: column; gap: 21px; justify-content: space-between }
.products { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 16px; margin-top: 16px }
.products label {
  min-height:218px; background:linear-gradient(162deg,#edf5ff,#fff 92%); position: relative; cursor: pointer;
  border-radius: 15px; border: 1px solid #dfe5ef; display: flex; flex-direction: column; align-items: center;
  justify-content: center; padding: 14px 2px 13px; transition: background .2s, border .2s, box-shadow .2s;
}
.products label:nth-child(3n+2) { background: linear-gradient(162deg,#f2edff,#fffdff 92%) }
.products label:nth-child(3n) { background: linear-gradient(162deg,#fff5df,#fffefa 92%) }
.products label:nth-child(3n+1) { background: linear-gradient(162deg,#edf5ff,#fff 92%) }
.products label:hover { border-color: #9db0ff }
.products label.selected { background: linear-gradient(155deg, #ebf2ff, #f5f8ff); border-color: var(--primary); box-shadow: inset 0 0 0 1px var(--primary) }
.products input { position: absolute; width: 1px; height: 1px; opacity: 0 }
.products label:has(input:focus-visible) { outline: 3px solid #a7baff; outline-offset: 3px }
.products img { width:76%; height:108px; object-fit:contain; margin-bottom:11px; transition: transform .18s ease-out }
.products label:hover img { transform: translateY(-3px) }
.tick { position: absolute; top:13px; right:13px; border:1px solid #cbd4e6; display: grid; place-items: center; border-radius: 50%; background:white; color:white; width:19px; height: 19px }
.tick svg { stroke-width: 3 }
.products strong { font-size: 16px; font-weight: 600 }
.products b { font-size: 21px; line-height: 1.38; margin-top: 4px; font-weight: 650 }
.products b span { font-size: .79em; margin-right: 2px }
.selected b { color: var(--primary) }
.phone { gap: 9px }
.phone span { border-right: 1px solid var(--stroke); color: #394661; line-height: 18px; padding-right: 15px; margin-right: 5px }
.phone input { font-size: 15px; letter-spacing: .35px }
.field-hint { margin-top: 8px; font-size: 13px; color: var(--secondary) }
.field-hint a { color: var(--primary); font-weight: 550 }
.example, .labels button { font-size: 12px; color: var(--primary); font-weight: 400 }
.labels .refresh { color: var(--muted) }
.labels .refresh:hover { color: var(--primary) }
.labels button { margin-bottom: 8px }
.offer { position: relative }
.offer > svg:first-child { color: var(--primary) }
.offer > svg:last-of-type { margin-left: auto }
.offer small { color: #ea6436; font-size: 12px; background: #fff1e9; padding: 1px 7px; border-radius: 5px }
.offer select { position: absolute; inset: 0; width: 100%; height: 100%; opacity: 0; cursor: pointer }
.summary { display: flex; flex-direction: column; overflow: hidden }
.summary-body { display: flex; flex: 1; flex-direction: column; justify-content: space-between; gap: 21px; padding-inline: calc(var(--space) + 3px) }
dl { display: grid; gap: 14px; flex-grow: 1; align-content: space-between }
dt { color: var(--muted) }
dd { font-weight: 550; text-align: right }
dd.num { font-size: 15px }
.saved { color: #ee5b3e }
.summary-footer { padding-top: 21px; border-top: 1px dashed #dce2ec }
.summary-footer small { display: flex; justify-content: center; align-items: center; gap: 5px; margin-top: 13px; color: var(--muted) }
@media (max-width: 1180px) {
  .products { gap: 10px }
  .products strong { font-size: 14px }
}
@media (max-width: 640px) {
  .products { margin-top: 11px; gap: 7px; grid-template-columns: repeat(2, minmax(0, 1fr)) }
  .products label { padding: 12px 0 9px; border-radius: 10px }
  .tick { width: 15px; height: 15px }
  .tick svg { width: 11px }
  .create-fields { gap: 16px }
  .summary-body { gap: 12px; padding-block: 13px }
  .summary-footer { padding-top: 12px }
  .summary-footer small { margin-top: 9px }
  dl { gap: 7px }
  .field { min-height: 43px }
  .field-label { font-size: 14px; margin-bottom: 7px }
}
.banner { position:relative; isolation:isolate; overflow:hidden; padding:30px 4%; border-radius:21px; margin-bottom:24px; background:radial-gradient(ellipse at 76% 80%,#a4c9ff,transparent 57%),linear-gradient(110deg,#ebf3ff,#cfdeff 60%,#c0c1ff); box-shadow:inset 0 0 0 1px #668cff1a }
.banner img { position:absolute; height:106%; right:2%; bottom:0; z-index:-1 }
.banner h1 { font-size:34px; font-weight:750; letter-spacing:1px; color:#142955 }
.banner p { margin:5px 0 17px; color:#4a628d; font-size:15px; letter-spacing:.5px }
.banner button { display:flex; align-items:center; gap:8px; padding:8px 14px; border-radius:22px; background:#ffffffdd; color:var(--primary); font-size:13px; font-weight:600 }
.banner button:hover { background:#fff; box-shadow:var(--shadow) }
.options { display:grid; gap:10px }
.options button { background:var(--tint); color:var(--primary); padding:14px; border-radius:9px }
.options button:hover { background:#e1ebff }
.details { display:grid; grid-template-columns:1fr 1fr; gap:20px }
.details > div { min-width:0 }
.offer { gap:7px; padding-inline:11px }
.offer small { white-space:nowrap }
.summary header { padding:21px var(--space); border-bottom:1px solid var(--line); background:linear-gradient(100deg,#fff,#f0f5ff); color:var(--primary) }
.summary h2 { display:flex; align-items:center; gap:9px; color:var(--text) }
.summary h2 svg { color:var(--primary) }
.summary-body { padding-block:21px }
.due { margin-bottom:15px; font-weight:600; font-size:15px }
.due strong { color:var(--primary); font-size:35px; line-height:1.2; letter-spacing:-1px }
.due span { font-size:22px; margin-right:4px }
.selected .tick { border-color:var(--primary); background:var(--primary) }
@media(max-width:1120px) { .details{grid-template-columns:1fr;gap:13px}.products strong{font-size:14px}.products label{min-height:185px} }
@media(max-width:900px) { .banner img { right:-7% } }
@media(max-width:740px) {
  .banner { padding:19px; margin-bottom:16px; border-radius:15px }
  .banner h1 {font-size:24px}
  .banner p { font-size:12px; letter-spacing:0; margin:5px 0 12px }
  .banner button { font-size:12px; padding:6px 10px; gap:4px }
  .banner img { height:auto; width:min(76%,370px); right:-11%; bottom:2% }
  .products label { min-height:142px; border-radius:10px }
  .products strong { font-size:clamp(10px,2.92vw,14px) }
  .products img { height:65px; margin-bottom:5px }
  .products b { font-size:17px }
  .tick { top:6px; right:6px }
  .summary header { padding-block:14px }
  .summary-body { padding-block:15px }
  .stack { padding-bottom:calc(56px + env(safe-area-inset-bottom)) }
  .submit-bar { position:fixed; z-index:5; bottom:0; left:0; width:100%; background:white; border-top:1px solid var(--line); box-shadow:0 -4px 20px #152b580c; padding:11px 16px calc(11px + env(safe-area-inset-bottom)); display:flex; justify-content:space-between; align-items:center; gap:8px }
  .submit-bar .btn { width:46%; max-width:260px }
  .summary-footer { padding-top:3px }
  .due { margin:0; gap:7px; font-size:13px }
  .due strong { font-size:24px }
  .due span { font-size:16px }
  .field { scroll-margin-bottom:95px }
}
@media(max-width:380px){.due{flex-direction:column;gap:0;align-items:flex-start}.banner p{max-width:125px}.banner img{bottom:12%}}
</style>
