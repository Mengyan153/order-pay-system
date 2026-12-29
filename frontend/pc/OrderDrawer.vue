<script setup>
import { ref, onMounted } from 'vue'
import { X, RefreshCw, ShieldCheck } from 'lucide-vue-next'
import { api } from '../src/api'
import { useResource } from '../src/composables/useData'
import { canClose, channelLabel, money, savings, date } from '../src/utils/status'
import CopyValue from '../src/components/CopyValue.vue'
import StatusPill from '../src/components/StatusPill.vue'
import LoadState from '../src/components/LoadState.vue'
const props=defineProps({id:String})
const emit=defineEmits(['close','changed'])
const dialog=ref()
const {data:order,error,pending,reload}=useResource(signal=>api.detail(props.id,signal))
const confirm=ref('')
const busy=ref(false)
const warning=ref('')
const note=ref('')
onMounted(()=>dialog.value.showModal())
async function act(){
  if(!confirm.value || busy.value) return
  busy.value=true
  warning.value=''
  try {
    const refund=confirm.value==='refund'
    if(refund) await api.refund(props.id)
    else await api.close(props.id)
    note.value=refund?'已完成全额退款':'订单已关闭'
  } catch(e) { warning.value=e.message }
  finally {
    confirm.value=''
    emit('changed')
    await reload()
    busy.value=false
  }
}
function close(){
  if(busy.value) return
  if(confirm.value) confirm.value=''
  else emit('close')
}
</script>
<template>
  <dialog ref="dialog" aria-label="订单详情" @cancel.prevent="close" @click.self="close">
    <article>
      <header class="row"><h2>订单详情</h2>
        <div class="actions">
          <button class="icon-btn" title="更新详情" :disabled="busy || pending || !!confirm" @click="reload"><RefreshCw :size="17"/></button>
          <button class="icon-btn" aria-label="关闭详情" :disabled="busy" @click="close"><X :size="20"/></button>
        </div>
      </header>
      <LoadState :pending="pending" :error="error" @retry="reload">
        <div class="totals"><div class="row"><h3>{{ order.productName }}</h3><StatusPill :value="order.status"/></div>
          <b class="num">{{ money(order.payAmount) }}</b>
          <div class="row"><span>原价 {{ money(order.originalAmount) }}</span><span>优惠 {{ money(savings(order.originalAmount,order.payAmount)) }}</span></div>
        </div>
        <h3>订单信息</h3>
        <dl>
          <div class="row"><dt>订单编号</dt><dd><CopyValue :value="order.orderNo"/></dd></div>
          <div class="row"><dt>联系手机</dt><dd>{{ order.userPhone }}</dd></div>
          <div class="row"><dt>创建时间</dt><dd>{{ date(order.createdAt) }}</dd></div>
          <div class="row"><dt>最近更新</dt><dd>{{ date(order.updatedAt) }}</dd></div>
        </dl>
        <h3>交易信息</h3>
        <dl>
          <div class="row"><dt>支付渠道</dt><dd>{{ channelLabel(order.channel) }}</dd></div>
          <div class="row"><dt>流水号</dt><dd><CopyValue v-if="order.tradeNo" :value="order.tradeNo" label="支付流水号"/><span v-else>—</span></dd></div>
          <div class="row"><dt>支付回调</dt><dd>{{ date(order.callbackAt) }}</dd></div>
        </dl>
        <span class="success" v-if="note" role="status"><ShieldCheck :size="17"/> {{ note }}</span>
        <span class="warning" v-if="warning" role="alert">{{ warning }}</span>
        <footer v-if="confirm">
          <p>{{ confirm==='refund' ? '将原路退回 '+money(order.payAmount)+'，确认全额退款吗？' : '关闭后无法继续支付，确认关闭订单吗？' }}</p>
          <div class="actions"><button class="btn" :disabled="busy" @click="confirm=''">取消</button>
            <button class="btn danger" :disabled="busy" @click="act">{{ confirm==='refund'?'确认退款':'确认关闭' }}</button>
          </div>
        </footer>
        <footer v-else-if="order.status==='PAID' || canClose(order.status)">
          <button class="btn" @click="confirm=order.status==='PAID'?'refund':'close'">{{ order.status==='PAID'?'全额退款':'关闭订单' }}</button>
        </footer>
      </LoadState>
    </article>
  </dialog>
</template>
<style scoped>
dialog { inset:0 0 0 auto; margin:0; width:466px; height:100vh; max-height:100vh; border-radius:0 }
article { padding:24px 29px; min-height:100%; display:flex; flex-direction:column }
.totals { margin:24px 0; padding:22px; background:linear-gradient(110deg,#edf4ff,#eeedff); border-radius:15px; color:var(--secondary) }
h3 { overflow-wrap:anywhere; color:var(--text) }
.totals b { display:block; font-size:32px; color:var(--text); margin:7px 0 }
dl { display:grid; gap:15px; padding:18px 0 22px; margin-bottom:22px; border-bottom:1px solid var(--line) }
dt { color:var(--muted) }
dd { overflow-wrap:anywhere }
footer { margin-top:auto; padding-top:16px; text-align:right }
footer p { margin-bottom:16px; color:var(--danger) }
.actions { justify-content:flex-end }
.success { color:var(--positive) }
.warning { color:var(--danger) }
</style>
