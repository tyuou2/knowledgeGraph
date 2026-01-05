<!--<script setup>-->
<!--import { Lock, User } from "@element-plus/icons-vue";-->
<!--import { reactive, ref } from "vue";-->
<!--import { login } from "@/api/auth.ts";-->
<!--import router from "@/router/index.ts";-->

<!--const formRef = ref();-->
<!--const form = reactive({-->
<!--  username: '',-->
<!--  password: '',-->
<!--  remember: false-->
<!--});-->

<!--const rules = {-->
<!--  username: [{ required: true, message: '请输入用户名' }],-->
<!--  password: [{ required: true, message: '请输入密码' }]-->
<!--};-->

<!--function userLogin() {-->
<!--  formRef.value.validate((valid) => {-->
<!--    console.log(form.username)-->
<!--    console.log(form.password)-->
<!--    if (valid) {-->
<!--      login(form.username, form.password, form.remember);-->
<!--    }-->
<!--  });-->
<!--}-->
<!--</script>-->

<!--<template>-->
<!--  <div class="login-container">-->
<!--    &lt;!&ndash; 背景图 &ndash;&gt;-->
<!--    <img class="background-image" src="../../../public/background2.jpg" />-->



<!--    &lt;!&ndash; 登录卡片 &ndash;&gt;-->
<!--    <div class="login-card">-->
<!--      <div class="card-header">-->
<!--        <h2>教学析测系统</h2>-->
<!--        <p>请输入用户名和密码进行登录</p>-->
<!--      </div>-->

<!--      <el-form ref="formRef" :model="form" :rules="rules">-->
<!--        <el-form-item prop="username">-->
<!--          <el-input v-model="form.username" placeholder="用户名 / 邮箱" maxlength="45">-->
<!--            <template #prefix><el-icon><User /></el-icon></template>-->
<!--          </el-input>-->
<!--        </el-form-item>-->

<!--        <el-form-item prop="password">-->
<!--          <el-input v-model="form.password" placeholder="密码" maxlength="20" type="password">-->
<!--            <template #prefix><el-icon><Lock /></el-icon></template>-->
<!--          </el-input>-->
<!--        </el-form-item>-->

<!--        <el-row style="width: 100%">-->
<!--          <el-col :span="12" style="text-align: left;">-->
<!--            <el-form-item prop="remember">-->
<!--              <el-checkbox v-model="form.remember" label="记住我" />-->
<!--            </el-form-item>-->
<!--          </el-col>-->
<!--          <el-col :span="12" style="text-align: right;">-->
<!--            <el-form-item>-->
<!--              <el-link type="primary" @click="router.push('/forgot-password')">忘记密码？</el-link>-->
<!--            </el-form-item>-->
<!--          </el-col>-->
<!--        </el-row>-->

<!--        <el-button class="submit-btn" @click="userLogin" size="large">立即登录</el-button>-->
<!--      </el-form>-->

<!--      <el-divider><span style>没有账号？</span></el-divider>-->
<!--      <el-button class="register-btn" size="large" @click="router.push('/register')">注册</el-button>-->
<!--    </div>-->
<!--  </div>-->
<!--</template>-->

<!--<style scoped>-->
<!--.login-container {-->

<!--  position: relative;-->
<!--  width: 100%;-->
<!--  height: 100%;-->
<!--  background: #0f172a;-->
<!--  display: flex;-->
<!--  justify-content: center;-->
<!--  align-items: center;-->
<!--  overflow: hidden;-->
<!--}-->
<!--.el-divider span {-->
<!--  background-color: transparent;-->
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
<!--  background: rgba(10, 24, 50, 0.6);-->
<!--  backdrop-filter: blur(2px);-->
<!--  z-index: 1;-->
<!--}-->

<!--.login-card {-->
<!--  margin-top: 100px;-->
<!--  position: relative;-->
<!--  z-index: 2;-->
<!--  width: 420px;-->
<!--  padding: 40px 35px;-->
<!--  border-radius: 20px;-->
<!--  background: rgba(255, 255, 255, 0.08);-->
<!--  border: 1px solid rgba(255, 255, 255, 0.2);-->
<!--  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.25);-->
<!--  color: #eee;-->
<!--  animation: fadeInUp 0.8s ease-out;-->
<!--}-->

<!--.card-header {-->
<!--  text-align: center;-->
<!--  margin-bottom: 25px;-->
<!--}-->

<!--.card-header h2 {-->
<!--  font-size: 28px;-->
<!--  font-weight: bold;-->
<!--  color: white;-->
<!--}-->

<!--.card-header p {-->
<!--  font-size: 14px;-->
<!--  color: #ccc;-->
<!--}-->

<!--.el-input {-->
<!--  &#45;&#45;el-input-bg-color: rgba(255, 255, 255, 0.12);-->
<!--  &#45;&#45;el-input-border-color: rgba(255, 255, 255, 0.15);-->
<!--  &#45;&#45;el-input-text-color: #eee;-->
<!--  &#45;&#45;el-input-placeholder-color: rgba(255, 255, 255, 0.6);-->
<!--  border-radius: 10px;-->
<!--}-->

