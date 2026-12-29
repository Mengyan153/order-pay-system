<script setup>
import { onMounted, ref } from 'vue'
import { LogOut, UserRound } from 'lucide-vue-next'
import { useRouter } from 'vue-router'
import { customer } from '../router'
import { api } from '../api'
import { useAction } from '../composables/useData'

const router = useRouter()
const me = ref(null)
const { run, busy } = useAction()

async function refresh() {
  try { me.value = await api.me() } catch { me.value = null }
}
onMounted(refresh)

function logout() {
  run(async () => {
    await api.logoutUser()
    me.value = { authenticated: false }
    await router.push('/login')
  })
}
</script>

<template>
  <div class="customer">
    <a href="#content" class="skip">跳转到内容</a>
    <header class="mast">
      <div class="inner">
        <RouterLink class="logo" to="/order"><img src="/mark.svg" alt="" /><span class="wordmark">隐私合规的多渠道支付与智能通知订单系统</span></RouterLink>
        <nav aria-label="主导航">
          <RouterLink v-for="link in customer" :key="link.path" :to="link.path">
            <component :is="link.icon" :size="18" />{{ link.title }}
          </RouterLink>
        </nav>
        <div class="account">
          <template v-if="me?.authenticated">
            <span class="who"><UserRound :size="16" />{{ me.nickname || me.maskedPhone }}</span>
            <button class="text-btn" :disabled="busy" @click="logout"><LogOut :size="15" />退出</button>
          </template>
          <template v-else>
            <RouterLink class="text-btn" to="/login">登录</RouterLink>
            <RouterLink class="btn" to="/register">注册</RouterLink>
          </template>
        </div>
      </div>
    </header>
    <main id="content"><slot /></main>
  </div>
</template>

<style scoped>
.customer { --gutter:clamp(16px,4vw,60px); min-height:100dvh; background:linear-gradient(180deg,#eef3ff 0,#f6f8fc 560px) }
.mast { background:white; border-bottom:1px solid var(--line) }
.inner, #content { max-width:calc(1184px + var(--gutter)*2); margin:auto; padding-inline:var(--gutter) }
.inner, nav, nav a, .account { display:flex; align-items:center }
.inner { min-height:74px; gap:24px }
.logo { font-size:15px; gap:9px; letter-spacing:0 }
.logo img { width:33px }
nav { align-self:stretch; gap:clamp(22px,3vw,52px); margin-left:clamp(12px,3vw,52px); margin-right:auto }
nav a { gap:8px; color:var(--secondary); height:100%; position:relative; font-weight:550; font-size:15px }
nav a:hover, .router-link-active:not(.logo) { color:var(--primary) }
nav .router-link-active:after { content:''; position:absolute; bottom:0; width:100%; height:3px; border-radius:5px; background:currentColor }
.account { gap:12px; margin-left:auto }
.who { display:flex; align-items:center; gap:6px; color:var(--secondary); font-size:14px; font-weight:550 }
.btn { min-height:36px; padding:7px 14px; font-size:13px }
@media(max-width:900px) { .inner{gap:16px} nav{margin-left:8px} }
@media(max-width:740px) {
  .inner { flex-wrap:wrap; gap:0 16px; padding-top:12px }
  .logo { font-size:14px }
  .logo img { width:27px }
  nav { order:4; width:100%; margin:4px 0 0; height:48px; justify-content:space-around; gap:6px }
  nav a { font-size:14px; gap:5px }
  .account { margin-left:auto }
  .who { max-width:110px; overflow:hidden; text-overflow:ellipsis; white-space:nowrap }
}
</style>
