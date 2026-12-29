<script setup>
import { computed, defineAsyncComponent } from 'vue'
import { useRoute } from 'vue-router'
import { CircleCheck, CircleX, X } from 'lucide-vue-next'
import { notice } from './composables/useData'
import CustomerLayout from './layouts/CustomerLayout.vue'

const AdminLayout = defineAsyncComponent(() => import('./layouts/AdminLayout.vue'))
const route = useRoute()
const layout = computed(() => route.meta.admin ? AdminLayout : CustomerLayout)
</script>

<template>
  <RouterView v-if="route.meta.auth || route.path === '/admin/login'" />
  <component v-else :is="layout"><RouterView /></component>
  <Transition name="fade">
    <div class="toast" v-if="notice" role="status" :class="{ alert: notice.error }">
      <CircleX v-if="notice.error" :size="18" /><CircleCheck v-else :size="18" />{{ notice.text }}
      <button class="icon-btn" aria-label="关闭提示" @click="notice = null"><X :size="15" /></button>
    </div>
  </Transition>
</template>
