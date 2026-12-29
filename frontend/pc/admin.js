import { createApp } from 'vue'
import { createRouter, createWebHashHistory } from 'vue-router'
import { LayoutDashboard, ClipboardList, TicketPercent, Mail, ShieldCheck } from 'lucide-vue-next'
import Admin from './Admin.vue'
import '../src/style.css'
import './pc.css'

const pages = [
  ['/admin','运营概览', LayoutDashboard, ()=>import('./Overview.vue')],
  ['/admin/orders','订单管理', ClipboardList, ()=>import('./Ledger.vue')],
  ['/admin/promo','优惠规则', TicketPercent, ()=>import('../src/views/Promotions.vue')],
  ['/admin/notify','通知监控台', Mail, ()=>import('../src/views/Messages.vue')],
  ['/admin/audit','隐私审计', ShieldCheck, ()=>import('../src/views/PrivacyAudit.vue')],
]
const routes = pages.map(([path,title,icon,component])=>({path, component, meta:{title,icon,admin:true}}))
const openDetail = to=>({path:'/admin/orders',query:{detail:to.query.orderNo}})
const router = createRouter({
  history:createWebHashHistory(),
  routes:[...routes,
    {path:'/admin/detail', redirect:openDetail},
    {path:'/checkout',name:'checkout',redirect:openDetail},
    {path:'/order',beforeEnter:()=>{location.assign('/index.html');return false},component:Admin},
    ...['audit','promo','notify'].map(key=>({path:'/'+key,redirect:'/admin/'+key})),
    {path:'/:pathMatch(.*)*',redirect:'/admin'}],
  scrollBehavior:(to,from,saved)=>to.path===from.path ? false : saved || {top:0},
})
router.afterEach(to=>{document.title=to.meta.title+' · 隐私合规的多渠道支付与智能通知订单系统'})
createApp(Admin,{pages:routes}).use(router).mount('#app')
