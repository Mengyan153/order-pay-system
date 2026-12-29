<script setup>
import { computed, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowRight, Check, ChevronDown, LoaderCircle, LockKeyhole, RefreshCw, Smartphone, TicketPercent, ReceiptText } from 'lucide-vue-next'
import { api } from '../src/api'
import { useResource, useAction } from '../src/composables/useData'
import { best, checkoutLink, isPhone, money, remember, ruleName, savings } from '../src/utils/status'
import LoadState from '../src/components/LoadState.vue'
import StudyArt from './StudyArt.vue'
const router = useRouter()
const {data:items,pending,error,reload} = useResource(api.catalog)
const {busy,run} = useAction()
const selected = ref('course')
const item = computed(()=>items.value?.find(p=>p.key===selected.value) || items.value?.[0])
const rule = ref(null)
const deal = computed(()=>item.value?.offers.find(o=>o.id===rule.value))
const price = computed(()=>deal.value?.payAmount ?? item.value?.price)
const less = computed(()=>savings(item.value.price,price.value))
const phone = ref('')
const touched = ref(false)
const input = ref()
const types = {
  course: '视频课程', java: '视频课程', security: '视频课程', cloud: '视频课程',
  book: '电子书', vip: '年度会员',
}
watch(item, p=> { rule.value = p ? best(p)?.id ?? null : null })
function submit() {
  touched.value = true
  if(!isPhone(phone.value)) return input.value.focus()
  run(async()=>{
    const order = await api.create({productKey:item.value.key,userPhone:phone.value,promoRuleId:rule.value,expectedPayAmount:price.value})
    remember(order.orderNo)
    await router.push(checkoutLink(order.orderNo))
  })
}
</script>
<template>
  <LoadState :pending="pending" :error="error" :empty="!item" hint="暂无商品" @retry="reload">
    <form class="shop" @submit.prevent="submit" novalidate>
      <section>
        <div class="hero">
          <div class="hero-copy"><span>PAYSAFE &nbsp; / &nbsp; LEARNING</span>
            <h1>精选学习资源</h1>
            <p>从架构原理到设计实践，选择适合你的学习方式。</p>
          </div>
          <StudyArt/>
        </div>
        <header class="row heading"><h2>选择商品</h2><span>已选 1 件，共 {{ items.length }} 件</span></header>
        <div class="shelf" role="radiogroup" aria-label="选择商品">
          <label v-for="p in items" :key="p.key" :class="[p.key,{chosen:p.key===item.key}]">
            <input type="radio" name="product" v-model="selected" :value="p.key" :disabled="busy"/>
            <div class="art"><span>{{ types[p.key] }}</span><i><Check v-if="item.key===p.key" :size="14" :stroke-width="3"/></i>
              <img :src="'/'+p.key+'.svg'" alt=""/></div>
            <div class="description"><h3>{{ p.name }}</h3>
              <div><b class="num">¥{{ p.price }}</b>
                <small v-if="best(p)">最低 {{ money(best(p).payAmount) }}</small></div>
            </div>
          </label>
        </div>
      </section>
      <aside class="card receipt">
        <h2><ReceiptText :size="21"/>结算清单</h2>
        <div class="chosen-row"><img :src="'/'+item.key+'.svg'" alt=""/><div><h3>{{ item.name }}</h3><small>{{ types[item.key] }} · 1 件</small></div><b>{{ money(item.price) }}</b></div>
        <label for="contact" class="field-label">联系手机号</label>
        <div class="field" :class="{ invalid:touched && !isPhone(phone) }">
          <Smartphone :size="17"/>+86 <input ref="input" type="tel" id="contact" maxlength="11" placeholder="请输入 11 位手机号" autocomplete="tel" v-model.trim="phone" @blur="touched=true" :disabled="busy"/>
        </div>
        <p v-if="touched && !isPhone(phone)" role="alert" class="field-error">请输入正确的 11 位手机号</p>
        <div class="row deal-row"><label class="field-label" for="deal">优惠方案</label><button type="button" :disabled="busy" @click="reload"><RefreshCw :size="13"/>刷新优惠</button></div>
        <div class="field promo">
          <TicketPercent :size="19"/>{{ ruleName(deal?.ruleName) || '不使用优惠' }}
          <small v-if="deal && deal===best(item)">已选最优</small>
          <ChevronDown :size="16"/>
          <select id="deal" v-model="rule" :disabled="busy">
            <option :value="null">不使用优惠</option>
            <option v-for="o in item.offers" :key="o.id" :value="o.id" :disabled="!o.eligible">
              {{ ruleName(o.ruleName) }} · {{ o.eligible ? '省 '+money(savings(item.price,o.payAmount)) : '未达门槛' }}
            </option>
          </select>
        </div>
        <dl>
          <div class="row"><dt>商品金额</dt><dd>{{ money(item.price) }}</dd></div>
          <div class="row"><dt>优惠减免</dt><dd class="discount">{{ less ? '−' : '' }}{{ money(less) }}</dd></div>
          <div class="row sum" aria-live="polite"><dt>应付金额</dt><dd class="num">{{ money(price) }}</dd></div>
        </dl>
        <button class="btn primary wide" type="submit" :disabled="busy"><LoaderCircle v-if="busy" class="spin"/>{{ busy?'提交中…':'提交订单' }}<ArrowRight :size="19"/></button>
        <small class="note"><LockKeyhole :size="13"/>支付信息经加密传输，仅用于本单结算</small>
      </aside>
    </form>
  </LoadState>
