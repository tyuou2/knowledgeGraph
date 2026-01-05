<!--<script setup>-->
<!--import { reactive, ref } from 'vue'-->
<!--import { ElMessage } from 'element-plus'-->
<!--import { Lock, Message, User, ArrowLeft } from '@element-plus/icons-vue'-->
<!--import router from '@/router'-->
<!--import {resetPassword } from '@/api/auth.ts'-->
<!--import request from '@/utils/request.js'-->
<!--const formRef = ref()-->
<!--const coldTime = ref(0)-->

<!--const form = reactive({-->
<!--  email: '',-->
<!--  code: '',-->
<!--  password: '',-->
<!--  password_repeat: '',-->
<!--})-->

<!--const validatePassword = (rule, value, callback) => {-->
<!--  if (value === '') {-->
<!--    callback(new Error('请再次输入密码'))-->
<!--  } else if (value !== form.password) {-->
<!--    callback(new Error('两次输入的密码不一致'))-->
<!--  } else {-->
<!--    callback()-->
<!--  }-->
<!--}-->

<!--const rules = {-->
<!--  email: [-->
<!--    { required: true, message: '请输入邮件地址', trigger: 'blur' },-->
<!--    { type: 'email', message: '请输入合法的邮件地址', trigger: ['blur', 'change'] },-->
<!--  ],-->
<!--  code: [{ required: true, message: '请输入获取的验证码', trigger: 'blur' }],-->
<!--  password: [-->
<!--    { required: true, message: '请输入新密码', trigger: 'blur' },-->
<!--    { min: 6, max: 20, message: '密码的长度必须在6-20个字符之间', trigger: 'blur' },-->
<!--  ],-->
<!--  password_repeat: [{ validator: validatePassword, trigger: ['blur', 'change'] }],-->
<!--}-->
<!--function askVerifyCode(email, type, onSuccess, onError) {-->
<!--  request.get('/auth/askcode', {-->
<!--    params: {-->
<!--      email,-->
<!--      type // 'reset' 表示找回密码-->
<!--    }-->
<!--  }).then(({ data }) => {-->
<!--    if (data == null || data.code === 200) {-->
<!--      onSuccess && onSuccess()-->
<!--    } else {-->
<!--      onError && onError(data.message || '验证码发送失败')-->
<!--    }-->
<!--  }).catch(err => {-->
<!--    console.error(err)-->
<!--    onError && onError('验证码发送失败，请稍后再试')-->
<!--  })-->
<!--}-->
<!--const handleAskCode = () => {-->
<!--  formRef.value.validateField('email', (isValid) => {-->
<!--    if (isValid) {-->
<!--      coldTime.value = 60-->
<!--      askVerifyCode(-->
<!--        form.email,-->
<!--        'reset',-->
<!--        () => {-->
<!--          ElMessage.success(`验证码已发送到邮箱：${form.email}，请注意查收`)-->
<!--          const timer = setInterval(() => {-->
<!--            coldTime.value&#45;&#45;-->
<!--            if (coldTime.value === 0) {-->
<!--              clearInterval(timer)-->
<!--            }-->
<!--          }, 1000)-->
<!--        },-->
<!--        (message) => {-->
<!--          ElMessage.warning(message)-->
<!--          coldTime.value = 0-->
<!--        },-->
<!--      )-->
<!--    } else {-->
<!--      ElMessage.warning('请填写正确的电子邮件地址')-->
<!--    }-->
<!--  })-->
<!--}-->

<!--const handleConfirmReset = () => {-->
<!--  formRef.value.validate((isValid) => {-->
<!--    if (isValid) {-->
<!--      resetPassword(-->
<!--        form.email,-->
<!--        form.code,-->
<!--        form.password,-->
<!--        () => {-->
<!--          ElMessage.success('密码重置成功，请使用新密码登录')-->
<!--          router.push('/')-->
<!--        },-->
<!--        (message) => {-->
<!--          ElMessage.warning(message)-->
<!--        },-->
<!--      )-->
<!--    } else {-->
<!--      ElMessage.warning('请完整填写表单内容')-->
<!--    }-->
<!--  })-->
<!--}-->
<!--</script>-->

<!--<template>-->
<!--  <div class="reset-container">-->
<!--    <img class="background-image" src="../../../public/background2.jpg" />-->
<!--    <div class="reset-card">-->
<!--      <div class="card-header">-->
<!--        <h2>忘记密码——修改密码</h2>-->
<!--        <p>请输入您的邮箱地址和新密码</p>-->
<!--      </div>-->

