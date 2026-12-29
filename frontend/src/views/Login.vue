<script setup>
import { ref } from 'vue'
import { ArrowRight, KeyRound } from 'lucide-vue-next'
import { useRoute, useRouter } from 'vue-router'
import { api } from '../api'
import { useAction, useResource } from '../composables/useData'
import LoadState from '../components/LoadState.vue'

const password = ref('')
const route = useRoute()
const router = useRouter()
const { data, pending, error, reload } = useResource(api.session)
const { run, busy } = useAction()
function login() {
  run(async () => {
    await api.login(password.value)
    const next = String(route.query.next || '/admin')
    await router.replace(next.startsWith('/admin') && router.resolve(next).meta.admin ? next : '/admin')
  })
}
</script>

<template>
  <main class="login">
    <section class="card">
      <div class="logo"><img src="/mark.svg" alt="" /><span class="wordmark">隐私合规的多渠道支付与智能通知订单系统</span></div>
      <h1>管理后台登录</h1>
      <p>管理订单、优惠与交易记录</p>
      <LoadState :pending="pending" :error="error" @retry="reload">
        <form v-if="data?.configured" @submit.prevent="login">
          <label class="field"><KeyRound :size="18" /><input type="password" aria-label="管理密码" placeholder="输入管理密码" v-model="password" required autocomplete="current-password" /></label>
          <button class="btn primary wide" :disabled="busy || !password">登录 <ArrowRight :size="17" /></button>
        </form>
        <p v-else>请先设置服务端环境变量 ADMIN_PASSWORD 并重启服务。</p>
      </LoadState>
    </section>
  </main>
</template>

<style scoped>
.login { min-height:100dvh; display:grid; place-items:center; background:radial-gradient(ellipse at 15% 10%,#d9e7ff,transparent 55%),radial-gradient(ellipse at 85% 90%,#e3ddff,transparent 55%),#f6f9ff }
section { padding:clamp(24px,5vw,42px); width:min(430px,92vw); box-shadow:0 20px 80px #26449016 }
.logo { display:flex; align-items:center; gap:9px; font-size:15px; font-weight:650; letter-spacing:0 }
.logo img { width:32px }
h1 { margin:26px 0 5px }
p { color:var(--secondary); margin-bottom:24px }
form { display:grid; gap:16px }
</style>
