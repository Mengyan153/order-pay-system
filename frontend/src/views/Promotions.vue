<script setup>
import { computed, ref, watch } from 'vue'
import { ArrowRight, BadgePercent, Ticket, RefreshCw } from 'lucide-vue-next'
import { api } from '../api'
import { toast, useAction, useResource } from '../composables/useData'
import LoadState from '../components/LoadState.vue'
import { money, ruleName, savings } from '../utils/status'

const { data: rules, error, pending, reload } = useResource(api.rules)
const { busy, run } = useAction()
const enabled = computed(() => rules.value?.filter(rule => rule.enabled) || [])
const price = ref(199)
const ruleId = ref()
const quote = ref()
const invalid = computed(() => !(price.value > 0) || !/^\d{1,10}(\.\d{1,2})?$/.test(String(price.value)))
watch(enabled, value => {
  if (!value.some(r => r.id === ruleId.value)) ruleId.value = value[0]?.id
})
watch([price, ruleId, rules], () => { quote.value = null })

function toggle(item) {
  run(async () => {
    const result = await api.toggle(item.id, !item.enabled)
    rules.value = rules.value.map(rule => rule.id === item.id ? result : rule)
    toast(ruleName(item.ruleName) + (result.enabled ? '已启用' : '已停用'))
  })
}
function preview() {
  run(async () => {
    quote.value = await api.quote({ originalAmount: price.value, promoRuleId: ruleId.value })
  })
}
</script>

<template>
  <div class="page-head"><h1>优惠规则</h1>
    <button class="btn" :disabled="pending || busy" @click="reload"><RefreshCw :size="15" :class="{ spin: pending }" />刷新规则</button>
  </div>
  <LoadState :pending="pending" :error="error" :empty="!rules?.length" hint="暂无优惠规则" @retry="reload">
    <div class="stack">
      <section class="rule-grid">
        <article class="card coupon" v-for="item of rules" :key="item.id" :class="{ disabled: !item.enabled, discount: item.ruleType === 'DISCOUNT' }">
          <div class="value">
            <template v-if="item.ruleType === 'DISCOUNT'"><BadgePercent />{{ Number((item.discountValue * 10).toFixed(1)) }} 折</template>
            <template v-else><Ticket />¥{{ item.discountValue }}</template>
          </div>
          <div class="rule-info">
            <h2>{{ ruleName(item.ruleName) }}</h2>
            <p>{{ item.threshold ? '满减 · 满 ' + money(item.threshold) + ' 可用' : '折扣 · 无金额门槛' }}</p>
          </div>
          <button role="switch" :aria-label="ruleName(item.ruleName)" :aria-checked="!!item.enabled" :disabled="busy" @click="toggle(item)">
            <span />{{ item.enabled ? '已启用' : '已停用' }}
          </button>
        </article>
      </section>
      <form class="card padded" @submit.prevent="preview">
        <header class="row"><h2>优惠试算</h2><RouterLink class="text-btn" to="/order">创建订单<ArrowRight :size="15" /></RouterLink></header>
        <div class="preview" v-if="enabled.length">
          <label><span class="field-label">原价</span><span class="field">¥<input type="number" step=".01" min=".01" v-model.number="price" :disabled="busy" /></span></label>
          <label><span class="field-label">优惠方案</span><select v-model="ruleId" class="select" :disabled="busy">
            <option v-for="item in enabled" :value="item.id" :key="item.id">{{ ruleName(item.ruleName) }}</option>
          </select></label>
          <button class="btn primary" :disabled="busy || invalid">计算金额</button>
        </div>
        <p v-else>启用优惠规则后即可试算。</p>
        <div v-if="quote" class="quote" role="status">应付金额 <strong>{{ money(quote.payAmount) }}</strong>
          <span>{{ quote.payAmount === price ? '未达到使用门槛' : '已省 ' + money(savings(price, quote.payAmount)) }}</span>
        </div>
      </form>
    </div>
  </LoadState>
</template>

<style scoped>
.rule-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 20px }
.coupon { display: flex; align-items: center; padding-right: var(--space); overflow: hidden; gap: clamp(14px, 1.8vw, 26px); --accent: var(--primary); --light: #edf3ff }
.discount { --accent: #8556df; --light: #f3edff }
.disabled { --accent: var(--muted); --light: #f5f6f9; color: var(--muted) }
.value { display: flex; align-items: center; justify-content: center; flex-direction: column; gap: 8px; color: var(--accent); background: var(--light); border-right: 1px dashed #c9d4e7; width: 25%; height: 140px; font-size: 24px; font-weight: 700 }
.rule-info { flex: 1 }
p { color: var(--muted); margin-top: 6px; font-size: 13px }
button[role=switch] { color: var(--muted); font-size: 12px }
button[role=switch] span { display: block; width: 41px; height: 23px; border-radius: 20px; margin: 0 auto 5px; background: #d3d9e3; padding: 3px }
button[role=switch] span::after { content: ''; display: block; width: 17px; height: 17px; border-radius: 50%; background: white; transition: transform .18s }
button[aria-checked=true] span { background: var(--primary) }
button[aria-checked=true] span::after { transform: translateX(18px) }
.preview { display: flex; align-items: flex-end; gap: 17px; margin-top: 22px }
.preview label { flex: 1 }
.preview .btn { height: 46px; padding-inline: 28px }
.quote { display: flex; gap: 14px; align-items: center; margin-top: 18px; padding: 15px; background: var(--tint); border-radius: 10px; flex-wrap: wrap }
.quote strong { font-size: 20px; color: var(--primary) }
.quote span { color: var(--positive); margin-left: auto }
@media(max-width: 960px) { .rule-grid { grid-template-columns: 1fr; gap: 12px } .value { height: 105px } }
@media(max-width: 640px) { .preview { display: grid; gap: 12px } .value { font-size: 20px } }
</style>
