<template>
  <div class="profile-container">
    <div class="profile-left">
      <el-avatar :src="form.picture" size="180" class="profile-avatar" />
      <el-upload
        class="avatar-uploader"
        :http-request="customUpload"
        :show-file-list="false"
        :before-upload="beforeAvatarUpload"
        :on-success="handleAvatarSuccess"
        :on-error="handleAvatarError"
      >
        <el-button type="primary">上传头像</el-button>
      </el-upload>
    </div>
    <div class="profile-right">
      <h1 class="profile-title">个人信息</h1>
      <el-form :model="form" label-width="100px" class="profile-form">
        <el-form-item label="用户名">
          <el-input v-model="form.username" disabled />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" disabled />
        </el-form-item>
        <el-form-item label="学号/工号">
          <el-input v-model="form.accountNumber" disabled />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" disabled>
            <el-option label="学生" :value="2" />
            <el-option label="教师" :value="1" />
            <el-option label="管理员" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
<!--          <el-button type="primary" @click="updateInfo">保存</el-button>-->
          <el-button class="pw-btn" @click="passwordDialog = true" type="warning" plain
            >更改密码</el-button>
        </el-form-item>
      </el-form>
    </div>
    <!-- 更改密码弹窗 -->
    <el-dialog v-model="passwordDialog" title="更改密码" width="400px">
      <el-form :model="passwordForm" label-width="100px">
        <el-form-item label="旧密码">
          <el-input v-model="passwordForm.oldPassword" type="password" />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="passwordForm.newPassword" type="password" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordDialog = false">取消</el-button>
        <el-button type="primary" @click="changePassword">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script lang="ts" setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getAccountById, updatePassword } from '@/api/adminAccount.ts'
import { uploadAvatar } from '@/api/adminAccount.ts'

interface Account {
  accountId?: number
  username: string
  password: string
  email: string
  accountNumber: string
  role: number
  picture: string
}

const form = ref<Account>({
  username: '',
  password: '',
  email: '',
  accountNumber: '',
  role: 2,
  picture: '',
})

const thisAccountId = Number(localStorage.getItem('accountId'))
const passwordDialog = ref(false)
const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
})
const defaultAvatar = 'http://127.0.0.1:9000/api/v1/download-shared-object/aHR0cDovLzEyNy4wLjAuMTo5MDA1L2RlZmVjdC1kZXRlY3Rpb24vOGZhMDdhODctMTYyNy00N2Y0LWFjNTMtZjBhZjBhYjU2ZGU4LWRlZmF1bHQuanBnP1gtQW16LUFsZ29yaXRobT1BV1M0LUhNQUMtU0hBMjU2JlgtQW16LUNyZWRlbnRpYWw9NEZaT0IyR05STkxGOEJMSURBQlIlMkYyMDI1MDcyMiUyRnVzLWVhc3QtMSUyRnMzJTJGYXdzNF9yZXF1ZXN0JlgtQW16LURhdGU9MjAyNTA3MjJUMDczMjE1WiZYLUFtei1FeHBpcmVzPTQzMjAwJlgtQW16LVNlY3VyaXR5LVRva2VuPWV5SmhiR2NpT2lKSVV6VXhNaUlzSW5SNWNDSTZJa3BYVkNKOS5leUpoWTJObGMzTkxaWGtpT2lJMFJscFBRakpIVGxKT1RFWTRRa3hKUkVGQ1VpSXNJbVY0Y0NJNk1UYzFNekl4TWpZM09Td2ljR0Z5Wlc1MElqb2libUZ0WlNKOS5NYm1VdVhMbU5ESDZlSkwxNW9Ja2l4emp2V3B0MGdteVhuMlgwSENrdlhzTTRMSER4RlFWNWQ1RHRSZFpxNXJoOGRKdU54VEl0UWZPenlpazNTeFp2QSZYLUFtei1TaWduZWRIZWFkZXJzPWhvc3QmdmVyc2lvbklkPW51bGwmWC1BbXotU2lnbmF0dXJlPWNjZDEyNzBiMjQwZmU0YzRhYmU5MGEzZTYzNjdiYWU5NWVjZmMwNGIwOWQ5ZjQzMmU4ZGI5NmQzNzA5ODQzZDc' // 默认头像URL
const fetchAccountInfo = async () => {
  getAccountById(thisAccountId).then((response) => {
    form.value = response.data
    if(!form.value.picture) {
      form.value.picture = defaultAvatar
    }
  })
}

