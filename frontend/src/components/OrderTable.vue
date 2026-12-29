<script setup>
import { useRoute } from 'vue-router'
import { canClose, checkoutLink, date, money } from '../utils/status'
import CopyValue from './CopyValue.vue'
import StatusPill from './StatusPill.vue'

const route = useRoute()
defineProps({ orders: { type: Array, required: true }, full: Boolean })
</script>

<template>
  <div class="table-scroll">
    <table class="orders-table">
      <thead>
        <tr><th>订单号</th><th>商品名称</th><th v-if="full">手机号</th><th>应付金额</th><th>订单状态</th><th>创建时间</th><th class="end">操作</th></tr>
      </thead>
      <tbody>
        <tr v-for="order in orders" :key="order.orderNo">
          <td data-label="订单号"><CopyValue :value="order.orderNo" /></td>
          <td data-label="商品名称"><span class="crop" :title="order.productName">{{ order.productName }}</span></td>
          <td v-if="full" data-label="手机号">{{ order.userPhone }}</td>
          <td data-label="应付金额"><b class="num">{{ money(order.payAmount) }}</b></td>
          <td data-label="订单状态"><StatusPill :value="order.status" /></td>
          <td data-label="创建时间"><time>{{ date(order.createdAt) }}</time></td>
          <td class="end">
            <RouterLink class="text-btn" :to="route.meta.admin ? { path:'/admin/detail', query:{ orderNo:order.orderNo } } : checkoutLink(order.orderNo)">
              {{ !route.meta.admin && canClose(order.status) ? (order.status === 'PENDING' ? '去支付' : '继续支付') : '查看详情' }}
            </RouterLink>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>
