<script setup>
import CopyValue from '../src/components/CopyValue.vue'
import StatusPill from '../src/components/StatusPill.vue'
import { date,money } from '../src/utils/status'
defineProps({rows:Array,full:Boolean})
defineEmits(['detail'])
</script>
<template>
  <div class="table-scroll">
    <table>
      <thead><tr><th>订单号</th><th>商品名称</th><th v-if="full">手机号</th><th>订单金额</th><th>状态</th><th>创建时间</th><th class="end">操作</th></tr></thead>
      <tbody>
        <tr v-for="order in rows" :key="order.orderNo" @click="$emit('detail',order.orderNo)">
          <td><CopyValue :value="order.orderNo"/></td>
          <td><span class="crop" :title="order.productName">{{ order.productName }}</span></td>
          <td v-if="full">{{ order.userPhone }}</td>
          <td><b class="num">{{ money(order.payAmount) }}</b></td>
          <td><StatusPill :value="order.status"/></td>
          <td><time>{{ date(order.createdAt) }}</time></td>
          <td class="end"><button class="text-btn" @click.stop="$emit('detail',order.orderNo)">详情</button></td>
        </tr>
      </tbody>
    </table>
  </div>
</template>
<style scoped>
tbody tr { cursor:pointer }
tbody tr:hover { background:#f6f8ff }
@media(max-width:1300px) {
  td,th { padding:10px 8px; font-size:13px }
  td:first-child,th:first-child { padding-left:16px }
  td:last-child,th:last-child { padding-right:16px }
}
</style>