const beforeAvatarUpload = (file: File) => {
  const isJPG = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isJPG) ElMessage.error('只能上传 JPG/PNG 格式!')
  if (!isLt2M) ElMessage.error('图片大小不能超过 2MB!')
  return isJPG && isLt2M
}

const customUpload = async (options: any) => {
  const { file } = options
  try {
    const response = await uploadAvatar(thisAccountId, file)
    if (response && response.code === 200 && response.data) {
      options.onSuccess(response.data) // 只触发成功回调
    } else {
      options.onError(new Error(response?.message || '上传失败')) // 只触发失败回调
    }
  } catch (error) {
    options.onError(error) // 捕获异常并触发失败回调
  }
}

const handleAvatarSuccess = (response: any) => {
  if (response) {
    console.log("handle成功")
    form.value.picture = response // 使用服务器返回的图片 URL
    ElMessage.success('头像更换成功')
    window.location.reload()
  }
}

const handleAvatarError = () => {
  console.log("handle失败")
  ElMessage.error('上传失败，请检查网络或稍后重试')
}



const updateInfo = async () => {
  ElMessage.success('保存成功')
}



const changePassword = async () => {
  if (!passwordForm.value.oldPassword || !passwordForm.value.newPassword) {
    ElMessage.error('请填写完整')
    return
  }
  updatePassword(thisAccountId, passwordForm.value.oldPassword, passwordForm.value.newPassword)
    .then((response) => {
      console.log(response)
      if (response.code == 200) {
        ElMessage.success('密码修改成功')
        passwordDialog.value = false
      } else {
        ElMessage.error(response.data.message || '密码修改失败')
      }
    })
    .catch((error) => {
      ElMessage.error('网络错误，请稍后重试')
      console.error(error)
    })
  passwordForm.value.oldPassword = ''
  passwordForm.value.newPassword = ''
}

onMounted(fetchAccountInfo)
</script>

<style scoped>
.profile-container {
  display: flex;
  width: 100%;
  max-width: 1000px;
  margin: 50px auto;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}
.profile-left {
  width: 40%;
  background: #f5f7fa;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
}
.profile-avatar {
  width: 180px !important;
  height: 180px !important;
  border: 4px solid #e0e7ef;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}
.avatar-btn {
  margin-top: 10px;
  padding: 10px 20px;
  font-size: 16px;
  border-radius: 20px;
  background: #409eff;
  color: #fff;
  transition: background 0.3s;
}
.avatar-btn:hover {
  background: #66b1ff;
}
.profile-right {
  width: 60%;
  padding: 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}
.profile-title {
  font-size: 28px;
  font-weight: bold;
  color: #333;
  margin-bottom: 30px;
}
.profile-form {
  max-width: 400px;
}
.el-form-item {
  margin-bottom: 20px;
}
.el-button {
  border-radius: 20px;
  font-size: 14px;
  padding: 10px 20px;
}
.pw-btn {
  background: linear-gradient(90deg, #6a5af9 0%, #7f53ac 100%);
  color: #fff;
  border: none;
  border-radius: 24px;
  font-size: 16px;
  font-weight: bold;
  padding: 12px 32px;
  box-shadow: 0 4px 16px rgba(122, 86, 249, 0.15);
  transition: background 0.3s, box-shadow 0.3s, transform 0.2s;
}

.pw-btn:hover {
  background: linear-gradient(90deg, #7f53ac 0%, #6a5af9 100%);
  box-shadow: 0 8px 24px rgba(122, 86, 249, 0.25);
  transform: translateY(-2px) scale(1.04);
  color: #fff;
}
</style>