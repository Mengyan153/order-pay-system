<script setup>
import { computed } from 'vue'
import { Check } from 'lucide-vue-next'

const props = defineProps({
  active: Number,
  status: { type: String, default: '' },
})

const lifecycle = [
  { key: 'PENDING', label: '待支付' },
  { key: 'PAYING', label: '支付中' },
  { key: 'PAID', label: '已支付' },
  { key: 'REFUNDING', label: '退款中' },
  { key: 'REFUNDED', label: '已退款' },
]

const closed = computed(() => props.status === 'CLOSED')
const index = computed(() => {
  if (closed.value) return -1
  const i = lifecycle.findIndex(s => s.key === props.status)
  return i >= 0 ? i : Math.max(0, (props.active ?? 0) - 1)
})
</script>

<template>
  <div class="track">
    <ol class="steps" aria-label="订单状态">
      <li v-for="(item, i) of lifecycle" :key="item.key"
          :class="{ active: i === index, done: i < index, muted: closed }"
          :aria-current="i === index ? 'step' : undefined">
        <span><Check v-if="i < index" :size="14" :stroke-width="3" /><template v-else>{{ i + 1 }}</template></span>
        {{ item.label }}
      </li>
    </ol>
    <p v-if="closed" class="closed-tip" role="status">订单已超时关闭 / 支付失败关闭</p>
  </div>
</template>

<style scoped>
.track { display:grid; gap:8px; justify-items:end }
.steps { display:flex; flex-wrap:wrap; gap:6px 10px; justify-content:flex-end; list-style:none; margin:0; padding:0 }
.steps li { display:flex; align-items:center; gap:6px; color:var(--muted); font-size:12px; font-weight:550 }
.steps span {
  width:22px; height:22px; border-radius:50%; border:1px solid var(--stroke);
  display:grid; place-items:center; background:white; font-size:11px;
}
.steps .done { color:var(--primary) }
.steps .done span { background:var(--primary); color:white; border-color:var(--primary) }
.steps .active { color:var(--text) }
.steps .active span { border-color:var(--primary); color:var(--primary); box-shadow:0 0 0 3px #dfe8ff }
.steps .muted { opacity:.45 }
.closed-tip { margin:0; color:#c45c1a; font-size:12px; font-weight:550 }
@media (max-width:740px) {
  .track { justify-items:stretch }
  .steps { justify-content:space-between; gap:4px }
  .steps li { flex-direction:column; font-size:11px; gap:4px; text-align:center; flex:1 }
}
</style>
