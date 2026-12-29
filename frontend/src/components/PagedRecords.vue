<script setup>
import { ChevronLeft, ChevronRight, RefreshCw, Search, X } from 'lucide-vue-next'
import { useRoute } from 'vue-router'
import { usePage } from '../composables/useData'
import { statusLabel } from '../utils/status'
import LoadState from './LoadState.vue'

const emit = defineEmits(['refresh'])
const props = defineProps({ module: String, placeholder: String, states: Array, labels: Object })
const { status: requested, q } = useRoute().query
const { data, total, pending, page, pages, search, term, status, error, reload } = usePage(props.module, 10, props.states?.includes(requested) ? requested : '',
  typeof q === 'string' ? q.slice(0, 64) : '')
function firstPage() {
  if (page.value === 1) reload()
  else page.value = 1
}
function reset() {
  term.value = ''
  status.value = ''
  search()
}
defineExpose({ reload, firstPage, reset })
</script>

<template>
  <section class="card records" :aria-busy="pending">
    <slot name="summary" :filter="status" :choose="s => status = s" />
    <form class="filters" role="search" @submit.prevent="search">
      <label class="field">
        <Search :size="17" />
        <input v-model="term" :placeholder="placeholder" :aria-label="placeholder" maxlength="64" />
        <button type="button" class="icon-btn" v-if="term" aria-label="清空搜索" @click="term = ''; search()"><X :size="15" /></button>
      </label>
      <select class="select" v-model="status" aria-label="按状态筛选">
        <option value="">全部状态</option>
        <option v-for="s of states" :key="s" :value="s">{{ labels?.[s] || statusLabel(s) }}</option>
      </select>
      <button class="text-btn" type="button" v-if="term || status" @click="reset">重置</button>
      <button class="btn reset" type="button" :disabled="pending" @click="reload(); emit('refresh')"><RefreshCw :size="15" :class="{ spin: pending }" />刷新</button>
    </form>
    <LoadState :pending="pending && !data" :error="error" :empty="!data?.records.length"
      :hint="term || status ? '没有匹配的记录，请调整搜索条件' : '暂无记录'" @retry="reload">
      <slot :records="data.records" />
    </LoadState>
    <footer class="pagination" v-if="data && !error">
      <span>共 {{ total }} 条记录</span>
      <button class="icon-btn" aria-label="上一页" :disabled="pending || page <= 1" @click="page--"><ChevronLeft :size="17" /></button>
      <span>第 {{ page }} / {{ pages }} 页</span>
      <button class="icon-btn" aria-label="下一页" :disabled="pending || page >= pages" @click="page++"><ChevronRight :size="17" /></button>
    </footer>
  </section>
</template>
