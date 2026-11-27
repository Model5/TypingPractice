import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { loginApi } from '../api/auth'
import { useAuthStore } from '../stores/auth'
import {useMessage} from "./useMessage.js";

export function useLogin() {
    const router = useRouter()
    const route = useRoute()
    const auth = useAuthStore()

    const form = ref({ username: '', password: '' })
    const loading = ref(false)
    const msg = ref('')
    const isError = ref(true)
    const message = useMessage();

    async function handleLogin() {
        if (!form.value.username || !form.value.password) {
            message.error('用户名和密码不能为空')
            isError.value = true
            return
        }

        loading.value = true
        msg.value = ''

        try {
            const res = await loginApi(form.value)

            if (res.code === 200) {
                auth.setLoginInfo(res.data.token, res.data.nickname, res.data.avatar, res.data.role)
                console.log(res.data.role)
                router.push(route.query.redirect || '/practice')
            } else {
                msg.value = res.msg
                message.error(msg.value)
                isError.value = true
            }
        } catch (e) {
            console.error('登录异常:', e)
            msg.value = e.response?.data?.msg || e.message || '登录失败'
            isError.value = true
        } finally {
            loading.value = false
        }
    }

    return { form, loading, msg, isError, handleLogin }
}