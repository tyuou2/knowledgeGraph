<!--<script setup>-->
<!--import {Lock, Message, User} from "@element-plus/icons-vue";-->
<!--import {reactive, ref} from "vue";-->
<!--import router from "@/router/index.ts";-->
<!--import axios from "axios";-->
<!--import request from '@/utils/request.js'-->

<!--const formRef = ref()-->

<!--// 定义注册表单数据-->
<!--const form = reactive({-->
<!--  username: '',-->
<!--  password: '',-->
<!--  confirmPassword: '',-->
<!--  email: '',-->
<!--  code: '',-->
<!--})-->
<!--//内容背景提示信息-->
<!--const rules = {-->
<!--  username: [{-->
<!--    required: true,-->
<!--    message: '请输入用户名',-->
<!--    trigger: 'blur'-->
<!--  }],-->
<!--  password: [{-->
<!--    required: true,-->
<!--    message: '请输入密码',-->
<!--    trigger: 'blur'-->
<!--  }],-->
<!--  confirmPassword: [{-->
<!--    required: true,-->
<!--    message: '请确认密码',-->
<!--    trigger: 'blur'-->
<!--  }],-->
<!--  email: [{-->
<!--    required: true,-->
<!--    message: '请输入邮箱',-->
<!--    trigger: 'blur'-->
<!--  }],-->
<!--  code: [{-->
<!--    required: true,-->
<!--    message: '请输入验证码',-->
<!--    trigger: 'blur'-->
<!--  }],-->
<!--}-->

<!--// 添加验证码倒计时功能-->
<!--const codeButtonText = ref('获取验证码')-->
<!--const codeButtonDisabled = ref(false)-->
<!--let timer = null-->

<!--function getVerifyCode() {-->
<!--  if (!form.email) {-->
<!--    ElMessage.warning('请先输入邮箱')-->
<!--    return-->
<!--  }-->

<!--  // 禁用按钮并开始倒计时-->
<!--  codeButtonDisabled.value = true-->
<!--  let countdown = 60 //60秒倒计时-->
<!--  codeButtonText.value = `重新获取(${countdown})`-->

<!--  // 发送获取验证码请求-->
<!--  request.get('/auth/askcode', {-->
<!--    params: {-->
<!--      email: form.email,-->
<!--      type: 'register'-->
<!--    }//发送到后端服务器的参数-->
<!--  }).then(({data}) => {-->
<!--    if (data==null||data.code === 200) {-->
<!--      ElMessage.success('验证码已发送，请查收邮件')-->
<!--    } else {-->
<!--      ElMessage.error(data.message || '验证码发送失败')-->
<!--      // 发送失败时重置倒计时-->
<!--      clearInterval(timer)-->
<!--      codeButtonDisabled.value = false-->
<!--      codeButtonText.value = '获取验证码'-->
<!--    }-->
<!--  }).catch(err => {-->
<!--    console.error(err)-->
<!--    ElMessage.error('验证码发送失败，请稍后再试')-->
<!--    // 发送失败时重置倒计时-->
<!--    clearInterval(timer)-->
<!--    codeButtonDisabled.value = false-->
<!--    codeButtonText.value = '获取验证码'-->
<!--  })-->

<!--  // 开始倒计时-->
<!--  timer = setInterval(() => {-->
<!--    countdown&#45;&#45;-->
<!--    codeButtonText.value = `重新获取(${countdown})`-->
<!--    if (countdown <= 0) {-->
<!--      clearInterval(timer)-->
<!--      codeButtonDisabled.value = false-->
<!--      codeButtonText.value = '获取验证码'-->
<!--    }-->
<!--  }, 1000)-->
<!--}-->

<!--function userRegister() {-->
<!--  formRef.value.validate((valid) => {-->
<!--    if (valid) {-->
<!--      if (form.password !== form.confirmPassword) {-->
<!--        ElMessage.error('两次密码输入不一致')-->
<!--        return-->
<!--      }-->

<!--      // 注册请求-->
<!--      request.post('/auth/register', {-->
<!--        AccountId: 0,-->
<!--        username: form.username,-->
<!--        password: form.password,-->
<!--        email: form.email,-->
<!--        accountNumber: form.username,-->
<!--        code: form.code,-->
<!--      }, {-->
<!--        headers: {-->
<!--          'content-type': 'application/x-www-form-urlencoded'-->
<!--        }-->
<!--      }).then(({data}) => {-->
<!--        console.log(data)-->
<!--        if (data==null||data.code === 200) {-->
<!--          ElMessage.success('注册成功')-->
<!--          router.push('/')-->
<!--        } else {-->
<!--          if (data.message && data.message.includes('管理员ID无效')) {-->
<!--            ElMessage.error('管理员ID无效，无法注册')-->
<!--          } else {-->
<!--            ElMessage.error(data.message || '注册失败')-->
<!--          }-->
<!--        }-->
<!--      }).catch(err => {-->
<!--        console.error(err)-->
<!--        ElMessage.error('注册失败，请稍后再试')-->
<!--      })-->
<!--    }-->
<!--  })-->
<!--}-->
<!--</script>-->