<!--      <el-form ref="formRef" :model="form" :rules="rules" @submit.prevent>-->
<!--        <el-form-item prop="email">-->
<!--          <el-input v-model="form.email" placeholder="电子邮件地址" maxlength="50">-->
<!--            <template #prefix>-->
<!--              <el-icon>-->
<!--                <Message />-->
<!--              </el-icon>-->
<!--            </template>-->
<!--          </el-input>-->
<!--        </el-form-item>-->

<!--        <el-form-item prop="code">-->
<!--          <el-row :gutter="10" style="width: 100%">-->
<!--            <el-col :span="16">-->
<!--              <el-input v-model="form.code" placeholder="验证码" maxlength="6">-->
<!--                <template #prefix>-->
<!--                  <el-icon>-->
<!--                    <User />-->
<!--                  </el-icon>-->
<!--                </template>-->
<!--              </el-input>-->
<!--            </el-col>-->
<!--            <el-col :span="8">-->
<!--              <el-button-->
<!--                @click="handleAskCode"-->
<!--                :disabled="coldTime > 0"-->
<!--                type="primary"-->
<!--                plain-->
<!--                class="code-btn"-->
<!--              >-->
<!--                {{ coldTime > 0 ? `请稍后 ${coldTime}s` : '获取验证码' }}-->
<!--              </el-button>-->
<!--            </el-col>-->
<!--          </el-row>-->
<!--        </el-form-item>-->

<!--        <el-form-item prop="password">-->
<!--          <el-input v-model="form.password" placeholder="新密码" maxlength="20" type="password">-->
<!--            <template #prefix>-->
<!--              <el-icon>-->
<!--                <Lock />-->
<!--              </el-icon>-->
<!--            </template>-->
<!--          </el-input>-->
<!--        </el-form-item>-->

<!--        <el-form-item prop="password_repeat">-->
<!--          <el-input-->
<!--            v-model="form.password_repeat"-->
<!--            placeholder="确认新密码"-->
<!--            maxlength="20"-->
<!--            type="password"-->
<!--          >-->
<!--            <template #prefix>-->
<!--              <el-icon>-->
<!--                <Lock />-->
<!--              </el-icon>-->
<!--            </template>-->
<!--          </el-input>-->
<!--        </el-form-item>-->

<!--        <el-button class="submit-btn" @click="handleConfirmReset" size="large">确认重置</el-button>-->
<!--      </el-form>-->

<!--      <div class="back-link">-->
<!--        <el-link type="info" @click="router.push('/')">-->
<!--          <el-icon style="margin-right: 5px">-->
<!--            <ArrowLeft />-->
<!--          </el-icon>-->
<!--          返回登录-->
<!--        </el-link>-->
<!--      </div>-->
<!--    </div>-->
<!--  </div>-->
<!--</template>-->

<!--<style scoped>-->
<!--.reset-container {-->
<!--  position: relative;-->
<!--  width: 100%;-->
<!--  height: 100%;-->
<!--  background: #0f172a;-->
<!--  display: flex;-->
<!--  justify-content: center;-->
<!--  align-items: center;-->
<!--  overflow: hidden;-->
<!--}-->

<!--.background-image {-->
<!--  position: fixed;-->
<!--  top: 0;-->
<!--  left: 0;-->
<!--  width: 100%;-->
<!--  height: 100%;-->
<!--  object-fit: cover;-->
<!--  z-index: 0;-->
<!--}-->

<!--.overlay {-->
<!--  position: absolute;-->
<!--  top: 0;-->
<!--  left: 0;-->
<!--  width: 100%;-->
<!--  height: 100%;-->
<!--  background: rgba(70, 146, 10, 5);-->
<!--  backdrop-filter: blur(2px);-->
<!--  z-index: 1;-->
<!--}-->

<!--.reset-card {-->
<!--  margin-top:100px;-->
<!--  position: relative;-->
<!--  z-index: 2;-->
<!--  width: 420px;-->
<!--  padding: 35px 30px;-->
<!--  border-radius: 20px;-->
<!--  background: rgba(255, 255, 255, 0.08);-->
<!--  border: 1px solid rgba(255, 255, 255, 0.2);-->
<!--  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.25);-->
<!--  color: #eee;-->
<!--  animation: fadeInUp 0.7s ease-out;-->
<!--}-->

