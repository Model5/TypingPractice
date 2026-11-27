import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import Practice from '../views/Practice.vue'
import Profile from '../views/Profile.vue'
import Levels from "../views/Levels.vue";
import PublicProfile from "../views/PublicProfile.vue";
import Leaderboard from "../views/Leaderboard.vue";
import Admin from "../views/Admin.vue";

const router = createRouter({
    history: createWebHistory(),
    routes: [
        { path: '/login', component: Login, meta: { guest: true } },
        { path: '/register', component: Register, meta: { guest: true } },

        { path: '/practice', component: Practice, meta: { requiresAuth: true } },
        { path: '/profile', component: Profile, meta: { requiresAuth: true } },

        { path: '/', redirect: '/practice' },

        { path: '/:pathMatch(.*)*', redirect: '/practice' },

        { path: '/levels', component: Levels, meta: { requiresAuth: true } },
        { path: '/practice', component: Practice, meta: { requiresAuth: true } },
        { path: '/practice/:levelId', component: Practice, meta: { requiresAuth: true } },

        { path: '/leaderboard', component: Leaderboard, meta: { requiresAuth: true } },
        { path: '/user/:id', component: PublicProfile, meta: { requiresAuth: true } },

        { path: '/admin', component: Admin, meta: { requiresAuth: true, requiresRole: 'ADMIN' } },
    ],
})

router.beforeEach(async to => {
    const auth = useAuthStore()
    const meta = to.meta || {}

    if (meta.requiresAuth) {
        if (!auth.isLoggedIn) {
            return { path: '/login', query: { redirect: to.fullPath } }
        }
        const valid = await auth.checkAuth()
        if (!valid) {
            return { path: '/login', query: { redirect: to.fullPath } }
        }
    }

    if (meta.requiresRole && auth.role !== meta.requiresRole) {
        return '/profile'
    }

    if (meta.guest && auth.isLoggedIn) {
        return '/levels'
    }

    return true
})

export default router