<!--<template>-->
<!--  <div class="register-container">-->
<!--    &lt;!&ndash; 背景图层 &ndash;&gt;-->
<!--    <img class="background-image" src="../../../public/background2.jpg" />-->
<!--    &lt;!&ndash; 中心内容层 &ndash;&gt;-->
<!--    <div class="content-wrapper">-->
<!--      <div class="glass-card">-->
<!--        <div class="card-header">-->
<!--          <h2>注册账号</h2>-->
<!--          <p>请填写以下信息完成注册</p>-->
<!--        </div>-->

<!--        <el-form ref="formRef" :model="form" :rules="rules">-->
<!--          <el-form-item prop="username">-->
<!--            <el-input v-model="form.username" placeholder="用户名" maxlength="20">-->
<!--              <template #prefix>-->
<!--                <el-icon>-->
<!--                  <User/>-->
<!--                </el-icon>-->
<!--              </template>-->
<!--            </el-input>-->
<!--          </el-form-item>-->
<!--          <el-form-item prop="email">-->
<!--            <el-input v-model="form.email" placeholder="邮箱">-->
<!--              <template #prefix>-->
<!--                <el-icon>-->
<!--                  <Message/>-->
<!--                </el-icon>-->
<!--              </template>-->
<!--            </el-input>-->
<!--          </el-form-item>-->

<!--          <el-form-item prop="code">-->
<!--            <div class="code-box">-->
<!--              <el-input v-model="form.code" placeholder="验证码" style="flex: 1;"/>-->
<!--              <el-button-->
<!--                :disabled="codeButtonDisabled"-->
<!--                @click="getVerifyCode"-->
<!--                type="primary">-->
<!--                {{ codeButtonText }}-->
<!--              </el-button>-->
<!--            </div>-->
<!--          </el-form-item>-->

<!--          <el-form-item prop="password">-->
<!--            <el-input v-model="form.password" type="password" placeholder="密码">-->
<!--              <template #prefix>-->
<!--                <el-icon>-->
<!--                  <Lock/>-->
<!--                </el-icon>-->
<!--              </template>-->
<!--            </el-input>-->
<!--          </el-form-item>-->

<!--          <el-form-item prop="confirmPassword">-->
<!--            <el-input v-model="form.confirmPassword" type="password" placeholder="确认密码">-->
<!--              <template #prefix>-->
<!--                <el-icon>-->
<!--                  <Lock/>-->
<!--                </el-icon>-->
<!--              </template>-->
<!--            </el-input>-->
<!--          </el-form-item>-->

<!--          <el-button type="primary" @click="userRegister" class="submit-btn" size="large">立即注册</el-button>-->
<!--        </el-form>-->

<!--        <div class="login-link">-->
<!--          <el-link type="primary" @click="router.push('/')">已有账号？点击登录</el-link>-->
<!--        </div>-->
<!--      </div>-->
<!--    </div>-->
<!--  </div>-->
<!--</template>-->


<!--<style scoped>-->
<!--.register-container {-->
<!--  margin-top: 80px;-->
<!--  width: 100%;-->
<!--  height: 100%;-->
<!--  overflow:hidden;-->
<!--  position: relative;-->
<!--  font-family: 'Segoe UI', Roboto, sans-serif;-->
<!--}-->

<!--.background-layer {-->
<!--  position: fixed;-->
<!--  top: 0;-->
<!--  left: 0;-->
<!--  width: 100%;-->
<!--  height: 100%;-->
<!--  background-size: cover;-->
<!--  filter: brightness(0.7) blur(2px) saturate(1.2);-->
<!--  z-index: 0;-->
<!--}-->

<!--.background-image {-->
<!--  position: fixed;-->
<!--  top: 0;-->
<!--  left: 0;-->
<!--  width: 100%;-->
<!--  height: 100%;-->
<!--  object-fit: cover;-->
<!--  overflow: hidden;-->
<!--  z-index: 0;-->
<!--}-->

<!--.background-layer::after {-->
<!--  content: "";-->
<!--  position: absolute;-->
<!--  inset: 0;-->
<!--  background: rgba(10, 30, 80, 0.5); /* 深蓝色滤镜 */-->
<!--  mix-blend-mode: multiply;-->
<!--  z-index: 1;-->
<!--}-->

