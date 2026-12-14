<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { api, ApiError } from './api'
import { dateLabel, price, tone } from './format'
import type { Agent, Appointment, Listing, ListingInput, User } from './types'
import ListingCard from './components/ListingCard.vue'
import ListingArtwork from './components/ListingArtwork.vue'
import ResourceHub from './components/ResourceHub.vue'
import ListingCommunity from './components/ListingCommunity.vue'

type View = 'discover' | 'listings' | 'appointments' | 'managed' | 'favorites' | 'articles' | 'templates'
type Modal = 'login' | 'register' | 'detail' | 'listing' | 'booking' | 'decision' | null
const navigation: { id: View; label: string; icon: string; public: boolean }[] = [
  { id: 'discover', label: '房源发现', icon: '⌂', public: true },
  { id: 'listings', label: '房源管理', icon: '▤', public: false },
  { id: 'appointments', label: '我的预约', icon: '◷', public: false },
  { id: 'managed', label: '预约处理', icon: '☷', public: false },
  { id: 'favorites', label: '我的收藏', icon: '♡', public: false },
  { id: 'articles', label: '房产百科', icon: '▧', public: true },
  { id: 'templates', label: '合同模板', icon: '▱', public: false },
]
const view = ref<View>('discover')
const user = ref<User | null>(null)
const ready = ref(false)
const busy = ref(false)
const error = ref('')
const notice = ref('')
const modal = ref<Modal>(null)
const dialog = ref<HTMLDialogElement | null>(null)
const modalBusy = ref(false)
const modalError = ref('')
const listings = ref<Listing[]>([])
const appointments = ref<Appointment[]>([])
const agents = ref<Agent[]>([])
const selected = ref<Listing | null>(null)
const editingId = ref<number | null>(null)
const selectedAppointment = ref<Appointment | null>(null)
const page = ref(1)
const total = ref(0)
const keyword = ref('')
const category = ref('')
const types = ['', '新房', '二手房', '出租房']
const auth = ref({ login: '', password: '', role: '普通用户', name: '', phone: '' })
const blankListing = (): ListingInput => ({ title: '', type: '二手房', salePrice: null, rentPrice: null, areaSize: null, area: '', description: '', agentId: null })
const form = ref<ListingInput>(blankListing())
const booking = ref({ phone: '', message: '' })
const decision = ref({ status: 'ACCEPTED', reply: '' })
const isAdmin = computed(() => user.value?.role === '管理员')
const heading = computed(() => navigation.find(item => item.id === view.value)?.label ?? '房源发现')
const isListingView = computed(() => view.value === 'discover' || view.value === 'listings')
const resourceView = computed(() => ['favorites', 'articles', 'templates'].includes(view.value))
const resourceKind = computed<'favorites' | 'articles' | 'templates'>(() => view.value === 'favorites' || view.value === 'templates' ? view.value : 'articles')
const maxPage = computed(() => Math.max(1, Math.ceil(total.value / 9)))
const pending = computed(() => isListingView.value ? listings.value.filter(x => x.status === '委托审核').length : appointments.value.filter(x => x.status === '申请').length)
const available = computed(() => isListingView.value ? listings.value.filter(x => x.status === '未成交').length : appointments.value.filter(x => x.status === '同意').length)
const canApprove = (listing: Listing) => isAdmin.value || (user.value?.role === '经纪人' && listing.agentId === user.value.id)
const canBook = (listing: Listing) => listing.status === '未成交' && !isAdmin.value && (!user.value || (listing.publisherId !== user.value.id && listing.agentId !== user.value.id))
let sequence = 0

function errorText(e: unknown) { return e instanceof Error ? e.message : '操作失败，请重试' }
function openModal(next: Modal) { modalError.value = ''; modal.value = next }
function closeModal() { if (!modalBusy.value) modal.value = null }
watch(modal, next => {
  if (next && dialog.value && !dialog.value.open) dialog.value.showModal()
  if (!next && dialog.value?.open) dialog.value.close()
}, { flush: 'post' })
function dialogCancel(event: Event) { event.preventDefault(); closeModal() }

