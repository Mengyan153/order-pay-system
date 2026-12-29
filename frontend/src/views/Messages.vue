<script setup>
import { onMounted, ref } from 'vue'
import { FlaskConical, RotateCw, TriangleAlert } from 'lucide-vue-next'
import { api } from '../api'
import { toast, useAction } from '../composables/useData'
import { date, channelLabel, lastOrder } from '../utils/status'
import PagedRecords from '../components/PagedRecords.vue'
import CopyValue from '../components/CopyValue.vue'
import StatusPill from '../components/StatusPill.vue'

const list = ref()
const smsFault = ref(false)
const { run, busy } = useAction()
const labels = { PENDING: '发送中', SUCCESS: '发送成功', FAIL: '发送失败' }

onMounted(async () => {
  try { smsFault.value = !!(await api.smsFault()).enabled } catch { /* ignore */ }
})

const toggleFault = () => run(async () => {
  const next = !smsFault.value
  smsFault.value = (await api.setSmsFault(next)).enabled
  toast(smsFault.value ? '已开启短信网关故障：后续支付仍会成功，但短信将失败并进入重试' : '已关闭短信网关故障')
})

const fail = () => run(async () => {
  await api.mockFail(lastOrder() || 'DEMO-ORDER')
  toast('已写入一条短信发送失败记录，可观察自动重试')
  list.value?.reset()
  list.value?.firstPage()
})

const retry = id => run(async () => {
  if (id) {
    await api.retry(id)
    toast('通知已重新发送')
  } else {
    const { retriedSuccess } = await api.retryAll()
    toast(retriedSuccess ? '已成功重发 ' + retriedSuccess + ' 条通知' : '暂无可重试的通知')
  }
  await list.value?.reload()
})
</script>

<template>
  <div class="page-head">
    <div>
      <h1>通知监控台</h1>
      <p class="sub">支付成功后异步投递站内信 / 邮件 / 短信，互不阻塞主交易</p>
    </div>
    <div class="actions">
      <button class="btn" :class="{ warn: smsFault }" :disabled="busy" @click="toggleFault">
        <TriangleAlert :size="16" />{{ smsFault ? '短信故障：开' : '模拟短信网关故障' }}
      </button>
      <button class="btn" :disabled="busy" @click="fail"><FlaskConical :size="16" />写入失败样本</button>
      <button class="btn primary" :disabled="busy" @click="retry()"><RotateCw :size="16" />批量重试失败通知</button>
    </div>
  </div>
  <PagedRecords ref="list" module="notify" placeholder="搜索订单号或通知内容" :labels="labels" :states="Object.keys(labels)" v-slot="{ records }">
    <div class="table-scroll">
      <table>
        <thead><tr><th>订单号</th><th>渠道</th><th>通知内容</th><th>状态</th><th>重试次数</th><th>创建时间</th><th class="end">操作</th></tr></thead>
        <tbody>
          <tr v-for="item in records" :key="item.id">
            <td data-label="订单号"><CopyValue :value="item.orderNo" /></td>
            <td data-label="渠道">{{ channelLabel(item.channel) }}</td>
            <td class="wrap" data-label="通知内容">{{ item.content }}</td>
            <td data-label="状态"><StatusPill :value="item.status" :label="labels[item.status]" /></td>
            <td data-label="重试次数">{{ item.retryCount }}{{ item.status === 'FAIL' ? ' / 3' : '' }}</td>
            <td data-label="创建时间"><time>{{ date(item.createdAt) }}</time></td>
            <td class="end" data-label="操作">
              <button v-if="item.status === 'FAIL' && item.retryCount < 3" class="text-btn" :disabled="busy" @click="retry(item.id)">重试</button>
              <span class="muted" v-else>{{ item.status === 'FAIL' ? '已达上限·异常告警' : '—' }}</span>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </PagedRecords>
  <p>失败通知最多自动重试 3 次，退避 15 / 30 / 60 秒。开启「短信网关故障」后，支付仍会成功，仅短信通道失败并进入重试队列。</p>
</template>

<style scoped>
.sub { margin:4px 0 0; color:var(--muted); font-size:13px; font-weight:400 }
p { color: var(--muted); font-size: 13px; margin: 15px 3px }
.actions { gap: 9px; flex-wrap:wrap }
.btn.warn { color:#c45c1a; border-color:#f0c2a0; background:#fff6ef }
td.wrap { font-size: 13px; line-height: 1.7; color: var(--secondary) }
@media (max-width: 640px) {
  .page-head { align-items:flex-start; flex-direction:column }
  .actions .btn { padding-inline: 8px; gap: 5px }
}
</style>
