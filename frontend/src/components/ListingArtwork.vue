<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import type { Listing } from '../types'
import { imageUrl } from '../api'
const props = defineProps<{ listing: Listing }>()
const failed = ref(false)
const source = computed(() => imageUrl(props.listing.pictures))
watch(source, () => { failed.value = false })
const variant = computed(() => Math.abs(props.listing.id ?? 0) % 3)
</script>

<template>
  <div class="artwork" :class="'artwork-' + variant">
    <img v-if="source && !failed" :src="source" :alt="listing.title" @error="failed = true" loading="lazy">
    <svg v-else viewBox="0 0 320 164" role="img" aria-label="建筑概念插画，非真实房源照片" preserveAspectRatio="xMidYMid slice">
      <circle cx="253" cy="42" r="25" fill="currentColor" opacity=".1"/>
      <path d="M0 136 Q78 99 153 132 T320 116 V164 H0Z" fill="currentColor" opacity=".09"/>
      <path d="M0 146 H320" stroke="currentColor" stroke-opacity=".2"/>
      <g stroke="currentColor" stroke-width="1.2" stroke-linejoin="round" fill="none">
        <path d="M47 146V87L103 56L157 87V146Z" fill="currentColor" fill-opacity=".055"/>
        <path d="M157 87L194 65L194 146M103 56L143 35L194 65" opacity=".8"/>
        <path d="M120 146V80L184 43L245 77V146Z" fill="currentColor" fill-opacity=".12"/>
        <path d="M184 43L223 22L283 56V146L245 146V77" fill="currentColor" fill-opacity=".07"/>
        <path d="M245 77L283 56M245 108L283 87M245 132L283 110"/>
        <path v-for="n in 4" :key="'a'+n" :d="'M'+(126+n*15)+' 90V133'" opacity=".65"/>
        <path d="M127 105H235M127 121H235M135 73L184 46"/>
        <path v-for="n in 3" :key="'b'+n" :d="'M'+(54+n*22)+' 91V137'" opacity=".45"/>
        <path d="M54 106H117M54 122H117M257 71V146M270 64V146"/>
        <path d="M17 146V114M17 114L5 135M17 114L30 135M302 146V112M302 112L288 136M302 112L316 136" opacity=".55"/>
      </g>
    </svg>
    <span class="art-label">{{ source && !failed ? listing.type : '概念插画 · ' + listing.type }}</span>
  </div>
</template>