<!--.card-header {-->
<!--  text-align: center;-->
<!--  margin-bottom: 20px;-->
<!--}-->

<!--.card-header h2 {-->
<!--  font-size: 26px;-->
<!--  font-weight: bold;-->
<!--  color: white;-->
<!--}-->

<!--.card-header p {-->
<!--  font-size: 13px;-->
<!--  color: #ccc;-->
<!--  margin-top: 5px;-->
<!--}-->

<!--.el-input {-->
<!--  &#45;&#45;el-input-bg-color: rgba(255, 255, 255, 0.12);-->
<!--  &#45;&#45;el-input-border-color: rgba(255, 255, 255, 0.15);-->
<!--  &#45;&#45;el-input-text-color: #eee;-->
<!--  &#45;&#45;el-input-placeholder-color: rgba(255, 255, 255, 0.6);-->
<!--  border-radius: 8px;-->
<!--}-->

<!--.code-btn {-->
<!--  width: 100%;-->
<!--  border-radius: 8px;-->
<!--}-->

<!--.submit-btn {-->
<!--  width: 100%;-->
<!--  margin-top: 15px;-->
<!--  border-radius: 8px;-->
<!--  background: linear-gradient(135deg, #f59e0b, #fbbf24); /* Warning color gradient */-->
<!--  color: white;-->
<!--  border: none;-->
<!--  transition: all 0.3s ease;-->
<!--}-->

<!--.submit-btn:hover {-->
<!--  opacity: 0.9;-->
<!--  transform: translateY(-2px);-->
<!--}-->

<!--.back-link {-->
<!--  margin-top: 20px;-->
<!--  text-align: center;-->
<!--}-->

<!--.back-link .el-link {-->
<!--  color: #aaa;-->
<!--  font-size: 14px;-->
<!--}-->

<!--.back-link .el-link:hover {-->
<!--  color: #ccc;-->
<!--}-->

<!--@keyframes fadeInUp {-->
<!--  from {-->
<!--    opacity: 0;-->
<!--    transform: translateY(30px);-->
<!--  }-->
<!--  to {-->
<!--    opacity: 1;-->
<!--    transform: translateY(0);-->
<!--  }-->
<!--}-->

<!--@media (max-width: 768px) {-->
<!--  .reset-card {-->
<!--    width: 90%;-->
<!--    padding: 30px 20px;-->
<!--  }-->

<!--  .card-header h2 {-->
<!--    font-size: 22px;-->
<!--  }-->
<!--}-->
<!--</style>-->

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Lock, Message, User, ArrowLeft } from '@element-plus/icons-vue'
import router from '@/router'
import {resetPassword } from '@/api/auth.ts'
import request from '@/utils/request.js'
const formRef = ref()
const coldTime = ref(0)

const form = reactive({
  email: '',
  code: '',
  password: '',
  password_repeat: '',
})

const validatePassword = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  email: [
    { required: true, message: '请输入邮件地址', trigger: 'blur' },
    { type: 'email', message: '请输入合法的邮件地址', trigger: ['blur', 'change'] },
  ],
  code: [{ required: true, message: '请输入获取的验证码', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码的长度必须在6-20个字符之间', trigger: 'blur' },
  ],
  password_repeat: [{ validator: validatePassword, trigger: ['blur', 'change'] }],
}
function askVerifyCode(email, type, onSuccess, onError) {
  request.get('/auth/askcode', {
    params: {
      email,
      type // 'reset' 表示找回密码
    }
  }).then(({ data }) => {
    if (data == null || data.code === 200) {
      onSuccess && onSuccess()
    } else {
      onError && onError(data.message || '验证码发送失败')
    }
  }).catch(err => {
    console.error(err)
    onError && onError('验证码发送失败，请稍后再试')
  })
}
const handleAskCode = () => {
  formRef.value.validateField('email', (isValid) => {
    if (isValid) {
      coldTime.value = 60
      askVerifyCode(
          form.email,
          'reset',
          () => {
            ElMessage.success(`验证码已发送到邮箱：${form.email}，请注意查收`)
            const timer = setInterval(() => {
              coldTime.value--
              if (coldTime.value === 0) {
                clearInterval(timer)
              }
            }, 1000)
          },
          (message) => {
            ElMessage.warning(message)
            coldTime.value = 0
          },
      )
    } else {
      ElMessage.warning('请填写正确的电子邮件地址')
    }
  })
}

