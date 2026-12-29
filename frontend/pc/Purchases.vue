<script setup>
import { ref } from 'vue'
import { onReturn } from './onReturn'
import { ShoppingBag } from 'lucide-vue-next'
import PagedRecords from '../src/components/PagedRecords.vue'
import StatusPill from '../src/components/StatusPill.vue'
import CopyValue from '../src/components/CopyValue.vue'
import { orderStates, checkoutLink, date, money, canClose } from '../src/utils/status'
const art = {
  '软件架构精品课': 'course',
  'Java 企业级开发实战': 'java',
  '隐私与支付安全课': 'security',
  '云原生微服务实战': 'cloud',
  '设计模式实战手册': 'book',
  '年度会员套餐': 'vip',
}
const list = ref()
onReturn(()=>list.value?.reload())
</script>
<template>
  <div class="page-head">
    <div><h1>我的订单</h1><p class="muted">仅显示当前浏览器创建的订单</p></div>
    <RouterLink class="btn primary" to="/order"><ShoppingBag :size="17"/>继续选购</RouterLink>
  </div>
  <PagedRecords ref="list" module="order" placeholder="查找商品或订单号" :states="orderStates" v-slot="{records}">
    <div class="purchase" v-for="row in records" :key="row.orderNo">
      <img :src="'/'+(art[row.productName] || 'wallet')+'.svg'" alt=""/>
      <div><h3>{{ row.productName }}</h3><CopyValue :value="row.orderNo"/></div>
      <time>{{ date(row.createdAt) }}</time>
      <strong class="num">{{ money(row.payAmount) }}</strong>
      <StatusPill :value="row.status"/>
      <RouterLink class="btn" :class="{primary:canClose(row.status)}" :to="checkoutLink(row.orderNo)">
        {{ canClose(row.status) ? '继续支付' : '查看详情' }}
      </RouterLink>
    </div>
  </PagedRecords>
</template>
<style scoped>
.page-head p { margin-top:5px }
.purchase { display:grid; grid-template-columns:64px 1fr 175px 110px 105px 100px; gap:18px; align-items:center; justify-items:start; border-top:1px solid var(--line); padding:22px 26px }
.purchase:hover { background:#fafaff }
img { width:64px; height:56px; object-fit:contain }
h3 { margin-bottom:5px; overflow-wrap:anywhere }
time { color:var(--secondary) }
strong { font-size:17px }
</style>