async function load() {
  const requestId = ++sequence
  if (resourceView.value) { busy.value = false; error.value = ''; return }
  busy.value = true; error.value = ''
  try {
    if (view.value === 'discover') {
      const data = await api.listings(page.value, keyword.value, category.value)
      if (requestId !== sequence) return
      listings.value = data.items; total.value = data.total
    } else if (view.value === 'listings') {
      const data = await api.myListings()
      if (requestId !== sequence) return
      listings.value = data; total.value = data.length
    } else {
      const data = await (view.value === 'appointments' ? api.myAppointments() : api.managedAppointments())
      if (requestId !== sequence) return
      appointments.value = data; total.value = data.length
    }
  } catch (e) {
    if (requestId === sequence) {
      error.value = errorText(e); listings.value = []; appointments.value = []; total.value = 0
      if (e instanceof ApiError && e.status === 401 && view.value !== 'discover') {
        user.value = null; openModal('login')
      }
    }
  } finally { if (requestId === sequence) busy.value = false }
}
function navigate(next: View) {
  if (!navigation.find(item => item.id === next)?.public && !user.value) { openModal('login'); return }
  view.value = next; page.value = 1; notice.value = ''
  listings.value = []; appointments.value = []; total.value = 0
  void load()
}
function search() { page.value = 1; void load() }
function filter(type: string) { category.value = type; search() }
function turnPage(delta: number) { page.value = Math.min(maxPage.value, Math.max(1, page.value + delta)); void load() }
async function signIn() {
  modalBusy.value = true; modalError.value = ''
  try {
    if (modal.value === 'register') {
      await api.register(auth.value)
      modal.value = 'login'; notice.value = '注册成功，请登录'
      auth.value.password = ''
    } else {
      user.value = await api.login({ login: auth.value.login, password: auth.value.password, role: auth.value.role })
      auth.value.password = ''; modal.value = null; notice.value = '登录成功'; void load()
    }
  } catch (e) { modalError.value = errorText(e) }
  finally { modalBusy.value = false }
}
async function logout() {
  try { await api.logout(); user.value = null; navigate('discover'); notice.value = '已安全退出' }
  catch (e) { error.value = errorText(e) }
}
async function showListing(listing: Listing) {
  selected.value = listing; openModal('detail')
  try { const updated = await api.listing(listing.id); if (selected.value?.id === listing.id && modal.value === 'detail') selected.value = updated }
  catch (e) { if (modal.value === 'detail') modalError.value = errorText(e) }
}
async function openListing(listing?: Listing) {
  if (!user.value) { openModal('login'); return }
  editingId.value = listing?.id ?? null
  form.value = listing ? { title: listing.title, type: listing.type, salePrice: listing.salePrice, rentPrice: listing.rentPrice,
    areaSize: listing.areaSize, area: listing.area ?? '', description: listing.description ?? '', agentId: listing.agentId } : blankListing()
  openModal('listing')
  try { agents.value = await api.agents() } catch (e) { if (modal.value === 'listing') modalError.value = errorText(e) }
}
async function submitListing() {
  await mutate(async () => {
    const payload = { ...form.value, salePrice: form.value.type === '出租房' ? null : form.value.salePrice, rentPrice: form.value.type === '出租房' ? form.value.rentPrice : null }
    if (editingId.value != null) await api.edit(editingId.value, payload)
    else await api.publish(payload)
  }, editingId.value != null ? '房源资料已更新' : '房源已提交')
}
function openBooking(listing: Listing) {
  if (!user.value) { openModal('login'); return }
  selected.value = listing; booking.value = { phone: user.value.phone ?? '', message: '' }; openModal('booking')
}
async function submitBooking() {
  if (!selected.value) return
  await mutate(() => api.appointment(selected.value!.id, booking.value.phone, booking.value.message), '预约已提交，请等待处理')
}
function openDecision(item: Appointment, status: string) {
  selectedAppointment.value = item; decision.value = { status, reply: '' }; openModal('decision')
}
async function submitDecision() {
  if (!selectedAppointment.value) return
  await mutate(() => api.decide(selectedAppointment.value!.id, decision.value.status, decision.value.reply), '预约状态已更新')
}
async function mutate(action: () => Promise<unknown>, message: string) {
  modalBusy.value = true; modalError.value = ''
  try { await action(); modal.value = null; notice.value = message; await load() }
  catch (e) { modalError.value = errorText(e) }
  finally { modalBusy.value = false }
}
async function transition(listing: Listing, status: string, label: string) {
  if (!window.confirm('确认将房源设为「' + label + '」？')) return
  error.value = ''; busy.value = true
  try { await api.transition(listing.id, status); notice.value = '房源状态已更新'; await load() }
  catch (e) { error.value = errorText(e); busy.value = false }
}
onMounted(async () => {
  try { user.value = await api.me() } catch (e) { if (!(e instanceof ApiError && e.status === 401)) error.value = errorText(e) }
  finally { ready.value = true; await load() }
})
</script>

