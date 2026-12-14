import type { Agent, Appointment, Listing, ListingInput, Page, User, Comment, Article, Template } from './types'

const base = import.meta.env.DEV ? '/api/v1/' : new URL('../api/v1/', window.location.href).pathname
export class ApiError extends Error {
  constructor(public status: number, message: string) { super(message) }
}
const fallback: Record<number, string> = {
  400: '请检查输入内容', 401: '请先登录或检查账号密码', 403: '当前账号无权执行此操作',
  404: '资源不存在或不可见', 409: '状态已变化、数据重复或操作冲突，请刷新后重试',
  500: '服务暂不可用，请检查后端运行状态',
}
async function request<T>(path: string, method = 'GET', body?: unknown): Promise<T> {
  let response: Response
  try {
    response = await fetch(base + path, {
      method, credentials: 'same-origin',
      headers: {
        Accept: 'application/json',
        ...(method !== 'GET' ? { 'X-Estate-Request': '1' } : {}),
        ...(body !== undefined ? { 'Content-Type': 'application/json' } : {}),
      },
      ...(body !== undefined ? { body: JSON.stringify(body) } : {}),
    })
  } catch {
    throw new ApiError(0, '无法连接后端服务，请确认应用已启动')
  }
  if (!response.ok) {
    throw new ApiError(response.status, fallback[response.status] ?? ('请求失败 (' + response.status + ')'))
  }
  if (response.status === 204 || response.status === 201 && response.headers.get('content-length') === '0') {
    return undefined as T
  }
  const content = await response.text()
  return (content ? JSON.parse(content) : undefined) as T
}

export const api = {
  favorites: () => request<Listing[]>('favorites'),
  favoriteState: (id: number) => request<{ saved: boolean }>('favorites/' + id),
  favorite: (id: number, saved: boolean) => request<void>('favorites/' + id, saved ? 'PUT' : 'DELETE'),
  comments: (id: number) => request<Comment[]>('listings/' + id + '/comments'),
  comment: (id: number, content: string) => request<Comment>('listings/' + id + '/comments', 'POST', { content }),
  deleteComment: (id: number) => request<void>('comments/' + id, 'DELETE'),
  articles: () => request<Article[]>('articles'),
  saveArticle: (id: number | null, title: string, content: string) => request<void>(id == null ? 'articles' : 'articles/' + id, id == null ? 'POST' : 'PUT', { title, content }),
  deleteArticle: (id: number) => request<void>('articles/' + id, 'DELETE'),
  templates: () => request<Template[]>('templates'),
  templateDownload: (id: number) => base + 'templates/' + id + '/download',
  uploadTemplate: async (title: string, file: File) => {
    const body = new FormData(); body.append('title', title); body.append('file', file)
    const response = await fetch(base + 'templates', { method: 'POST', credentials: 'same-origin', headers: { 'X-Estate-Request': '1' }, body })
    if (!response.ok) throw new ApiError(response.status, fallback[response.status] ?? '上传失败')
  },
  deleteTemplate: (id: number) => request<void>('templates/' + id, 'DELETE'),
  me: () => request<User>('auth/me'),
  login: (input: { login: string; password: string; role: string }) => request<User>('auth/login', 'POST', input),
  register: (input: { login: string; password: string; role: string; name: string; phone: string }) => request<void>('auth/register', 'POST', input),
  logout: () => request<void>('auth/logout', 'POST'),
  agents: () => request<Agent[]>('agents'),
  listings: (page: number, keyword: string, type: string) => request<Page<Listing>>('listings?' + new URLSearchParams({ page: String(page), size: '9', keyword, type })),
  listing: (id: number) => request<Listing>('listings/' + id),
  myListings: () => request<Listing[]>('listings/mine'),
  publish: (input: ListingInput) => request<Listing>('listings', 'POST', input),
  edit: (id: number, input: ListingInput) => request<void>('listings/' + id, 'PUT', input),
  transition: (id: number, status: string) => request<void>('listings/' + id + '/status', 'PATCH', { status }),
  appointment: (listingId: number, phone: string, message: string) => request<Appointment>('appointments', 'POST', { listingId, phone, message }),
  myAppointments: () => request<Appointment[]>('appointments/mine'),
  managedAppointments: () => request<Appointment[]>('appointments/managed'),
  decide: (id: number, status: string, reply: string) => request<void>('appointments/' + id + '/status', 'PATCH', { status, reply }),
}

export function imageUrl(pictures: string | null): string | undefined {
  const name = pictures?.split(',')[0]?.trim().replace(/^\//, '')
  if (!name || !/^uploadimg\/[\w.-]+$/.test(name)) return undefined
  return import.meta.env.DEV ? '/' + name : new URL('../' + name, window.location.href).href
}
