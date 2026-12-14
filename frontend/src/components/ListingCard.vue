<script setup lang="ts">
import type { Listing } from '../types'
import { price, tone } from '../format'
import ListingArtwork from './ListingArtwork.vue'
defineProps<{ listing: Listing }>()
defineEmits<{ select: [listing: Listing] }>()
</script>
<template>
  <button type="button" class="listing-card" @click="$emit('select', listing)">
    <ListingArtwork :listing="listing"/>
    <div class="card-content">
      <div class="card-top"><span class="tag" :class="tone(listing.status)">{{ listing.status }}</span><span class="record-id">NO. {{ String(listing.id).padStart(4, '0') }}</span></div>
      <h3>{{ listing.title }}</h3>
      <div class="listing-meta">{{ listing.area || '区域待补充' }} <span>·</span> {{ listing.areaSize ?? '—' }} m²</div>
      <div class="card-bottom"><strong>{{ price(listing) }}</strong><span class="card-arrow">↗</span></div>
    </div>
  </button>
</template>