<!--.el-checkbox {-->
<!--  color: #ccc;-->
<!--}-->

<!--.submit-btn,-->
<!--.register-btn {-->
<!--  width: 100%;-->
<!--  margin-top: 10px;-->
<!--  border-radius: 10px;-->
<!--  background: linear-gradient(135deg, #1d4ed8, #38bdf8);-->
<!--  color: white;-->
<!--  border: none;-->
<!--  transition: all 0.3s ease;-->
<!--}-->

<!--.submit-btn:hover,-->
<!--.register-btn:hover {-->
<!--  opacity: 0.9;-->
<!--  transform: translateY(-2px);-->
<!--}-->

<!--@keyframes fadeInUp {-->
<!--  from {-->
<!--    opacity: 0;-->
<!--    transform: translateY(40px);-->
<!--  }-->
<!--  to {-->
<!--    opacity: 1;-->
<!--    transform: translateY(0);-->
<!--  }-->
<!--}-->

<!--@media (max-width: 768px) {-->
<!--  .login-card {-->
<!--    width: 90%;-->
<!--    padding: 30px 20px;-->
<!--  }-->

<!--  .card-header h2 {-->
<!--    font-size: 24px;-->
<!--  }-->

<!--  .card-header p {-->
<!--    font-size: 13px;-->
<!--  }-->
<!--}-->
<!--</style>-->
<script setup>
import { Lock, User } from "@element-plus/icons-vue";
import { reactive, ref } from "vue";
import { login } from "@/api/auth.ts";
import router from "@/router/index.ts";

const formRef = ref();
const form = reactive({
  username: '',
  password: '',
  remember: false
});

const rules = {
  username: [{ required: true, message: '请输入用户名' }],
  password: [{ required: true, message: '请输入密码' }]
};

function userLogin() {
  formRef.value.validate((valid) => {
    console.log(form.username)
    console.log(form.password)
    if (valid) {
      login(form.username, form.password, form.remember);
    }
  });
}
</script>

<template>
  <div class="login-container">
    <!-- 背景图 -->
    <img class="background-image" src="../../../public/background2.jpg" />



    <!-- 登录卡片 -->
    <div class="login-card">
      <div class="card-header">
        <h2>PetroGraph图谱智策</h2>
        <p>请输入用户名和密码进行登录</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名 / 邮箱" maxlength="45">
            <template #prefix><el-icon><User /></el-icon></template>
          </el-input>
        </el-form-item>

        <el-form-item prop="password">
          <el-input v-model="form.password" placeholder="密码" maxlength="20" type="password">
            <template #prefix><el-icon><Lock /></el-icon></template>
          </el-input>
        </el-form-item>

        <el-row style="width: 100%">
          <el-col :span="12" style="text-align: left;">
            <el-form-item prop="remember">
              <el-checkbox v-model="form.remember" label="记住我" />
            </el-form-item>
          </el-col>
          <el-col :span="12" style="text-align: right;">
            <el-form-item>
              <el-link type="primary" @click="router.push('/forgot-password')">忘记密码？</el-link>
            </el-form-item>
          </el-col>
        </el-row>

        <el-button class="submit-btn" @click="userLogin" size="large">立即登录</el-button>
      </el-form>

      <el-divider></el-divider>
      <el-button class="register-btn" size="large" @click="router.push('/register')">注册</el-button>
    </div>
  </div>
</template>

<style scoped>
.login-container {

  position: relative;
  width: 100%;
  height: 100%;
  background: #0f172a;
  display: flex;
  justify-content: center;
  align-items: center;
  overflow: hidden;
}
.el-divider span {
  background-color: transparent;
  color: black;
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
  background: rgba(10, 24, 50, 0.6);
  backdrop-filter: blur(2px);
  z-index: 1;
}

.login-card {
  margin-top: 100px;
  position: relative;
  z-index: 2;
  width: 420px;
  padding: 40px 35px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.2);
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.25);
  color: black;
  animation: fadeInUp 0.8s ease-out;
}

.card-header {
  text-align: center;
  margin-bottom: 25px;
}

.card-header h2 {
  font-size: 28px;
  font-weight: bold;
  color: black;
}

.card-header p {
  font-size: 14px;
  color: black;
}

.el-input {
  --el-input-bg-color: rgba(255, 255, 255, 0.12);
  --el-input-border-color: rgba(255, 255, 255, 0.15);
  --el-input-text-color: black;
  --el-input-placeholder-color: rgba(0, 0, 0, 0.6);
  border-radius: 10px;
}

.el-checkbox {
  color: black;
}

.submit-btn,
.register-btn {
  width: 100%;
  margin-top: 10px;
  border-radius: 10px;
  background: linear-gradient(135deg, #1d4ed8, #38bdf8);
  color: white;
  border: none;
  transition: all 0.3s ease;
}

.submit-btn:hover,
.register-btn:hover {
  opacity: 0.9;
  transform: translateY(-2px);
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(40px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 768px) {
  .login-card {
    width: 90%;
    padding: 30px 20px;
  }

  .card-header h2 {
    font-size: 24px;
  }

  .card-header p {
    font-size: 13px;
  }
}
</style>
