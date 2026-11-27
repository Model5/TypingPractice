import { ref, onMounted } from 'vue'
import { getMeApi } from '../api/auth'

export function useMe() {
    const meText = ref('正在验证登录状态...')

    onMounted(async () => {
        try {
            const res = await getMeApi()
            meText.value = res.code === 200 ? (res.data || res.msg) : res.msg
        } catch (e) {
            meText.value = e.response?.data?.msg || '验证失败'
        }
    })

    return { meText }
}