<template>
  <div class="shell">
    <aside class="sidebar">
      <div class="brand"><span class="brand-mark"><svg viewBox="0 0 32 32" aria-hidden="true"><path d="M6 24V13L16 5l10 8v11h-7v-9h-6v9z" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linejoin="round"/></svg></span><div><strong>栖境 ESTATE</strong><small>房产业务工作台</small></div></div>
      <div class="nav-group-label">工作空间</div>
      <nav aria-label="主导航">
        <button v-for="item in navigation" :key="item.id" class="nav-item" :class="{active: view === item.id}" :aria-current="view === item.id ? 'page' : undefined" @click="navigate(item.id)">
          <span class="nav-icon">{{ item.icon }}</span><span>{{ item.label }}</span><span v-if="view === item.id" class="nav-indicator"></span>
        </button>
      </nav>
      <div class="sidebar-footer"><div class="side-line"></div><span class="eyebrow">ESTATE PLATFORM</span><strong>从发现到成交</strong><small>账号 · 房源 · 预约</small><div class="version"><span></span> Workspace v0.6</div></div>
    </aside>
    <div class="main-shell">
      <header class="topbar">
        <div class="breadcrumbs"><span>工作空间</span><span class="crumb-sep">/</span><strong>{{ heading }}</strong></div>
        <div class="top-actions">
          <button class="button secondary compact" @click="openListing()">＋ 发布房源</button>
          <div v-if="user" class="account"><span class="avatar">{{ (user.name || user.login).slice(0, 1) }}</span><div><strong>{{ user.name || user.login }}</strong><small>{{ user.role }}</small></div><button class="text-button" @click="logout">退出</button></div>
          <button v-else class="button primary compact" @click="openModal('login')">登录 / 注册</button>
        </div>
      </header>
      <main>
        <section v-if="view === 'discover'" class="hero">
          <div class="hero-copy"><span class="eyebrow hero-kicker"><i></i> PROPERTY DISCOVERY</span><h1>寻找下一处理想居所。</h1><p>发现新房、二手房与出租房，连接经纪人，让看房预约与房源管理井然有序。</p>
            <form class="search-form" @submit.prevent="search"><span aria-hidden="true">⌕</span><input v-model="keyword" placeholder="输入房源名称进行搜索" aria-label="搜索房源"><button class="button primary" type="submit">搜索房源</button></form>
          </div>
          <svg class="hero-art" viewBox="0 0 430 230" aria-hidden="true"><g fill="none" stroke="currentColor" stroke-width="1"><circle cx="345" cy="53" r="36" opacity=".2"/><path d="M10 205H420M65 205V118L150 69L235 118V205M150 69L215 30L300 79V205M235 118L300 79M122 205V151L177 119V205M300 79L354 48L407 79V205M354 48V205M300 113L354 82L407 113M300 148L354 117L407 148M300 182L354 151L407 182" stroke-width="1.6"/><path d="M74 130H226M74 160H226M74 190H226M94 107V205M118 92V205M150 69V205M183 88V205M209 103V205M235 99L300 60M235 142L300 103M235 184L300 146M256 104V205M278 91V205" opacity=".55"/><path d="M22 205V155L38 135L54 155V205M20 175H55M390 205V174" opacity=".5"/></g></svg>
        </section>
        <section v-else-if="!resourceView" class="page-heading"><div><span class="eyebrow">OPERATIONS / {{ isListingView ? 'LISTINGS' : 'APPOINTMENTS' }}</span><h1>{{ heading }}</h1><p>{{ view === 'listings' ? '管理发布、委托、审核与房源状态。' : view === 'appointments' ? '查看个人看房申请及处理进展。' : '处理管理范围内的客户看房申请。' }}</p></div><button v-if="view === 'listings'" class="button primary" @click="openListing()">＋ 新建房源</button><button v-else class="button secondary" @click="load">↻ 刷新列表</button></section>
        <div v-if="notice" class="alert success" role="status">{{ notice }}<button @click="notice = ''" aria-label="关闭提示">×</button></div>
        <div v-if="error" class="alert error" role="alert">{{ error }}<button @click="load">重试</button></div>
        <section v-if="view !== 'discover' && !resourceView" class="metrics" aria-label="当前列表概览">
          <div><span>当前列表记录</span><strong>{{ total }}</strong><small>最多展示最近 100 条</small></div>
          <div><span>待处理</span><strong>{{ pending }}</strong><small>需要跟进的业务</small></div>
          <div><span>{{ isListingView ? '未成交' : '已同意' }}</span><strong>{{ available }}</strong><small>当前列表状态统计</small></div>
        </section>
        <ResourceHub v-if="resourceView" :key="resourceKind" :kind="resourceKind" :user="user" @select="showListing"/>
        <section v-else class="content-panel">
          <div class="section-header"><div><span class="eyebrow">{{ view === 'discover' ? 'EXPLORE LISTINGS' : 'RECORDS' }}</span><h2>{{ view === 'discover' ? '精选房源' : '业务记录' }} <span class="count">{{ total }}</span></h2></div>
            <div v-if="view === 'discover'" class="filters" aria-label="按房源类型筛选"><button v-for="type in types" :key="type" :class="{selected: category === type}" :aria-pressed="category === type" @click="filter(type)">{{ type || '全部' }}</button></div><button v-else class="button secondary compact" @click="load">刷新</button>
          </div>
          <div v-if="!ready || busy" class="loading-state"><span class="spinner"></span> 正在加载业务数据…</div>
          <div v-else-if="error" class="empty"><strong>数据暂不可用</strong><p>请确认服务状态或重新登录。</p><button class="button secondary" @click="load">重新加载</button></div>
          <div v-else-if="isListingView && listings.length === 0 || !isListingView && appointments.length === 0" class="empty"><div class="empty-icon">◇</div><strong>暂时没有记录</strong><p>{{ view === 'discover' ? '尝试其他搜索条件，或发布第一套房源。' : '相关业务记录将在这里展示。' }}</p><button class="button secondary" @click="navigate('discover')">浏览房源</button></div>
          <div v-else-if="view === 'discover'" class="listing-grid"><ListingCard v-for="listing in listings" :key="listing.id" :listing="listing" @select="showListing"/></div>
          <div v-else-if="view === 'listings'" class="table-scroll"><table><thead><tr><th>房源名称</th><th>类型 / 区域</th><th>价格</th><th>业务状态</th><th>操作</th></tr></thead><tbody><tr v-for="listing in listings" :key="listing.id"><td><button class="table-title" @click="showListing(listing)">{{ listing.title }}</button><small>NO. {{ listing.id }}</small></td><td>{{ listing.type }}<small>{{ listing.area || '—' }}</small></td><td class="money">{{ price(listing) }}</td><td><span class="tag" :class="tone(listing.status)">{{ listing.status }}</span></td><td><div class="row-actions"><button v-if="['委托审核','未成交'].includes(listing.status)" class="text-button" @click="openListing(listing)">编辑</button><button v-if="listing.status === '委托审核' && canApprove(listing)" class="text-button" @click="transition(listing, 'AVAILABLE', '审核通过')">通过</button><button v-if="listing.status === '未成交'" class="text-button" @click="transition(listing, 'CLOSED', '已成交')">成交</button><button v-if="['委托审核','未成交'].includes(listing.status)" class="text-button danger" @click="transition(listing, 'WITHDRAWN', '已下架')">下架</button></div></td></tr></tbody></table></div>
          <div v-else class="table-scroll"><table><thead><tr><th>预约房源</th><th>联系方式 / 时间</th><th>留言 / 回复</th><th>状态</th><th>操作</th></tr></thead><tbody><tr v-for="item in appointments" :key="item.id"><td><strong>{{ item.listingTitle || '房源 #' + item.listingId }}</strong><small>预约 #{{ item.id }}</small></td><td>{{ item.phone || '—' }}<small>{{ dateLabel(item.createdAt) }}</small></td><td class="message-cell">{{ item.message || '—' }}<small v-if="item.reply">回复：{{ item.reply }}</small></td><td><span class="tag" :class="tone(item.status)">{{ item.status }}</span></td><td><div v-if="item.status === '申请'" class="row-actions"><template v-if="view === 'managed'"><button class="text-button" @click="openDecision(item, 'ACCEPTED')">同意</button><button class="text-button danger" @click="openDecision(item, 'REJECTED')">拒绝</button></template><button v-else class="text-button danger" @click="openDecision(item, 'CANCELLED')">取消</button></div><span v-else class="muted-text">已处理</span></td></tr></tbody></table></div>
          <div v-if="view === 'discover' && total > 0" class="pagination"><span>共 {{ total }} 条房源</span><div><button class="button secondary compact" :disabled="page <= 1 || busy" @click="turnPage(-1)">上一页</button><span>{{ page }} / {{ maxPage }}</span><button class="button secondary compact" :disabled="page >= maxPage || busy" @click="turnPage(1)">下一页</button></div></div>
        </section>
        <footer class="page-footer"><span>ESTATE WORKSPACE · 房产业务管理平台</span><span>Vue 3 / Spring Boot / MyBatis</span></footer>
      </main>
    </div>
  </div>

  <dialog ref="dialog" class="modal" @cancel="dialogCancel" @click.self="closeModal">
    <div v-if="modal" class="modal-body">
      <button class="close" @click="closeModal" aria-label="关闭窗口" :disabled="modalBusy">×</button>
      <div v-if="modalError" class="alert error" role="alert">{{ modalError }}</div>
      <template v-if="modal === 'login' || modal === 'register'">
        <span class="eyebrow">YOUR WORKSPACE</span><h2>{{ modal === 'login' ? '欢迎回来' : '创建账户' }}</h2><p>登录后管理房源与预约。</p>
        <form class="form" @submit.prevent="signIn"><label>账号<input v-model.trim="auth.login" required autocomplete="username" maxlength="100"></label><label>密码<input v-model="auth.password" type="password" required :autocomplete="modal === 'login' ? 'current-password' : 'new-password'" :minlength="modal === 'register' ? 8 : undefined" maxlength="72"></label><label>账户角色<select v-model="auth.role"><option>普通用户</option><option>经纪人</option><option v-if="modal === 'login'">管理员</option></select></label><template v-if="modal === 'register'"><label>姓名<input v-model.trim="auth.name" required maxlength="100"></label><label>联系电话<input v-model.trim="auth.phone" required maxlength="30" type="tel"></label></template><button class="button primary full" :disabled="modalBusy" type="submit">{{ modalBusy ? '处理中…' : modal === 'login' ? '登录' : '注册' }}</button></form>
        <div class="switch-auth"><button class="text-button" @click="auth.role = '普通用户'; openModal(modal === 'login' ? 'register' : 'login')">{{ modal === 'login' ? '没有账号？立即注册' : '已有账号？返回登录' }}</button></div>
      </template>
      <template v-else-if="modal === 'detail' && selected"><ListingArtwork :listing="selected"/><h2>{{ selected.title }}</h2><div class="detail-price">{{ price(selected) }}</div><div class="detail-meta"><span>{{ selected.area || '区域待补充' }}</span><span>{{ selected.areaSize ?? '—' }} m²</span><span class="tag" :class="tone(selected.status)">{{ selected.status }}</span></div><p class="description">{{ selected.description || '暂未提供房源描述。' }}</p><button v-if="canBook(selected)" class="button primary full" @click="openBooking(selected)">预约看房</button><ListingCommunity :key="selected.id" :listing="selected" :user="user" @login="openModal('login')"/></template>
      <template v-else-if="modal === 'listing'"><span class="eyebrow">LISTING MANAGEMENT</span><h2>{{ editingId == null ? '发布新房源' : '编辑房源资料' }}</h2><p>房源归属和业务状态由服务端管理。</p><form class="form" @submit.prevent="submitListing"><label>房源标题<input v-model.trim="form.title" required maxlength="200"></label><div class="form-row"><label>类型<select v-model="form.type"><option>新房</option><option>二手房</option><option>出租房</option></select></label><label>面积 (m²)<input v-model.number="form.areaSize" type="number" required min="0.01" step="0.01"></label></div><label v-if="form.type === '出租房'">月租金 (元/月)<input v-model.number="form.rentPrice" type="number" required min="0.01" step="0.01"></label><label v-else>售价 (万元)<input v-model.number="form.salePrice" type="number" required min="0.01" step="0.01"></label><label>区域<input v-model.trim="form.area" maxlength="100" placeholder="例如 滨江区"></label><label v-if="editingId == null">委托经纪人<select v-model="form.agentId"><option :value="null">本人发布</option><option v-for="agent in agents.filter(a => a.id !== user?.id)" :key="agent.id" :value="agent.id">{{ agent.name || '经纪人 #' + agent.id }}</option></select></label><label>房源描述<textarea v-model.trim="form.description" maxlength="2000" rows="3"></textarea></label><button class="button primary full" :disabled="modalBusy" type="submit">{{ modalBusy ? '正在保存…' : '保存房源' }}</button></form></template>
      <template v-else-if="modal === 'booking' && selected"><span class="eyebrow">BOOK A VIEWING</span><h2>提交看房预约</h2><p>{{ selected.title }}</p><form class="form" @submit.prevent="submitBooking"><label>联系电话<input v-model.trim="booking.phone" type="tel" required maxlength="30"></label><label>预约留言<textarea v-model.trim="booking.message" maxlength="1000" rows="4" placeholder="填写期望的看房时间或需求"></textarea></label><button class="button primary full" :disabled="modalBusy" type="submit">确认提交</button></form></template>
      <template v-else-if="modal === 'decision' && selectedAppointment"><span class="eyebrow">APPOINTMENT DECISION</span><h2>{{ decision.status === 'ACCEPTED' ? '同意预约' : decision.status === 'REJECTED' ? '拒绝预约' : '取消预约' }}</h2><p>{{ selectedAppointment.listingTitle || '预约 #' + selectedAppointment.id }}</p><form class="form" @submit.prevent="submitDecision"><label>处理说明（选填）<textarea v-model.trim="decision.reply" maxlength="1000" rows="3"></textarea></label><button class="button primary full" :disabled="modalBusy" type="submit">确认操作</button></form></template>
    </div>
  </dialog>
</template>
