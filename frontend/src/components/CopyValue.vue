<script setup>
import { Copy } from 'lucide-vue-next'
import { toast } from '../composables/useData'

const props = defineProps({ value: String, label: { type: String, default: '订单号' } })

async function copy() {
  try {
    await navigator.clipboard.writeText(props.value)
    toast(props.label + '已复制')
  } catch {
    toast('无法访问剪贴板，请选择文字复制', true)
  }
}
</script>

<template>
  <span class="copy-value">{{ value }}<button class="copy" type="button" :aria-label="'复制' + label" :title="'复制' + label" @click.stop="copy"><Copy :size="14" /></button></span>
</template>
