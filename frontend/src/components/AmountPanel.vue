<script setup>
import { amount } from '../utils/status'
defineProps({ total: Number, label: { type: String, default: '应付金额' } })
</script>

<template>
  <div class="amount-panel" :class="{ large: total >= 10000 }">
    <svg viewBox="0 0 400 160" preserveAspectRatio="none" aria-hidden="true">
      <defs>
        <linearGradient id="wave" x1="0" y1="0" x2="1" y2="1">
          <stop stop-color="#fff" stop-opacity=".85" /><stop offset="1" stop-color="#8fcbff" stop-opacity=".05" />
        </linearGradient>
      </defs>
      <path d="M-5 80Q98 211 239 70T420-8V165H-5Z" fill="#ffffff0e"/>
      <path d="M-10 97Q113 212 235 99T410 29V165H-10Z" fill="#c2dbff15"/>
      <g fill="none" stroke="url(#wave)" stroke-width=".75" opacity=".55">
        <path v-for="n in 9" :key="n" :d="'M-5 '+(92 + n*6)+' C161 225 183 15 411 '+(12+n*6)" />
      </g>
    </svg>
    <div aria-live="polite">
      <p>{{ label }} <span>(CNY)</span></p>
      <strong class="num"><span>¥</span>{{ amount(total) }}</strong>
    </div>
    <img alt="" src="/wallet.svg" fetchpriority="high" />
  </div>
</template>

<style scoped>
.amount-panel {
  background: radial-gradient(ellipse at 92% 18%, #628cff, transparent 57%), linear-gradient(113deg, #305cf9, #454bf5 72%, #5453ef);
  padding: 0 calc(var(--space) + 3px); height: clamp(139px, 11vw, 169px);
  display: flex; align-items: center; position: relative; overflow: hidden; color: white; isolation: isolate;
}
.amount-panel > svg { position: absolute; inset: 0; width: 100%; height: 100%; z-index: -1 }
img { position: absolute; z-index: -1; height: 100%; width: 50%; right: 0; object-fit: contain; object-position: 70% 50% }
p { font-size: 15px; font-weight: 500; display: flex; gap: 6px; align-items: baseline; color: #f0f5ff }
p span { font-size: 12px; color: #d7e3ff }
strong { display: flex; gap: 6px; align-items: baseline; margin-top: 6px; font-size: clamp(36px, 3.2vw, 50px); font-weight: 700; line-height: 1.24; letter-spacing: -1.3px }
strong span { font-size: .65em; font-weight: 550; letter-spacing: 0 }
.large img { display: none }
.large strong { font-size: clamp(21px, 2vw, 32px); letter-spacing: -.5px }
@media(max-width: 1000px) {
  .amount-panel { height: 126px }
  img { object-position: 92% 50% }
}
@media(max-width: 640px) {
  .amount-panel { height: 106px }
  strong { font-size: 34px }
}
</style>