<!--.content-wrapper {-->
<!--  position: relative;-->
<!--  z-index: 2; /* 高于背景和滤镜 */-->
<!--  display: flex;-->
<!--  justify-content: center;-->
<!--  align-items: center;-->
<!--  height: 100%;-->
<!--  padding: 20px;-->
<!--}-->

<!--.glass-card {-->
<!--  width: 420px;-->
<!--  padding: 40px 35px;-->
<!--  border-radius: 20px;-->
<!--  backdrop-filter: blur(20px);-->
<!--  background: rgba(255, 255, 255, 0.08);-->
<!--  border: 1px solid rgba(255, 255, 255, 0.25);-->
<!--  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.3);-->
<!--  color: white;-->
<!--}-->

<!--.card-header {-->
<!--  text-align: center;-->
<!--  margin-bottom: 25px;-->
<!--}-->

<!--.card-header h2 {-->
<!--  font-size: 26px;-->
<!--  font-weight: bold;-->
<!--}-->

<!--.card-header p {-->
<!--  font-size: 14px;-->
<!--  color: rgba(255, 255, 255, 0.7);-->
<!--}-->

<!--.code-box {-->
<!--  display: flex;-->
<!--  gap: 10px;-->
<!--  width: 100%;-->
<!--}-->

<!--.el-input {-->
<!--  &#45;&#45;el-input-bg-color: rgba(255, 255, 255, 0.12);-->
<!--  &#45;&#45;el-input-border-color: rgba(255, 255, 255, 0.3);-->
<!--  &#45;&#45;el-input-text-color: #fff;-->
<!--  &#45;&#45;el-input-placeholder-color: rgba(255, 255, 255, 0.5);-->
<!--  border-radius: 10px;-->
<!--}-->

<!--.el-button {-->
<!--  border-radius: 10px;-->
<!--  background: linear-gradient(135deg, #3a7bd5, #00d2ff); /* 冷调深蓝渐变 */-->
<!--  color: white;-->
<!--  border: none;-->
<!--  transition: all 0.3s ease;-->
<!--}-->

<!--.el-button:hover {-->
<!--  opacity: 0.9;-->
<!--  transform: translateY(-1px);-->
<!--}-->

<!--.submit-btn {-->
<!--  width: 100%;-->
<!--  margin-top: 10px;-->
<!--}-->

<!--.login-link {-->
<!--  text-align: center;-->
<!--  margin-top: 20px;-->
<!--}-->
<!--</style>-->
<script setup>
import {Lock, Message, User} from "@element-plus/icons-vue";
import {reactive, ref} from "vue";
import router from "@/router/index.ts";
import axios from "axios";
import request from '@/utils/request.js'

const formRef = ref()

// 定义注册表单数据
const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  email: '',
  code: '',
})
//内容背景提示信息
const rules = {
  username: [{
    required: true,
    message: '请输入用户名',
    trigger: 'blur'
  }],
  password: [{
    required: true,
    message: '请输入密码',
    trigger: 'blur'
  }],
  confirmPassword: [{
    required: true,
    message: '请确认密码',
    trigger: 'blur'
  }],
  email: [{
    required: true,
    message: '请输入邮箱',
    trigger: 'blur'
  }],
  code: [{
    required: true,
    message: '请输入验证码',
    trigger: 'blur'
  }],
}

// 添加验证码倒计时功能
const codeButtonText = ref('获取验证码')
const codeButtonDisabled = ref(false)
let timer = null

function getVerifyCode() {
  if (!form.email) {
    ElMessage.warning('请先输入邮箱')
    return
  }

  // 禁用按钮并开始倒计时
  codeButtonDisabled.value = true
  let countdown = 60 //60秒倒计时
  codeButtonText.value = `重新获取(${countdown})`

  // 发送获取验证码请求
  request.get('/auth/askcode', {
    params: {
      email: form.email,
      type: 'register'
    }//发送到后端服务器的参数
  }).then(({data}) => {
    if (data==null||data.code === 200) {
      ElMessage.success('验证码已发送，请查收邮件')
    } else {
      ElMessage.error(data.message || '验证码发送失败')
      // 发送失败时重置倒计时
      clearInterval(timer)
      codeButtonDisabled.value = false
      codeButtonText.value = '获取验证码'
    }
  }).catch(err => {
    console.error(err)
    ElMessage.error('验证码发送失败，请稍后再试')
    // 发送失败时重置倒计时
    clearInterval(timer)
    codeButtonDisabled.value = false
    codeButtonText.value = '获取验证码'
  })

  // 开始倒计时
  timer = setInterval(() => {
    countdown--
    codeButtonText.value = `重新获取(${countdown})`
    if (countdown <= 0) {
      clearInterval(timer)
      codeButtonDisabled.value = false
      codeButtonText.value = '获取验证码'
    }
  }, 1000)
}

