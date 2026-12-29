import { createRouter, createWebHistory } from 'vue-router'
import { BadgePercent, ClipboardList, CreditCard, Mail, ShieldCheck, ShoppingBag, LayoutDashboard } from 'lucide-vue-next'
import OrderCreate from '../views/OrderCreate.vue'
import { api } from '../api'

const orders = () => import('../views/Orders.vue')
const checkout = () => import('../views/Checkout.vue')
const auth = () => import('../views/CustomerAuth.vue')
export const customer = [
  { path: '/order', name: 'order', title: '商品选购', icon: ShoppingBag, component: OrderCreate },
  { path: '/checkout', name: 'checkout', title: '收银台', icon: CreditCard, component: checkout },
  { path: '/orders', name: 'orders', title: '我的订单', icon: ClipboardList, component: orders },
]
export const navigation = [
  { title: '业务管理', links: [
    { path: '/admin', title: '经营概览', icon: LayoutDashboard, component: () => import('../views/Dashboard.vue') },
    { path: '/admin/orders', title: '订单管理', icon: ClipboardList, component: orders },
    { path: '/admin/promo', title: '优惠规则', icon: BadgePercent, component: () => import('../views/Promotions.vue') },
  ] },
  { title: '运营与安全', links: [
    { path: '/admin/notify', title: '通知监控台', icon: Mail, component: () => import('../views/Messages.vue') },
    { path: '/admin/audit', title: '隐私审计', icon: ShieldCheck, component: () => import('../views/PrivacyAudit.vue') },
  ] },
]
const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', name: 'login', component: auth, props: { mode: 'login' }, meta: { title: '用户登录', auth: true } },
    { path: '/register', name: 'register', component: auth, props: { mode: 'register' }, meta: { title: '用户注册', auth: true } },
    ...customer.map(({ path, name, title, component }) => ({ path, name, component, meta: { title, customer: true } })),
    ...navigation.flatMap(group => group.links.map(({ path, component, title }) => ({
      path, component, meta: { admin: true, title, group: group.title },
    }))),
    { path: '/admin/detail', component: checkout, meta: { admin: true, group: '订单管理', title: '订单详情' } },
    { path: '/admin/login', component: () => import('../views/Login.vue'), meta: { title: '管理后台登录' } },
    ...['promo','notify','audit'].map(page => ({ path: '/' + page, redirect: '/admin/' + page })),
    { path: '/:pathMatch(.*)*', redirect: '/order' },
  ],
  scrollBehavior: (_to, _from, saved) => saved || { top: 0 },
})
const adminLogin = to => ({ path: '/admin/login', query: { next: to.fullPath }, replace: true })
const userLogin = to => ({ path: '/login', query: { next: to.fullPath }, replace: true })
router.beforeEach(async (to, from) => {
  if (to.meta.admin && !from.meta.admin && !await api.session().then(s => s.authenticated).catch(() => false)) return adminLogin(to)
  // 商品页可游客浏览；收银台与「我的订单」需登录
  if (to.meta.customer && ['checkout', 'orders'].includes(to.name)) {
    const me = await api.me().catch(() => null)
    if (!me?.authenticated) return userLogin(to)
  }
})
window.addEventListener('session-expired', () => {
  if (router.currentRoute.value.meta.admin) router.replace(adminLogin(router.currentRoute.value))
})
router.afterEach(to => { document.title = to.meta.title + ' · 隐私合规的多渠道支付与智能通知订单系统' })
export default router
