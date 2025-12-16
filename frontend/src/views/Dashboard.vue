<template>
  <div class="dashboard">
    <div class="welcome-card">
      <h1>欢迎使用就业服务平台</h1>
      <p>根据您的用户类型，请选择对应的功能模块</p>

      <div class="user-type-cards">
        <div v-if="userStore.isStudent" class="type-card" @click="$router.push('/student/profile')">
          <el-icon><User /></el-icon>
          <h3>学生端</h3>
          <p>管理简历、浏览岗位、申请职位</p>
        </div>

        <div v-if="userStore.isCompany" class="type-card" @click="$router.push('/company/profile')">
          <el-icon><OfficeBuilding /></el-icon>
          <h3>企业端</h3>
          <p>发布岗位、管理简历、招聘人才</p>
        </div>

        <div v-if="userStore.isSchoolAdmin" class="type-card" @click="$router.push('/school/students')">
          <el-icon><School /></el-icon>
          <h3>学校管理端</h3>
          <p>管理学生、审核企业、统计数据</p>
        </div>

        <div v-if="userStore.isSystemAdmin" class="type-card" @click="$router.push('/system/users')">
          <el-icon><Setting /></el-icon>
          <h3>系统管理端</h3>
          <p>用户管理、系统配置、日志审计</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { User, OfficeBuilding, School, Setting } from '@element-plus/icons-vue';
import { useUserStore } from '@/stores/user';

const userStore = useUserStore();
</script>

<style lang="scss" scoped>
.dashboard {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 80vh;

  .welcome-card {
    text-align: center;
    max-width: 800px;

    h1 {
      font-size: 32px;
      color: #333;
      margin-bottom: 16px;
    }

    p {
      font-size: 16px;
      color: #666;
      margin-bottom: 40px;
    }

    .user-type-cards {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
      gap: 20px;

      .type-card {
        background: #fff;
        border-radius: 12px;
        padding: 30px 20px;
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
        cursor: pointer;
        transition: all 0.3s;

        &:hover {
          transform: translateY(-4px);
          box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
        }

        .el-icon {
          font-size: 48px;
          color: #409eff;
          margin-bottom: 16px;
        }

        h3 {
          font-size: 18px;
          color: #333;
          margin-bottom: 8px;
        }

        p {
          font-size: 14px;
          color: #666;
          margin: 0;
        }
      }
    }
  }
}
</style>

