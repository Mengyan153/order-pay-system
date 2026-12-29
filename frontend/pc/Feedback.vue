<script setup>
import { CircleCheck, CircleAlert, X } from 'lucide-vue-next'
import { notice } from '../src/composables/useData'
</script>
<template>
  <Transition name="fade">
    <div v-if="notice" role="status" class="toast" :class="{alert:notice.error}">
      <CircleAlert v-if="notice.error" :size="18"/><CircleCheck v-else :size="18"/>
      {{ notice.text }}
      <button class="icon-btn" aria-label="关闭提示" @click="notice = null"><X :size="16"/></button>
    </div>
  </Transition>
</template>