function userRegister() {
  formRef.value.validate((valid) => {
    if (valid) {
      if (form.password !== form.confirmPassword) {
        ElMessage.error('两次密码输入不一致')
        return
      }

      // 注册请求
      request.post('/auth/register', {
        AccountId: 0,
        username: form.username,
        password: form.password,
        email: form.email,
        accountNumber: form.username,
        code: form.code,
      }, {
        headers: {
          'content-type': 'application/x-www-form-urlencoded'
        }
      }).then(({data}) => {
        console.log(data)
        if (data==null||data.code === 200) {
          ElMessage.success('注册成功')
          router.push('/')
        } else {
          if (data.message && data.message.includes('管理员ID无效')) {
            ElMessage.error('管理员ID无效，无法注册')
          } else {
            ElMessage.error(data.message || '注册失败')
          }
        }
      }).catch(err => {
        console.error(err)
        ElMessage.error('注册失败，请稍后再试')
      })
    }
  })
}
</script>

<template>
  <div class="register-container">
    <!-- 背景图层 -->
    <img class="background-image" src="../../../public/background2.jpg" />
    <!-- 中心内容层 -->
    <div class="content-wrapper">
      <div class="glass-card">
        <div class="card-header">
          <h2>注册账号</h2>
          <p>请填写以下信息完成注册</p>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="用户名" maxlength="20">
              <template #prefix>
                <el-icon>
                  <User/>
                </el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item prop="email">
            <el-input v-model="form.email" placeholder="邮箱">
              <template #prefix>
                <el-icon>
                  <Message/>
                </el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="code">
            <div class="code-box">
              <el-input v-model="form.code" placeholder="验证码" style="flex: 1;"/>
              <el-button
                  :disabled="codeButtonDisabled"
                  @click="getVerifyCode"
                  type="primary">
                {{ codeButtonText }}
              </el-button>
            </div>
          </el-form-item>

          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="密码">
              <template #prefix>
                <el-icon>
                  <Lock/>
                </el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="confirmPassword">
            <el-input v-model="form.confirmPassword" type="password" placeholder="确认密码">
              <template #prefix>
                <el-icon>
                  <Lock/>
                </el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-button type="primary" @click="userRegister" class="submit-btn" size="large">立即注册</el-button>
        </el-form>

        <div class="login-link">
          <el-link type="primary" @click="router.push('/')">已有账号？点击登录</el-link>
        </div>
      </div>
    </div>
  </div>
</template>


<style scoped>
.register-container {
  margin-top: 80px;
  width: 100%;
  height: 100%;
  overflow:hidden;
  position: relative;
  font-family: 'Segoe UI', Roboto, sans-serif;
}

.background-layer {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-size: cover;
  filter: brightness(0.7) blur(2px) saturate(1.2);
  z-index: 0;
}

.background-image {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  overflow: hidden;
  z-index: 0;
}

.background-layer::after {
  content: "";
  position: absolute;
  inset: 0;
  background: rgba(10, 30, 80, 0.5); /* 深蓝色滤镜 */
  mix-blend-mode: multiply;
  z-index: 1;
}

.content-wrapper {
  position: relative;
  z-index: 2; /* 高于背景和滤镜 */
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  padding: 20px;
}

.glass-card {
  width: 420px;
  padding: 40px 35px;
  border-radius: 20px;
  backdrop-filter: blur(20px);
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.25);
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.3);
  color: black;
}

.card-header {
  text-align: center;
  margin-bottom: 25px;
}

.card-header h2 {
  font-size: 26px;
  font-weight: bold;
  color: black;
}

.card-header p {
  font-size: 14px;
  color: black;
}

.code-box {
  display: flex;
  gap: 10px;
  width: 100%;
}

.el-input {
  --el-input-bg-color: rgba(255, 255, 255, 0.12);
  --el-input-border-color: rgba(255, 255, 255, 0.3);
  --el-input-text-color: black;
  --el-input-placeholder-color: rgba(0, 0, 0, 0.5);
  border-radius: 10px;
}

.el-button {
  border-radius: 10px;
  background: linear-gradient(135deg, #3a7bd5, #00d2ff); /* 冷调深蓝渐变 */
  color: white;
  border: none;
  transition: all 0.3s ease;
}

.el-button:hover {
  opacity: 0.9;
  transform: translateY(-1px);
}

.submit-btn {
  width: 100%;
  margin-top: 10px;
}

.login-link {
  text-align: center;
  margin-top: 20px;
}
</style>
