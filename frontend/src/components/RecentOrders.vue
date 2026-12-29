<script setup>
import { ArrowRight, RefreshCw } from 'lucide-vue-next'
import { api } from '../api'
import { useResource } from '../composables/useData'
import LoadState from './LoadState.vue'
import OrderTable from './OrderTable.vue'

const props = defineProps({ revision: Number, hideEmpty: Boolean })
const { data, error, pending, reload } = useResource(
  api.recent, [() => props.revision],
)
</script>

<template>
  <section v-if="!hideEmpty || data?.length || error" class="card records recent">
    <header class="section-head">
      <h2>最近订单
        <button class="icon-btn" type="button" aria-label="刷新最近订单" title="刷新最近订单" :disabled="pending" @click="reload">
          <RefreshCw :size="16" :class="{ spin: pending }" />
        </button>
      </h2>
      <RouterLink to="/orders" class="text-btn">查看全部 <ArrowRight :size="16" /></RouterLink>
    </header>
    <LoadState :pending="pending && !data" :error="error" :empty="!data?.length" hint="暂无订单，提交后会在这里显示" @retry="reload">
      <OrderTable :orders="data" />
    </LoadState>
  </section>
</template>

<style scoped>
.section-head { padding-block: 17px }
h2 { gap: 7px }
.icon-btn { color: #8491a8; width: 28px; height: 28px }
.text-btn { gap: 6px; font-size: 13px }
</style>
