<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { LockKeyhole } from 'lucide-vue-next'
import CopyValue from '../components/CopyValue.vue'
import StatusPill from '../components/StatusPill.vue'
import PagedRecords from '../components/PagedRecords.vue'
import { date, channelLabel } from '../utils/status'

const route = useRoute()
const logs = computed(() => route.query.tab === 'logs')
</script>

<template>
  <div class="page-head"><h1>隐私审计</h1><span class="protected"><LockKeyhole :size="15" />敏感字段已脱敏</span></div>
  <nav class="tabs" aria-label="审计类型">
    <RouterLink to="/admin/audit" :class="{ selected: !logs }">交易流水</RouterLink>
    <RouterLink to="/admin/audit?tab=logs" :class="{ selected: logs }">操作审计日志</RouterLink>
  </nav>

  <PagedRecords v-if="!logs" key="pay" module="pay" placeholder="搜索流水号或订单号" :states="['INIT', 'SUCCESS', 'FAIL', 'CLOSED', 'REFUNDED']" v-slot="{ records }">
    <div class="table-scroll">
      <table>
        <thead><tr><th>支付流水号</th><th>订单号</th><th>支付渠道</th><th>银行卡号</th><th>状态</th><th>回调时间</th></tr></thead>
        <tbody>
          <tr v-for="item in records" :key="item.id">
            <td data-label="支付流水号"><CopyValue :value="item.tradeNo" label="支付流水号" /></td>
            <td data-label="订单号"><RouterLink :to="{ path:'/admin/detail', query:{ orderNo:item.orderNo } }" class="order-link">{{ item.orderNo }}</RouterLink></td>
            <td data-label="支付渠道">{{ channelLabel(item.channel) }}</td>
            <td data-label="银行卡号">{{ item.bankCardNo || '—' }}</td>
            <td data-label="状态"><StatusPill :value="item.payStatus" /></td>
            <td data-label="回调时间"><time>{{ date(item.callbackAt) }}</time></td>
          </tr>
        </tbody>
      </table>
    </div>
  </PagedRecords>
  <PagedRecords v-else key="audit" module="audit" placeholder="搜索操作人、操作或接口" :states="['SUCCESS','FAIL']" v-slot="{ records }">
    <div class="table-scroll">
      <table>
        <thead><tr><th>操作人</th><th>操作</th><th>访问接口</th><th>客户端 IP</th><th>结果</th><th>操作时间</th></tr></thead>
        <tbody>
          <tr v-for="item in records" :key="item.id">
            <td data-label="操作人">{{ item.operator }}</td>
            <td data-label="操作">{{ item.detail }}</td>
            <td class="wrap" data-label="访问接口">{{ item.apiPath }}</td>
            <td data-label="客户端 IP">{{ item.clientIp }}</td>
            <td data-label="结果"><StatusPill :value="item.result" /></td>
            <td data-label="操作时间"><time>{{ date(item.createdAt) }}</time></td>
          </tr>
        </tbody>
      </table>
    </div>
  </PagedRecords>
</template>

<style scoped>
.protected { display: flex; align-items: center; gap: 7px; color: var(--positive); font-size: 13px }
.tabs { display: flex; border-bottom: 1px solid var(--stroke); gap: 25px; margin-bottom: 20px; color: var(--secondary) }
.tabs a { padding: 0 2px 12px; border-bottom: 2px solid transparent; font-size: 15px; font-weight: 550 }
.tabs .selected { color: var(--primary); border-color: currentColor }
.order-link { color: var(--primary); font-size: 13px }
.order-link:hover { text-decoration: underline }
</style>
