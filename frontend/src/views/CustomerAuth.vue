<script setup>
import { computed, ref, watch } from 'vue'
import { ArrowRight, KeyRound, Smartphone, UserRound } from 'lucide-vue-next'
import { useRoute, useRouter } from 'vue-router'
import { api } from '../api'
import { toast, useAction } from '../composables/useData'
import { isPhone } from '../utils/status'

const props = defineProps({ mode: { type: String, default: 'login' } })
const register = computed(() => props.mode === 'register')
const route = useRoute()
const router = useRouter()
const phone = ref('')
const password = ref('')
const confirm = ref('')
const nickname = ref('')
const { run, busy } = useAction()

watch(register, () => { confirm.value = '' })

function passwordOk(value) {
  return value.length >= 8 && value.length <= 32 && /[A-Za-z]/.test(value) && /\d/.test(value)
}

async function submit() {
  await run(async () => {
    if (!isPhone(phone.value)) throw new Error('请输入正确的 11 位手机号')
    if (!passwordOk(password.value)) throw new Error('密码须为 8-32 位，且同时包含字母和数字')
    if (register.value) {
      if (password.value !== confirm.value) throw new Error('两次输入的密码不一致')
      await api.register({ phone: phone.value, password: password.value, nickname: nickname.value || undefined })
      toast('注册成功，已自动登录')
    } else {
      await api.loginUser({ phone: phone.value, password: password.value })
      toast('登录成功')
    }
    const next = String(route.query.next || '/order')
    await router.replace(next.startsWith('/admin') ? '/order' : next)
  })
}
</script>

<template>
  <main class="auth">
    <section class="card">
      <RouterLink class="logo" to="/order"><img src="/mark.svg" alt="" /><span class="wordmark">隐私合规的多渠道支付与智能通知订单系统</span></RouterLink>
      <h1>{{ register ? '注册账号' : '用户登录' }}</h1>
      <p>{{ register ? '注册后可下单、支付并查看本人订单' : '使用注册手机号登录商城' }}</p>
      <form @submit.prevent="submit">
        <label class="field"><Smartphone :size="18" />
          <input v-model.trim="phone" type="tel" maxlength="11" inputmode="numeric" placeholder="手机号" autocomplete="username" required />
        </label>
        <label v-if="register" class="field"><UserRound :size="18" />
          <input v-model.trim="nickname" maxlength="32" placeholder="昵称（可选）" autocomplete="nickname" />
        </label>
        <label class="field"><KeyRound :size="18" />
          <input v-model="password" type="password" minlength="8" maxlength="32" :placeholder="register ? '设置密码（字母+数字，8-32 位）' : '登录密码'" :autocomplete="register ? 'new-password' : 'current-password'" required />
        </label>
        <label v-if="register" class="field"><KeyRound :size="18" />
          <input v-model="confirm" type="password" minlength="8" maxlength="32" placeholder="再次确认密码" autocomplete="new-password" required />
        </label>
        <button class="btn primary wide" :disabled="busy">{{ register ? '注册并登录' : '登录' }} <ArrowRight :size="17" /></button>
      </form>
      <p class="switch">
        <template v-if="register">已有账号？<RouterLink :to="{ path: '/login', query: route.query }">去登录</RouterLink></template>
        <template v-else>还没有账号？<RouterLink :to="{ path: '/register', query: route.query }">立即注册</RouterLink></template>
      </p>
    </section>
  </main>
</template>

<style scoped>
.auth { min-height:100dvh; display:grid; place-items:center; background:radial-gradient(ellipse at 15% 10%,#d9e7ff,transparent 55%),radial-gradient(ellipse at 85% 90%,#e3ddff,transparent 55%),#f6f9ff }
section { padding:clamp(24px,5vw,42px); width:min(430px,92vw); box-shadow:0 20px 80px #26449016 }
.logo { display:flex; align-items:center; gap:9px; font-size:15px; font-weight:650; letter-spacing:0 }
.logo img { width:32px }
h1 { margin:26px 0 5px }
p { color:var(--secondary); margin-bottom:24px }
form { display:grid; gap:14px }
.switch { margin:22px 0 0; text-align:center; font-size:14px }
.switch a { color:var(--primary); font-weight:550 }
</style>
