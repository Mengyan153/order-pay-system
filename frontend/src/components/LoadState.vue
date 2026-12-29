<script setup>
import { CloudOff, Inbox, LoaderCircle, RotateCw } from 'lucide-vue-next'
defineProps({ pending: Boolean, error: String, empty: Boolean, hint: { type: String, default: '暂无记录' } })
defineEmits(['retry'])
</script>

<template>
  <div v-if="error" class="state failed" role="alert">
    <CloudOff :size="24" /><span>{{ error }}</span>
    <button class="text-btn" type="button" @click="$emit('retry')"><RotateCw :size="14" />重试</button>
  </div>
  <div v-else-if="pending" class="state" role="status"><LoaderCircle class="spin" />加载中…</div>
  <div v-else-if="empty" class="state"><Inbox />{{ hint }}</div>
  <slot v-else />
</template>
