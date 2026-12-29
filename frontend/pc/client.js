import { createApp } from 'vue'
import { createRouter, createWebHashHistory } from 'vue-router'
import Client from './Client.vue'
import Shop from './Shop.vue'
import '../src/style.css'
import './pc.css'

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    { path:'/order', name:'order', component:Shop, meta:{title:'学习商店'} },
    { path:'/orders', name:'orders', component:()=>import('./Purchases.vue'), meta:{title:'我的订单'} },
    { path:'/checkout', name:'checkout', component:()=>import('../src/views/Checkout.vue'), meta:{title:'收银台'} },
    { path:'/:pathMatch(.*)*', redirect:'/order' },
  ],
  scrollBehavior: (_to, _from, saved) => saved || { top:0 },
})
router.afterEach(to => { document.title = to.meta.title + ' · 隐私合规的多渠道支付与智能通知订单系统' })
// The standalone backend also forwards bookmarked paths to index.html.
const legacy = location.pathname
if (/^\/admin(?:\/|$)/.test(legacy) || ['/promo','/notify','/audit'].includes(legacy)) {
  location.replace('/admin.html#' + legacy + location.search)
} else if (['/order','/checkout','/orders'].includes(legacy)) {
  location.replace('/index.html#' + legacy + location.search)
} else {
  createApp(Client).use(router).mount('#app')
}
