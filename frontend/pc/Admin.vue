<script setup>
import { ref, watch, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ArrowRight, LockKeyhole, Search, LogOut, PanelLeft, ShieldCheck, ChevronRight } from 'lucide-vue-next'
import { api } from '../src/api'
import { useResource, useAction, toast } from '../src/composables/useData'
import LoadState from '../src/components/LoadState.vue'
import Feedback from './Feedback.vue'
defineProps({pages:Array})
const router = useRouter()
const route = useRoute()
const {data:session,pending,error,reload} = useResource(api.session)
const {busy,run} = useAction()
const password = ref('')
const compact = ref(localStorage.getItem('pc.compact')==='1')
const query = ref('')
const input = ref()
watch(compact, v=>localStorage.setItem('pc.compact',v?'1':'0'))
const login = ()=>run(async()=>{
  session.value=await api.login(password.value)
  password.value=''
})
const logout = ()=>run(async()=>{
  await api.logout()
  session.value=null
  query.value=''
  await router.replace('/admin')
  await reload()
})
function search() {
  if(!query.value.trim()) return
  router.push({path:'/admin/orders',query:{q:query.value.trim()}})
  query.value=''
  input.value.blur()
}
function key(e) {
  if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase()==='k' && input.value && !document.querySelector('dialog[open]')) {
    e.preventDefault()
    input.value.focus()
    input.value.select()
  }
}
function expired() {
  session.value=null
  toast('会话已过期，请重新登录',true)
  reload()
}
onMounted(()=>{ window.addEventListener('keydown',key); window.addEventListener('session-expired',expired) })
onUnmounted(()=>{ window.removeEventListener('keydown',key); window.removeEventListener('session-expired',expired) })
</script>
<template>
  <div class="ops" :class="{narrow:compact}">
    <LoadState :pending="pending" :error="error" @retry="reload">
      <section v-if="!session?.authenticated" class="signin">
        <div class="access">
          <div class="intro">
            <a class="brand" href="/index.html"><img src="/mark.svg" alt=""/><span class="wordmark">隐私合规的多渠道支付与智能通知订单系统</span></a>
            <img class="shield" alt="" src="/shield.svg"/>
            <h1>运营管理中心</h1>
            <p>管理订单与优惠，跟踪通知和交易流水。</p>
          </div>
          <form @submit.prevent="login">
            <h2>管理员登录</h2>
            <p>验证身份后进入工作台</p>
            <label class="field-label" for="pwd">管理密码</label>
            <div class="field"><LockKeyhole :size="17"/><input autofocus type="password" id="pwd" autocomplete="current-password" v-model="password" required placeholder="请输入密码"/></div>
            <p v-if="!session?.configured">请先在服务端配置 ADMIN_PASSWORD</p>
            <button class="btn primary wide" :disabled="busy || !password || !session?.configured">登录 <ArrowRight :size="18"/></button>
          </form>
        </div>
      </section>
      <template v-else>
        <aside class="rail">
          <RouterLink class="brand" to="/admin" aria-label="运营概览"><img src="/mark.svg" alt=""/><span class="wordmark">隐私合规的多渠道支付与智能通知订单系统</span></RouterLink>
          <nav aria-label="运营导航">
            <template v-for="(link,i) in pages" :key="link.path">
              <small v-if="i===0 || i===3">{{ i===0 ? '业务管理' : '运营与审计' }}</small>
              <RouterLink :to="link.path" :title="link.meta.title"><component :is="link.meta.icon" :size="19"/><span>{{ link.meta.title }}</span></RouterLink>
            </template>
          </nav>
          <div class="rail-foot">
            <button @click="logout" :disabled="busy" title="退出登录"><LogOut :size="18"/><span>退出登录</span></button>
          </div>
        </aside>
        <div class="ops-area">
          <header class="ops-bar">
            <button class="icon-btn" @click="compact=!compact" title="切换侧栏" :aria-expanded="!compact"><PanelLeft :size="20"/></button>
            <span>运营中心</span><ChevronRight :size="14"/><b>{{ route.meta.title }}</b>
            <form class="field omni" role="search" @submit.prevent="search">
              <Search :size="16"/><input type="search" ref="input" v-model="query" placeholder="查找订单号或商品" aria-label="全局订单搜索" maxlength="64"/><kbd>Ctrl K</kbd>
            </form>
            <span class="operator"><ShieldCheck :size="18"/>管理员</span>
          </header>
          <main><RouterView/></main>
        </div>
      </template>
    </LoadState>
    <Feedback/>
  </div>
</template>
<style scoped>
.signin { min-height:100vh; display:grid; place-items:center; background:radial-gradient(ellipse at 10% 12%,#e0e9ff,transparent 58%),#f6f7fc }
.access { display:grid; grid-template-columns:1fr 1.15fr; background:white; width:890px; min-height:480px; border-radius:24px; box-shadow:0 25px 80px #1d28511a; overflow:hidden }
.intro { padding:40px; background:radial-gradient(circle at 50% 46%,#485bcb,transparent 44%),linear-gradient(150deg,#141b37,#2a3682); color:white; text-align:center }
.intro .brand { display:flex }
.shield { display:block; margin:38px auto 16px; height:178px }
.intro p { margin-top:12px; color:#d5dcff }
.signin form { display:flex; flex-direction:column; align-items:start; padding:56px; justify-content:center }
.signin h2 { font-size:26px }
.signin form p { color:var(--secondary); margin:7px 0 30px }
.signin form .text-btn { margin-top:12px; font-size:13px }
.signin .wide { margin:28px 0 18px }
.signin form a { align-self:center; color:var(--secondary) }
</style>
