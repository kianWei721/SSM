<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { api } from '../api'
import { dateLabel } from '../format'
import type { Listing, User, Comment } from '../types'
const props = defineProps<{ listing: Listing; user: User | null }>()
const emit = defineEmits<{ login: [] }>()
const comments = ref<Comment[]>([])
const saved = ref(false)
const text = ref('')
const busy = ref(false)
const error = ref('')
async function load() {
  try {
    comments.value = await api.comments(props.listing.id)
    if (props.user) saved.value = (await api.favoriteState(props.listing.id)).saved
  } catch (e) { error.value = e instanceof Error ? e.message : '无法加载互动记录' }
}
async function action(fn: () => Promise<unknown>) {
  if (!props.user) { emit('login'); return }
  busy.value = true; error.value = ''
  try { await fn(); await load() } catch (e) { error.value = e instanceof Error ? e.message : '操作失败' }
  finally { busy.value = false }
}
onMounted(load)
</script>
<template>
  <section class="community">
    <button v-if="listing.status === '未成交'" class="button secondary full" :disabled="busy" @click="action(() => api.favorite(listing.id, !saved))">{{ saved ? '♥ 已收藏 · 取消收藏' : '♡ 收藏房源' }}</button>
    <h3>房源交流 <span class="count">{{ comments.length }}</span></h3>
    <div v-if="error" class="alert error" role="alert">{{ error }}</div>
    <div v-if="!comments.length" class="muted-text">暂时没有评论</div>
    <div v-for="item in comments" :key="item.id" class="comment-row">
      <div><strong>{{ item.author || '用户 #' + item.authorId }}</strong><small>{{ dateLabel(item.createdAt) }}</small></div>
      <p>{{ item.content }}</p>
      <button v-if="user && (user.id === item.authorId || user.role === '管理员')" class="text-button danger" :disabled="busy" @click="action(() => api.deleteComment(item.id))">删除评论</button>
    </div>
    <form v-if="listing.status === '未成交'" class="form" @submit.prevent="action(async () => { await api.comment(listing.id, text); text = '' })">
      <label>发表评论<textarea v-model.trim="text" rows="3" required maxlength="1000" placeholder="请勿填写私人联系方式等敏感信息"></textarea></label>
      <button class="button secondary" :disabled="busy" type="submit">提交评论</button>
    </form>
  </section>
</template>