</template>
<style scoped>
.shop { display:grid; grid-template-columns:minmax(0,1fr) clamp(350px,30vw,402px); gap:28px; align-items:start }
.hero { height:clamp(195px,16vw,235px); display:flex; align-items:center; position:relative; overflow:hidden; border-radius:22px; background:radial-gradient(circle at 82% 55%,#c6c2ff 1%,transparent 42%),linear-gradient(115deg,#e1eaff,#eeeaff 62%,#d1ceff) }
.hero-copy { z-index:1; padding-left:4.7% }
.hero span { font-size:11px; font-weight:750; letter-spacing:2px; color:#6052c9 }
.hero h1 { margin:10px 0; font-size:clamp(31px,2.7vw,41px); letter-spacing:-1px; color:#21234a }
.hero p { color:#555883; font-size:clamp(12px,1vw,15px) }
.hero svg { width:59%; position:absolute; right:-3%; max-height:105% }
.heading { margin:29px 0 17px }
.heading span { font-size:13px; color:var(--muted) }
h2 { font-size:20px }
.shelf { display:grid; grid-template-columns:repeat(3,1fr); gap:16px }
.shelf label { background:white; border:1px solid var(--line); border-radius:18px; padding:6px; cursor:pointer; position:relative; box-shadow:var(--shadow); transition:box-shadow .2s,transform .2s; --ink:#3566c2; --wash:#e3efff }
.shelf .java { --ink:#0f8f6a; --wash:#e5f8f0 }
.shelf .security { --ink:#5b3fd6; --wash:#eee5ff }
.shelf .cloud { --ink:#1a7fc4; --wash:#e3f4ff }
.shelf .book { --ink:#754bc4; --wash:#eee5ff }
.shelf .vip { --ink:#a96412; --wash:#fff0d3 }
.shelf label:hover { transform:translateY(-3px); box-shadow:0 10px 24px #43378b10 }
.shelf .chosen { border-color:var(--primary); box-shadow:0 0 0 1px var(--primary),0 8px 18px #504ae616 }
.shelf input { position:absolute; opacity:0 }
.shelf label:has(:focus-visible) { outline:3px solid #929bff; outline-offset:3px }
.art { height:clamp(154px,13vw,203px); border-radius:12px; background:radial-gradient(ellipse at 50% 80%,#ffffff9a,transparent 58%),var(--wash); display:grid; place-items:center; position:relative }
.art span { position:absolute; left:12px; top:12px; font-size:12px; color:var(--ink); background:#ffffffbc; border-radius:6px; padding:3px 8px; font-weight:550 }
.art i { width:21px; height:21px; border-radius:50%; display:grid; place-items:center; background:#fff; border:1px solid #73789a52; position:absolute; right:12px; top:13px }
.chosen i { background:var(--primary); color:white; border:0 }
.art img { width:70%; height:72%; margin-top:24px; object-fit:contain; transition:transform .2s }
.shelf label:hover img { transform:scale(1.05) }
.description { padding:16px 10px 12px }
.description h3 { font-size:16px; margin-bottom:12px }
.description div { display:flex; align-items:center; gap:9px; flex-wrap:wrap }
.description b { font-size:23px; letter-spacing:-.7px }
.description small { color:#c14a25; background:#fff2ea; padding:2px 6px; border-radius:6px }
.receipt { padding:25px 26px 20px; box-shadow:0 8px 34px #29277309 }
.receipt h2,.note,.deal-row button { display:flex; align-items:center; gap:8px }
.receipt h2 svg { color:var(--primary) }
.chosen-row { display:flex; align-items:center; gap:12px; margin:21px 0 23px; padding-bottom:21px; border-bottom:1px solid var(--line) }
.chosen-row img { width:50px; height:50px; padding:5px; background:#f3f5fc; border-radius:10px }
.chosen-row b { margin-left:auto }
.field-label { font-size:14px }
.deal-row { margin:18px 0 9px }
.deal-row label { margin:0 }
.deal-row button { color:var(--muted); font-size:12px; gap:5px }
.deal-row button:hover { color:var(--primary) }
.promo { position:relative }
.promo svg:first-child { color:#f07440 }
.promo svg:last-of-type { margin-left:auto }
.promo small { color:var(--primary); background:var(--tint); padding:2px 7px; border-radius:6px }
.promo select { position:absolute; inset:0; width:100%; opacity:0; cursor:pointer }
dl { margin:24px 0 18px; display:grid; gap:12px }
dt { color:var(--secondary) }
dd { font-weight:550 }
.discount { color:#dd552f }
.sum { border-top:1px dashed #d9deeb; padding-top:14px; margin-top:6px }
.sum dt { font-weight:650; font-size:16px; color:var(--text) }
.sum dd { font-size:32px; color:var(--primary); letter-spacing:-1px; font-weight:700 }
.note { justify-content:center; margin-top:13px; gap:5px }
@media(max-height:820px) {
  .receipt { padding-block:19px 15px }
  .chosen-row { margin:15px 0; padding-bottom:15px }
  dl { margin:16px 0; gap:9px }
  .sum { padding-top:10px }
}
</style>
