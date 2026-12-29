<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { Plus } from 'lucide-vue-next'
import { api } from '../api'
import { useResource } from '../composables/useData'
import PagedRecords from '../components/PagedRecords.vue'
import OrderTable from '../components/OrderTable.vue'
import LoadState from '../components/LoadState.vue'
import { money, orderStates, statusLabel, tone } from '../utils/status'

const route = useRoute()
const { data, pending, error, reload } = useResource(api.summary)
const breakdown = computed(() => orderStates.map(status => ({
  status, quantity: data.value?.find(row => row.status === status)?.quantity || 0,
})))
const total = computed(() => breakdown.value.reduce((sum, item) => sum + item.quantity, 0))
const paid = computed(() => data.value?.find(row => row.status === 'PAID')?.amount || 0)
</script>

<template>
  <div class="page-head">
    <h1>{{ route.meta.title }}</h1>
    <RouterLink v-if="!route.meta.admin" class="btn primary" to="/order"><Plus :size="17" />创建订单</RouterLink>
  </div>
  <p class="scope" v-if="!route.meta.admin">仅显示在此浏览器中创建的订单。清除站点数据后将无法关联历史订单。</p>
  <PagedRecords module="order" placeholder="搜索订单号或商品名称" :states="orderStates" @refresh="reload">
    <template #summary="{ filter, choose }">
      <LoadState :pending="pending && !data" :error="error" @retry="reload">
        <section class="overview" aria-label="全部订单状态分布">
          <header class="row">
            <h2>全部订单 <strong class="num">{{ total }}</strong></h2>
            <span>已支付金额 <b class="num">{{ money(paid) }}</b></span>
          </header>
          <div class="bar" aria-hidden="true">
            <span v-for="item of breakdown" :key="item.status" :class="tone(item.status)" :style="{ flex: item.quantity }" />
          </div>
          <div class="legend">
            <button v-for="item of breakdown" :key="item.status" :class="tone(item.status)" :aria-pressed="filter === item.status"
              @click="choose(filter === item.status ? '' : item.status)">
              {{ statusLabel(item.status) }} <b class="num">{{ item.quantity }}</b>
            </button>
          </div>
        </section>
      </LoadState>
    </template>
    <template #default="{ records }"><OrderTable :orders="records" full /></template>
  </PagedRecords>
</template>

<style scoped>
.scope { color:var(--muted); margin:-8px 0 18px; font-size:13px }
.overview { padding: 20px var(--space) 14px; border-bottom: 1px solid var(--line) }
header { flex-wrap: wrap; color: var(--secondary); gap: 7px; font-size: 13px }
h2 { font-size: 15px }
.num { color: var(--text); margin-left: 5px }
header .num { font-size: 20px }
.bar { height: 9px; border-radius: 9px; background: #eff2fa; display: flex; overflow: hidden; margin: 16px 0 12px }
.bar span, .legend button::before { background: var(--color) }
.green { --color: #24ba8c }
.amber { --color: #ffb644 }
.blue { --color: #4b72f5 }
.purple { --color: #a083f5 }
.purple + .purple { --color: #7561d7 }
.gray { --color: #b0bcd4 }
.legend { display: flex; gap: 6px 15px; flex-wrap: wrap; margin-inline: -7px }
.legend button { display: flex; align-items: center; gap: 5px; padding: 5px 7px; border-radius: 6px; color: var(--secondary); font-size: 13px }
.legend button::before { content: ''; border-radius: 50%; width: 8px; height: 8px }
.legend button:hover, .legend button[aria-pressed=true] { background: var(--tint); color: var(--primary) }
@media(max-width: 640px) {
  .legend { display: grid; grid-template-columns: repeat(3, 1fr); gap: 5px 0 }
  .legend button { font-size: 12px; gap: 3px }
  header .num { font-size: 16px }
}
</style>
