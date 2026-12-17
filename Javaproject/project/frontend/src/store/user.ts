import { defineStore } from 'pinia'
import { authApi } from '@/api'
import type { User } from '@/types'

interface State {
  token: string
  user: User | null
  unreadCount: number
}

export const useUserStore = defineStore('user', {
  state: (): State => ({
    token: sessionStorage.getItem('ws_token') || '',
    user: JSON.parse(sessionStorage.getItem('ws_user') || 'null'),
    unreadCount: 0
  }),
  getters: {
    isLogin: (s) => !!s.token,
    role: (s) => s.user?.role || ''
  },
  actions: {
    setSession(token: string, user: User) {
      this.token = token
      this.user = user
      sessionStorage.setItem('ws_token', token)
      sessionStorage.setItem('ws_user', JSON.stringify(user))
    },
    logout() {
      this.token = ''
      this.user = null
      this.unreadCount = 0
      sessionStorage.removeItem('ws_token')
      sessionStorage.removeItem('ws_user')
    },
    setUnread(count: number) {
      this.unreadCount = Math.max(0, count || 0)
    },
    decreaseUnread() {
      this.unreadCount = Math.max(0, this.unreadCount - 1)
    },
    async login(username: string, password: string) {
      const data: any = await authApi.login({ username, password })
      this.setSession(data.token, data.user)
      return data.user
    }
  }
})
