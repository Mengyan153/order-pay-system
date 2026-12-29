<script setup>
import { onMounted, onUnmounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Bell, ChevronDown, ChevronRight, LogOut, Menu, PanelLeft, X } from 'lucide-vue-next'
import { navigation } from '../router'
import { useAction } from '../composables/useData'
import { api } from '../api'
const router = useRouter()
const { run, busy } = useAction()
const logout = () => run(async () => {
  await api.logout()
  await router.replace('/admin/login')
})

const route = useRoute()
const compact = ref(localStorage.getItem('compact') === 'true')
const menu = ref(false)
const profile = ref(false)

const small = window.matchMedia('(max-width: 860px)')
const mobile = ref(small.matches)
const resize = () => { mobile.value = small.matches; menu.value = false }
const close = () => { profile.value = false; menu.value = false }
const keydown = event => { if (event.key === 'Escape') close() }
watch(() => route.fullPath, close)
onMounted(() => {
  small.addEventListener('change', resize)
  window.addEventListener('keydown', keydown)
})
onUnmounted(() => {
  small.removeEventListener('change', resize)
  window.removeEventListener('keydown', keydown)
})

function toggleSidebar() {
  if (mobile.value) menu.value = !menu.value
  else {
    compact.value = !compact.value
    localStorage.setItem('compact', String(compact.value))
  }
}
</script>

<template>
  <div class="shell admin" :class="{ compact: compact && !mobile, expanded: menu }" @click="profile = false">
    <a class="skip" href="#content">跳转到内容</a>
    <div v-if="menu" class="scrim" @click="close" />
    <aside class="sidebar" :inert="mobile && !menu">
      <div class="logo-row">
        <RouterLink class="logo" to="/admin" aria-label="首页" @click="close">
          <img src="/mark.svg" width="36" height="40" alt="" /><span class="wordmark">隐私合规的多渠道支付与智能通知订单系统</span>
        </RouterLink>
        <button v-if="mobile" class="icon-btn" aria-label="收起导航" @click="close"><X /></button>
      </div>
      <nav aria-label="主导航">
        <section v-for="group in navigation" :key="group.title">
          <h2>{{ group.title }}</h2>
          <RouterLink v-for="link in group.links" :key="link.path" :to="link.path" :title="link.title" @click="close">
            <component :is="link.icon" :size="20" /><span>{{ link.title }}</span>
          </RouterLink>
        </section>
      </nav>
      <div class="sidebar-bottom">
        <RouterLink class="privacy-tile" to="/admin/audit" @click="close">
          <img src="/shield.svg" alt="" width="68" height="68" />
          <strong>隐私保护已开启</strong><span>手机号与银行卡号自动脱敏</span>
        </RouterLink>
      </div>
    </aside>
    <div class="workspace" :inert="menu">
      <header class="topbar">
        <button class="icon-btn panel-toggle" :aria-label="mobile || compact ? '展开导航' : '收起导航'" @click="toggleSidebar">
          <Menu v-if="mobile" :size="22" /><PanelLeft v-else :size="20" />
        </button>
        <div class="crumb"><span>{{ route.meta.group }}</span><ChevronRight :size="15" /><b>{{ route.meta.title }}</b></div>
        <RouterLink to="/admin/notify" aria-label="消息通知" class="icon-btn notify"><Bell :size="20" /></RouterLink>
        <div class="profile" @click.stop @focusout="!$event.currentTarget.contains($event.relatedTarget) && (profile = false)">
          <button :aria-expanded="profile" aria-label="用户选项" @click="profile = !profile">
            <span class="avatar" aria-hidden="true">
              <svg width="35" height="35" viewBox="0 0 36 36"><circle cx="18" cy="14" r="6.4" fill="currentColor"/><path d="M5 34c2-9 5-12 13-12s12 3 13 12" fill="currentColor"/></svg>
            </span>
            <span>管理员</span><ChevronDown :size="15" />
          </button>
          <div class="popover user-menu" v-if="profile">
            <small>管理员</small>
            <RouterLink to="/admin/audit?tab=logs" @click="profile = false">操作审计日志</RouterLink>
            <button @click="logout" :disabled="busy"><LogOut :size="15"/> 退出登录</button>
          </div>
        </div>
      </header>
      <main id="content"><slot /></main>
    </div>

  </div>
</template>

<style scoped>
.notify { margin-left:auto }
.sidebar { background:linear-gradient(175deg,#172852,#101a37 65%); border:0 }
.sidebar .logo { color:white }
.sidebar nav h2 { color:#91a2c8 }
.sidebar nav a { color:#ced9ef }
.sidebar nav a:hover { background:#ffffff12; color:white }
.sidebar nav a.router-link-active { background:linear-gradient(115deg,#356ef9,#5256f4); color:white }
.privacy-tile { background:#ffffff0b; border:1px solid #ffffff12 }
.privacy-tile::before,.privacy-tile::after { opacity:.13 }
.privacy-tile strong { color:white }
.privacy-tile span { color:#adbfdf }
@media(max-width:420px){ .crumb {display:none} }
</style>