const handleConfirmReset = () => {
  formRef.value.validate((isValid) => {
    if (isValid) {
      resetPassword(
          form.email,
          form.code,
          form.password,
          () => {
            ElMessage.success('密码重置成功，请使用新密码登录')
            router.push('/')
          },
          (message) => {
            ElMessage.warning(message)
          },
      )
    } else {
      ElMessage.warning('请完整填写表单内容')
    }
  })
}
</script>

<template>
  <div class="reset-container">
    <img class="background-image" src="../../../public/background2.jpg" />
    <div class="reset-card">
      <div class="card-header">
        <h2>忘记密码——修改密码</h2>
        <p>请输入您的邮箱地址和新密码</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" @submit.prevent>
        <el-form-item prop="email">
          <el-input v-model="form.email" placeholder="电子邮件地址" maxlength="50">
            <template #prefix>
              <el-icon>
                <Message />
              </el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item prop="code">
          <el-row :gutter="10" style="width: 100%">
            <el-col :span="16">
              <el-input v-model="form.code" placeholder="验证码" maxlength="6">
                <template #prefix>
                  <el-icon>
                    <User />
                  </el-icon>
                </template>
              </el-input>
            </el-col>
            <el-col :span="8">
              <el-button
                  @click="handleAskCode"
                  :disabled="coldTime > 0"
                  type="primary"
                  plain
                  class="code-btn"
              >
                {{ coldTime > 0 ? `请稍后 ${coldTime}s` : '获取验证码' }}
              </el-button>
            </el-col>
          </el-row>
        </el-form-item>

        <el-form-item prop="password">
          <el-input v-model="form.password" placeholder="新密码" maxlength="20" type="password">
            <template #prefix>
              <el-icon>
                <Lock />
              </el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item prop="password_repeat">
          <el-input
              v-model="form.password_repeat"
              placeholder="确认新密码"
              maxlength="20"
              type="password"
          >
            <template #prefix>
              <el-icon>
                <Lock />
              </el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-button class="submit-btn" @click="handleConfirmReset" size="large">确认重置</el-button>
      </el-form>

      <div class="back-link">
        <el-link type="info" @click="router.push('/')">
          <el-icon style="margin-right: 5px">
            <ArrowLeft />
          </el-icon>
          返回登录
        </el-link>
      </div>
    </div>
  </div>
</template>

<style scoped>
.reset-container {
  position: relative;
  width: 100%;
  height: 100%;
  background: #0f172a;
  display: flex;
  justify-content: center;
  align-items: center;
  overflow: hidden;
}

.background-image {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  z-index: 0;
}

.overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(70, 146, 10, 5);
  backdrop-filter: blur(2px);
  z-index: 1;
}

.reset-card {
  margin-top:100px;
  position: relative;
  z-index: 2;
  width: 420px;
  padding: 35px 30px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.2);
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.25);
  color: black;
  animation: fadeInUp 0.7s ease-out;
}

.card-header {
  text-align: center;
  margin-bottom: 20px;
}

.card-header h2 {
  font-size: 26px;
  font-weight: bold;
  color: black;
}

.card-header p {
  font-size: 13px;
  color: black;
  margin-top: 5px;
}

.el-input {
  --el-input-bg-color: rgba(255, 255, 255, 0.12);
  --el-input-border-color: rgba(255, 255, 255, 0.15);
  --el-input-text-color: black;
  --el-input-placeholder-color: rgba(0, 0, 0, 0.6);
  border-radius: 8px;
}

.code-btn {
  width: 100%;
  border-radius: 8px;
}

.submit-btn {
  width: 100%;
  margin-top: 15px;
  border-radius: 8px;
  background: linear-gradient(135deg, #f59e0b, #fbbf24); /* Warning color gradient */
  color: white;
  border: none;
  transition: all 0.3s ease;
}

.submit-btn:hover {
  opacity: 0.9;
  transform: translateY(-2px);
}

.back-link {
  margin-top: 20px;
  text-align: center;
}

.back-link .el-link {
  color: black;
  font-size: 14px;
}

.back-link .el-link:hover {
  color: black;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 768px) {
  .reset-card {
    width: 90%;
    padding: 30px 20px;
  }

  .card-header h2 {
    font-size: 22px;
  }
}
</style>
