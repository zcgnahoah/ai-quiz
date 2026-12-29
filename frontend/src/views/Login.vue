<template>
  <div class="login-page">
    <div class="login-box">
      <div class="brand">
        <h1>AI 面试刷题小站</h1>
        <p>Java 后端高频题 + 大模型讲解，边刷边问</p>
      </div>

      <el-tabs v-model="tab" stretch>
        <el-tab-pane label="登录" name="login">
          <el-form ref="loginRef" :model="loginForm" :rules="loginRules" label-position="top">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="loginForm.username" placeholder="student" size="large" />
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="123456"
                size="large"
                show-password
                @keyup.enter="doLogin"
              />
            </el-form-item>
            <el-button type="primary" size="large" style="width: 100%" :loading="loading" @click="doLogin">
              登录
            </el-button>
          </el-form>
          <div class="tip">演示账号：student / 123456</div>
        </el-tab-pane>

        <el-tab-pane label="注册" name="register">
          <el-form ref="registerRef" :model="registerForm" :rules="registerRules" label-position="top">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="registerForm.username" placeholder="字母数字下划线，3-20 位" size="large" />
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input
                v-model="registerForm.password"
                type="password"
                placeholder="至少 6 位"
                size="large"
                show-password
              />
            </el-form-item>
            <el-form-item label="昵称（可选）">
              <el-input v-model="registerForm.nickname" placeholder="怎么称呼你" size="large" />
            </el-form-item>
            <el-button type="primary" size="large" style="width: 100%" :loading="loading" @click="doRegister">
              注册并登录
            </el-button>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login, register } from '../api/auth'

const router = useRouter()
const tab = ref('login')
const loading = ref(false)

const loginRef = ref()
const registerRef = ref()

const loginForm = reactive({ username: 'student', password: '123456' })
const registerForm = reactive({ username: '', password: '', nickname: '' })

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度需在 3-20 位之间', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 32, message: '长度需在 6-32 位之间', trigger: 'blur' }
  ]
}

const saveAndGo = (data) => {
  localStorage.setItem('token', data.token)
  localStorage.setItem('user', JSON.stringify(data.user))
  ElMessage.success(`欢迎，${data.user.nickname || data.user.username}`)
  router.push('/practice')
}

const doLogin = async () => {
  await loginRef.value.validate()
  loading.value = true
  try {
    saveAndGo(await login({ ...loginForm }))
  } finally {
    loading.value = false
  }
}

const doRegister = async () => {
  await registerRef.value.validate()
  loading.value = true
  try {
    saveAndGo(await register({ ...registerForm }))
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #eef1f6 0%, #f7f7f5 55%, #eaf0ee 100%);
  padding: 24px;
}

.login-box {
  width: 100%;
  max-width: 420px;
  background: #fff;
  border-radius: 12px;
  padding: 32px;
  box-shadow: 0 12px 40px rgba(26, 27, 28, 0.08);
}

.brand {
  text-align: center;
  margin-bottom: 18px;
}

.brand h1 {
  font-size: 22px;
  margin: 0 0 8px;
  color: #1a1b1c;
}

.brand p {
  margin: 0;
  font-size: 13px;
  color: #5f6670;
}

.tip {
  margin-top: 14px;
  font-size: 12px;
  color: #9aa0a6;
  text-align: center;
}
</style>
