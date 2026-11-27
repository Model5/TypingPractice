<template>

  <div class="page" ref="pageRef">
    <div class="card login-card">
      <h2 class="anim-item">登录</h2>
      <input v-model="form.username" placeholder="用户名" class="anim-item" />
      <input v-model="form.password" type="password" placeholder="密码" class="anim-item" />
      <button @click="handleLogin" :disabled="loading" class="anim-item">
        <span>{{ loading ? '登录中...' : '登录' }}</span>
      </button>
      <p class="link anim-item">还没有账号？<router-link to="/register">去注册</router-link></p>
    </div>
    <div class="intro-card">
      <h3 class="intro-title">简介</h3>
      <p class="intro-text">
        是一个轻量的在线打字训练平台。注册登录后，你可以随时开始练习，系统会记录你的打字速度与准确率。没有花哨的功能，只有干净的界面和专注的练习体验。每天几分钟，让指尖跟上思维。
      </p>
    </div>
  </div>
</template>

<script setup>
import { useLogin } from '../composables/useLogin'
import Loading from '../components/loading.vue'
import router from "../router/index.js";
import { gsap } from 'gsap'
import {onMounted, onUnmounted, ref} from "vue";

const { form, loading, msg, isError, handleLogin } = useLogin()

const pageRef = ref(null)
let ctx

onMounted(() => {
  ctx = gsap.context(() => {
    // 登录卡片：从左下角移动到原位
    gsap.from('.login-card', {
      opacity: 0,
      x: -80,
      y: 80,
      duration: 0.8,
      ease: 'power3.out',
      clearProps: 'transform,opacity',
    })

    gsap.from('.login-card .anim-item', {
      opacity: 0,
      y: -16,
      stagger: 0.1,
      delay: 0.4,
      duration: 0.5,
      ease: 'power2.out',
      clearProps: 'transform,opacity',
    })

    gsap.from('.intro-card', {
      opacity: 0,
      x: 80,
      y: -80,
      delay: 0.15,
      duration: 0.8,
      ease: 'power3.out',
      clearProps: 'transform,opacity',
    })

    gsap.from('.intro-card .intro-title, .intro-card .intro-text', {
      opacity: 0,
      y: -12,
      stagger: 0.15,
      delay: 0.55,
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
    name: 'Login',
  }
</script>

<style scoped src="../assets/styles/auth.css"></style>