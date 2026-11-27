<template>
  <div class="page" ref="pageRef">
    <div class="card register-card">
      <h2 class="anim-item">注册</h2>
      <input v-model="form.username" placeholder="用户名" class="anim-item" />
      <input v-model="form.password" type="password" placeholder="密码" class="anim-item" />
      <input v-model="form.nickname" placeholder="昵称（可选）" class="anim-item" />
      <button @click="handleRegister" :disabled="loading" class="anim-item">
        <span>{{ loading ? '注册中...' : '注册' }}</span>
      </button>
      <p class="link anim-item">已有账号？<router-link to="/login">去登录</router-link></p>
    </div>
  </div>
</template>

<script setup>
import {onMounted, onUnmounted, ref} from 'vue'
import { useRouter } from 'vue-router'
import {useMessage} from "../composables/useMessage.js";
import Loading from "../components/loading.vue";
import {registerApi} from "../api/auth.js";
import * as loading2 from "vue-router/dist/index-D2jnW06w.d.ts";
import { gsap } from 'gsap'

const router = useRouter()
const form = ref({ username: '', password: '', nickname: '' })
const loading = ref(false)
const msg = ref('')
const isError = ref(true)
const message = useMessage();

async function handleRegister() {
  if (!form.value.username || !form.value.password) {
    message.error('用户名和密码不能为空'); isError.value = true; return
  }
  loading.value = true; msg.value = ''
  try {
    const res = await registerApi(form.value)
    if (res.code === 200) {
      isError.value = false; message.success('注册成功，即将跳转登录页');
      setTimeout(() => loading2.in('/login'), 1200)
    } else {
      msg.value = res.msg; isError.value = true
    }
  } catch (e) {
    message.error(e.response?.data?.msg || '注册失败'); isError.value = true
  } finally {
    loading.value = false
  }
}

const pageRef = ref(null)
let ctx

onMounted(() => {
  ctx = gsap.context(() => {
    gsap.from('.register-card', {
      opacity: 0,
      y: -80,
      duration: 0.8,
      ease: 'power3.out',
      clearProps: 'transform,opacity',
    })

    gsap.from('.register-card .anim-item', {
      opacity: 0,
      y: -16,
      stagger: 0.1,
      delay: 0.4,
      duration: 0.5,
      ease: 'power2.out',
      clearProps: 'transform,opacity',
    })
  }, pageRef.value)
})

onUnmounted(() => ctx?.revert())

</script>

<script>
import Loading from "../components/loading.vue";

export default {
  name: "Register",
}
</script>

<style scoped src="../assets/styles/auth.css"></style>