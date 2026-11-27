<template>
  <message-container />
  <nav v-if="auth.isLoggedIn" class="top-nav">
    <router-link to="/practice" class="nav-brand">打字练习</router-link>
    <div class="nav-right" @click="router.push('/profile')">
      <img :src="avatarUrl" class="nav-avatar" alt="头像" />
      <span class="nav-name">{{ auth.nickname }}</span>
    </div>
  </nav>
  <router-view v-slot="{ Component }">
    <component :is="Component" :key="$route.fullPath" />
  </router-view>
  <Loading ref="loading2" />
</template>

<script setup>
import MessageContainer from "./components/message_container.vue";
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from './stores/auth'

const auth = useAuthStore()
const router = useRouter()

const defaultAvatar =
    'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 40 40"><rect width="40" height="40" fill="%23e5e7eb"/><circle cx="20" cy="15" r="7" fill="%239ca3af"/><path d="M6 36c0-7 6-12 14-12s14 5 14 12" fill="%239ca3af"/></svg>'

const avatarUrl = computed(() => auth.avatar || defaultAvatar)
</script>

<script>
import Loading from "./components/loading.vue";

export default {
  name: 'APP',
  components: {
    Loading,
  },
  methods: {
    check_loading() {
      let timer = setInterval(() => {
        if (document.readyState === 'complete') {
          clearInterval(timer);
          this.$refs.loading2.out();
        }
      } , 250)
    }
  },
  mounted() {
    this.check_loading();
    this.$router.beforeEach((to, from, next) => {
      this.$refs.loading2.in(next, this);
    })
  }
}
</script>

<style scoped>
.top-nav {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 24px;
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}
.nav-brand {
  font-weight: 700;
  color: #3b82f6;
  text-decoration: none;
  font-size: 16px;
}
.nav-right {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 10px;
  border-radius: 20px;
  transition: 150ms;
}
.nav-right:hover {
  background: #f3f4f6;
}
.nav-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #e5e7eb;
}
.nav-name {
  font-size: 14px;
  color: #374151;
}
</style>