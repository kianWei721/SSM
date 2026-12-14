<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { api } from '../api'
import { dateLabel } from '../format'
import type { Article, Listing, Template, User } from '../types'
import ListingCard from './ListingCard.vue'
const props = defineProps<{ kind: 'favorites' | 'articles' | 'templates'; user: User | null }>()
const emit = defineEmits<{ select: [listing: Listing] }>()
const items = ref<Listing[]>([])
const articles = ref<Article[]>([])
const templates = ref<Template[]>([])
const busy = ref(false)
const error = ref('')
const admin = computed(() => props.user?.role === '管理员')
const title = computed(() => ({ favorites: '我的收藏', articles: '房产百科', templates: '合同模板' })[props.kind])
const editor = ref(false)
const form = ref({ id: null as number | null, title: '', content: '' })
const file = ref<File | null>(null)
async function load() {
  busy.value = true; error.value = ''
  try {
    if (props.kind === 'favorites') items.value = await api.favorites()
    if (props.kind === 'articles') articles.value = await api.articles()
    if (props.kind === 'templates') templates.value = await api.templates()
  } catch (e) { error.value = e instanceof Error ? e.message : '加载失败' }
  finally { busy.value = false }
}
function openArticle(article?: Article) {
  form.value = article ? { id: article.id, title: article.title, content: article.content } : { id: null, title: '', content: '' }
  editor.value = true
}
async function action(fn: () => Promise<unknown>) {
  busy.value = true; error.value = ''
  try { await fn(); editor.value = false; await load() }
  catch (e) { error.value = e instanceof Error ? e.message : '操作失败' }
  finally { busy.value = false }
}
function remove(fn: () => Promise<unknown>) { if (window.confirm('确认删除该记录？')) void action(fn) }
function selectFile(event: Event) { file.value = (event.target as HTMLInputElement).files?.[0] ?? null }
onMounted(load)
</script>
<template>
  <section class="page-heading"><div><span class="eyebrow">RESOURCE CENTER</span><h1>{{ title }}</h1><p>{{ kind === 'favorites' ? '保存并持续关注感兴趣的在售房源。' : kind === 'articles' ? '浏览房产业务知识与实用指南。' : '下载公开业务模板；不得上传真实签约资料。' }}</p></div><button class="button secondary" @click="load">↻ 刷新</button></section>
  <div v-if="error" class="alert error" role="alert">{{ error }}</div>
  <div v-if="kind === 'articles' && admin" class="resource-toolbar"><button class="button primary" @click="openArticle()">＋ 新增百科</button></div>
  <form v-if="kind === 'articles' && editor" class="resource-form form" @submit.prevent="action(() => api.saveArticle(form.id, form.title, form.content))"><label>标题<input v-model.trim="form.title" maxlength="200" required></label><label>正文<textarea v-model.trim="form.content" maxlength="4000" rows="6" required></textarea></label><div class="row-actions"><button type="submit" class="button primary" :disabled="busy">保存</button><button type="button" class="button secondary" @click="editor = false">取消</button></div></form>
  <form v-if="kind === 'templates' && admin" class="resource-form form" @submit.prevent="action(() => { if (!file) throw new Error('请选择文件'); return api.uploadTemplate(form.title, file) })"><label>模板名称<input v-model.trim="form.title" maxlength="200" required></label><label>模板文件（PDF / DOC / DOCX）<input type="file" accept=".pdf,.doc,.docx" required @change="selectFile"></label><button type="submit" class="button primary" :disabled="busy">上传模板</button></form>
  <div v-if="busy" class="loading-state"><span class="spinner"></span> 正在加载…</div>
  <div v-else-if="kind === 'favorites'" class="listing-grid"><div v-for="item in items" :key="item.id" class="favorite-item"><ListingCard :listing="item" @select="emit('select', item)"/><button class="button secondary full" @click="action(() => api.favorite(item.id, false))">取消收藏</button></div><div v-if="!items.length" class="empty resource-empty">暂时没有收藏</div></div>
  <div v-else-if="kind === 'articles'" class="resource-list"><article v-for="item in articles" :key="item.id" class="resource-record"><span class="eyebrow">KNOWLEDGE / {{ dateLabel(item.createdAt) }}</span><h2>{{ item.title }}</h2><p>{{ item.content }}</p><div v-if="admin" class="row-actions"><button class="text-button" @click="openArticle(item)">编辑</button><button class="text-button danger" @click="remove(() => api.deleteArticle(item.id))">删除</button></div></article><div v-if="!articles.length" class="empty">暂时没有百科记录</div></div>
  <div v-else class="resource-list"><article v-for="item in templates" :key="item.id" class="resource-record template-record"><div><span class="eyebrow">DOCUMENT TEMPLATE</span><h3>{{ item.title }}</h3><small>仅作为业务模板资料</small></div><div class="row-actions"><a class="button secondary" :href="api.templateDownload(item.id)" download>下载模板</a><button v-if="admin" class="text-button danger" @click="remove(() => api.deleteTemplate(item.id))">删除</button></div></article><div v-if="!templates.length" class="empty">暂时没有可下载模板</div></div>
</template>
