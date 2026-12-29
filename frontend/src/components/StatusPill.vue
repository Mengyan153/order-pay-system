<script setup>
import { statusLabel, tone } from '../utils/status'
defineProps({ value: String, label: String })
</script>

<template>
  <span class="pill" :class="tone(value)">{{ label || statusLabel(value) }}</span>
</template>
