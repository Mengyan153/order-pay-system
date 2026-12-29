<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ChevronLeft, ChevronRight, RefreshCw, Search, Download } from 'lucide-vue-next'
import { usePage, toast } from '../src/composables/useData'
import { date, orderStates, statusLabel } from '../src/utils/status'
import LoadState from '../src/components/LoadState.vue'
import OrderRows from './OrderRows.vue'
import OrderDrawer from './OrderDrawer.vue'
import { onReturn } from './onReturn'
const route = useRoute()
const router = useRouter()
const detail = ref('')
const {data,term,status,page,pages,total,search,error,pending,reload}=usePage('order',10,
  orderStates.includes(route.query.status)?route.query.status:'',String(route.query.q || '').slice(0,64))
onReturn(reload)
watch(()=>route.fullPath,()=>{
  term.value=String(route.query.q || '').slice(0,64)
  status.value=orderStates.includes(route.query.status)?route.query.status:''
  detail.value=String(route.query.detail || '')
  search()
},{immediate:true})
function close(){
  detail.value=''
  if(route.query.detail) {
    const {detail,...query}=route.query
    router.replace({query})
  }
}
function reset(){
  status.value=''
  term.value=''
  search()
  router.replace({query:{}})
}
function csvCell(value) {
  const text=String(value??'')
  const escaped=/^[\s]*[=+@-]/.test(text) ? "'"+text : text
  return '"'+escaped.replaceAll('"','""')+'"'
}
function download(){
  const rows=[['订单号','商品名称','手机号','订单金额','状态','创建时间'],
    ...data.value.records.map(r=>[r.orderNo,r.productName,r.userPhone,r.payAmount,statusLabel(r.status),date(r.createdAt)])]
  const csv=rows.map(row=>row.map(csvCell).join(',')).join('\r\n')
  const link=document.createElement('a')
  link.href=URL.createObjectURL(new Blob(['\ufeff',csv],{type:'text/csv;charset=utf-8'}))
  link.download='订单-第'+page.value+'页.csv'
  link.click()
  setTimeout(()=>URL.revokeObjectURL(link.href),1000)
  toast('已导出本页 '+(rows.length-1)+' 条订单')
}
</script>
<template>
  <div class="page-head"><h1>订单管理</h1>
    <button class="btn" :disabled="pending || !!error || !data?.records.length" @click="download"><Download :size="16"/>导出本页</button>
  </div>
  <section class="card records" :aria-busy="pending">
    <div class="tools">
      <button v-for="s of ['',...orderStates]" :key="s" :aria-pressed="status===s" @click="status=s">{{ s?statusLabel(s):'全部订单' }}</button>
    </div>
    <form class="filters" role="search" @submit.prevent="search">
      <div class="field"><Search :size="17"/><input type="search" v-model="term" placeholder="输入订单号或商品名称" aria-label="筛选订单" maxlength="64"/></div>
      <button class="btn primary">查询</button>
      <button type="button" class="text-btn" v-if="term || status" @click="reset">重置</button>
      <button type="button" class="btn reset" :disabled="pending" @click="reload"><RefreshCw :size="15" :class="{spin:pending}"/>刷新</button>
    </form>
    <LoadState :pending="pending && !data" :error="error" :empty="!data?.records.length" hint="没有匹配的订单" @retry="reload">
      <OrderRows :rows="data.records" full @detail="detail=$event"/>
    </LoadState>
    <footer class="pagination" v-if="data && !error">
      <span>共 {{ total }} 条订单</span>
      <button class="icon-btn" aria-label="上一页" :disabled="pending || page<=1" @click="page--"><ChevronLeft :size="16"/></button>
      <span>第 {{ page }} / {{ pages }} 页</span>
      <button class="icon-btn" aria-label="下一页" :disabled="pending || page>=pages" @click="page++"><ChevronRight :size="16"/></button>
    </footer>
  </section>
  <OrderDrawer v-if="detail" :key="detail" :id="detail" @close="close" @changed="reload"/>
</template>
<style scoped>
.tools { display:flex; gap:26px; border-bottom:1px solid var(--line); padding:0 var(--space) }
.tools button { padding:18px 2px 15px; border-bottom:3px solid transparent; color:var(--secondary) }
.tools button:hover,.tools button[aria-pressed=true] { color:var(--primary) }
.tools button[aria-pressed=true] { font-weight:650; border-color:currentColor }
</style>
