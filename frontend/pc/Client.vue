<script setup>
import { ShieldCheck } from 'lucide-vue-next'
import Feedback from './Feedback.vue'
</script>
<template>
  <div class="store">
    <header class="store-nav">
      <div class="limit">
        <RouterLink to="/order" class="brand"><img src="/mark.svg" alt="" /><span class="wordmark">隐私合规的多渠道支付与智能通知订单系统</span></RouterLink>
        <nav aria-label="主导航">
          <RouterLink to="/order">学习商店</RouterLink>
          <RouterLink to="/orders">我的订单</RouterLink>
          <RouterLink to="/checkout">收银台</RouterLink>
        </nav>
      </div>
    </header>
    <main class="limit"><RouterView /></main>
    <footer class="limit"><ShieldCheck :size="16"/> 支付信息经加密传输，仅用于本单结算</footer>
    <Feedback />
  </div>
</template>
