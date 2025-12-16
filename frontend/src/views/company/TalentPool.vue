<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-left">
        <h2>人才库</h2>
        <p>管理您收藏的优质人才</p>
      </div>
      <div class="header-right">
        <el-button @click="importTalents">
          <el-icon><Upload /></el-icon>
          导入人才
        </el-button>
        <el-button type="primary" @click="exportTalents">
          <el-icon><Download /></el-icon>
          导出人才
        </el-button>
      </div>
    </div>
    
    <!-- 筛选和搜索 -->
    <el-card class="filter-card">
      <el-form :model="filterForm" :inline="true" class="filter-form">
        <el-form-item label="姓名/关键词">
          <el-input
            v-model="filterForm.keyword"
            placeholder="请输入姓名或关键词"
            style="width: 200px"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="标签分类">
          <el-select v-model="filterForm.tags" placeholder="请选择标签" style="width: 150px" clearable multiple>
            <el-option 
              v-for="tag in tagOptions" 
              :key="tag.id" 
              :label="tag.name" 
              :value="tag.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="学历">
          <el-select v-model="filterForm.education" placeholder="请选择学历" style="width: 100px" clearable>
            <el-option label="专科" :value="1" />
            <el-option label="本科" :value="2" />
            <el-option label="硕士" :value="3" />
            <el-option label="博士" :value="4" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="工作经验">
          <el-select v-model="filterForm.experience" placeholder="请选择经验" style="width: 120px" clearable>
            <el-option label="应届生" value="应届毕业生" />
            <el-option label="1年以下" value="1年以下" />
            <el-option label="1-3年" value="1-3年" />
            <el-option label="3-5年" value="3-5年" />
            <el-option label="5年以上" value="5年以上" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="收藏时间">
          <el-date-picker
            v-model="filterForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 240px"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 标签管理 -->
    <el-card class="tags-card">
      <template #header>
        <div class="card-header">
          <span>标签管理</span>
          <el-button type="text" @click="showTagManager = !showTagManager">
            {{ showTagManager ? '收起' : '展开' }}
          </el-button>
        </div>
      </template>
      
      <el-collapse-transition>
        <div v-show="showTagManager" class="tags-content">
          <div class="tags-list">
            <el-tag
              v-for="tag in tagOptions"
              :key="tag.id"
              :type="tag.color"
              closable
              @close="deleteTag(tag)"
              class="tag-item"
            >
              {{ tag.name }} ({{ tag.count }})
            </el-tag>
            
            <el-input
              v-if="showTagInput"
              ref="tagInputRef"
              v-model="newTagName"
              size="small"
              style="width: 120px"
              @keyup.enter="addTag"
              @blur="addTag"
            />
            <el-button v-else size="small" @click="showNewTag">
              <el-icon><Plus /></el-icon>
              新建标签
            </el-button>
          </div>
        </div>
      </el-collapse-transition>
    </el-card>
    
    <!-- 人才列表 -->
    <el-card class="talents-card">
      <div class="talents-header">
        <div class="header-left">
          <span class="result-count">共 {{ pagination.total }} 位人才</span>
        </div>
        <div class="header-right">
          <el-select v-model="sortBy" @change="handleSort" style="width: 120px">
            <el-option label="收藏时间" value="time" />
            <el-option label="匹配度" value="match" />
            <el-option label="学历" value="education" />
            <el-option label="经验" value="experience" />
          </el-select>
          <el-radio-group v-model="viewMode" size="small" style="margin-left: 16px;">
            <el-radio-button label="list">列表</el-radio-button>
            <el-radio-button label="card">卡片</el-radio-button>
          </el-radio-group>
        </div>
      </div>
      
      <!-- 列表视图 -->
      <div v-if="viewMode === 'list'" class="talents-list">
        <el-table :data="talentList" style="width: 100%">
          <el-table-column prop="candidateName" label="姓名" width="120">
            <template #default="{ row }">
              <div class="candidate-name">
                <el-avatar :src="row.avatar" size="small">{{ row.candidateName.charAt(0) }}</el-avatar>
                <span>{{ row.candidateName }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="age" label="年龄" width="80" />
          <el-table-column prop="education" label="学历" width="100">
            <template #default="{ row }">
              {{ getEducationText(row.education) }}
            </template>
          </el-table-column>
          <el-table-column prop="workExperience" label="工作经验" width="120" />
          <el-table-column prop="location" label="所在地" width="120" />
          <el-table-column prop="expectedSalary" label="期望薪资" width="120" />
          <el-table-column label="标签" width="200">
            <template #default="{ row }">
              <div class="talent-tags">
                <el-tag
                  v-for="tag in row.tags"
                  :key="tag.id"
                  :type="tag.color"
                  size="small"
                  class="tag-item"
                >
                  {{ tag.name }}
                </el-tag>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="collectedTime" label="收藏时间" width="150" />
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button size="small" @click="viewTalent(row)">查看</el-button>
              <el-button size="small" @click="contactTalent(row)">联系</el-button>
              <el-dropdown @command="(command) => handleTalentAction(command, row)">
                <el-button size="small">
                  更多
                  <el-icon><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="addTag">添加标签</el-dropdown-item>
                    <el-dropdown-item command="addNote">添加备注</el-dropdown-item>
                    <el-dropdown-item command="invite">邀请面试</el-dropdown-item>
                    <el-dropdown-item command="remove" divided>移出人才库</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
          </el-table-column>
        </el-table>
      </div>
      
      <!-- 卡片视图 -->
      <div v-else class="talents-cards">
        <div v-for="talent in talentList" :key="talent.id" class="talent-card">
          <div class="talent-header">
            <div class="talent-avatar">
              <el-avatar :src="talent.avatar" size="large">{{ talent.candidateName.charAt(0) }}</el-avatar>
            </div>
            <div class="talent-info">
              <h3>{{ talent.candidateName }}</h3>
              <div class="talent-meta">
                <span>{{ talent.age }}岁</span>
                <span>{{ getEducationText(talent.education) }}</span>
                <span>{{ talent.workExperience }}</span>
                <span>{{ talent.location }}</span>
              </div>
              <div class="talent-salary">期望薪资：{{ talent.expectedSalary }}</div>
            </div>
            <div class="talent-time">
              收藏于<br>{{ talent.collectedTime }}
            </div>
          </div>
          
          <div class="talent-content">
            <div class="talent-summary">
              <p>{{ talent.personalSummary }}</p>
            </div>
            
            <div class="talent-skills" v-if="talent.skills">
              <div class="skills-title">技能：</div>
              <div class="skills-list">
                <el-tag 
                  v-for="skill in talent.skills.split(',')" 
                  :key="skill" 
                  size="small" 
                  class="skill-tag"
                >
                  {{ skill.trim() }}
                </el-tag>
              </div>
            </div>
            
            <div class="talent-tags" v-if="talent.tags && talent.tags.length">
              <div class="tags-title">标签：</div>
              <div class="tags-list">
                <el-tag
                  v-for="tag in talent.tags"
                  :key="tag.id"
                  :type="tag.color"
                  size="small"
                  class="tag-item"
                >
                  {{ tag.name }}
                </el-tag>
              </div>
            </div>
          </div>
          
          <div class="talent-actions">
            <el-button size="small" @click="viewTalent(talent)">查看详情</el-button>
            <el-button size="small" type="primary" @click="contactTalent(talent)">联系人才</el-button>
            <el-dropdown @command="(command) => handleTalentAction(command, talent)">
              <el-button size="small">
                更多
                <el-icon><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="addTag">添加标签</el-dropdown-item>
                  <el-dropdown-item command="addNote">添加备注</el-dropdown-item>
                  <el-dropdown-item command="invite">邀请面试</el-dropdown-item>
                  <el-dropdown-item command="remove" divided>移出人才库</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
        
        <el-empty v-if="talentList.length === 0" description="暂无人才数据" />
      </div>
      
      <!-- 分页 -->
      <div class="pagination-container" v-if="pagination.total > 0">
        <el-pagination
          :current-page="pagination.current"
          :page-size="pagination.size"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 人才详情对话框 -->
    <el-dialog v-model="showTalentDetail" title="人才详情" width="80%" top="5vh">
      <div class="talent-detail" v-if="currentTalent">
        <div class="detail-header">
          <div class="talent-basic">
            <el-avatar :src="currentTalent.avatar" size="large">
              {{ currentTalent.candidateName.charAt(0) }}
            </el-avatar>
            <div class="basic-info">
              <h2>{{ currentTalent.candidateName }}</h2>
              <div class="basic-meta">
                <span>{{ currentTalent.age }}岁</span>
                <span>{{ getEducationText(currentTalent.education) }}</span>
                <span>{{ currentTalent.workExperience }}</span>
                <span>{{ currentTalent.location }}</span>
              </div>
            </div>
          </div>
          <div class="talent-contact">
            <p><strong>联系电话：</strong>{{ currentTalent.phone }}</p>
            <p><strong>邮箱：</strong>{{ currentTalent.email }}</p>
            <p><strong>期望薪资：</strong>{{ currentTalent.expectedSalary }}</p>
          </div>
        </div>
        
        <div class="detail-content">
          <div class="detail-section">
            <h3>个人简介</h3>
            <p>{{ currentTalent.personalSummary }}</p>
          </div>
          
          <div class="detail-section" v-if="currentTalent.skills">
            <h3>技能标签</h3>
            <div class="skills-list">
              <el-tag 
                v-for="skill in currentTalent.skills.split(',')" 
                :key="skill" 
                class="skill-tag"
              >
                {{ skill.trim() }}
              </el-tag>
            </div>
          </div>
          
          <div class="detail-section" v-if="currentTalent.tags && currentTalent.tags.length">
            <h3>人才标签</h3>
            <div class="tags-list">
              <el-tag
                v-for="tag in currentTalent.tags"
                :key="tag.id"
                :type="tag.color"
                class="tag-item"
              >
                {{ tag.name }}
              </el-tag>
            </div>
          </div>
          
          <div class="detail-section" v-if="currentTalent.notes">
            <h3>备注信息</h3>
            <p>{{ currentTalent.notes }}</p>
          </div>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="showTalentDetail = false">关闭</el-button>
        <el-button type="primary" @click="contactTalent(currentTalent)">联系人才</el-button>
      </template>
    </el-dialog>
    
    <!-- 添加标签对话框 -->
    <el-dialog v-model="showAddTagDialog" title="添加标签" width="400px">
      <div class="add-tag-content">
        <p>为 <strong>{{ currentTalent && currentTalent.candidateName }}</strong> 添加标签：</p>
        <el-select v-model="selectedTags" multiple placeholder="请选择标签" style="width: 100%">
          <el-option 
            v-for="tag in tagOptions" 
            :key="tag.id" 
            :label="tag.name" 
            :value="tag.id"
          />
        </el-select>
      </div>
      
      <template #footer>
        <el-button @click="showAddTagDialog = false">取消</el-button>
        <el-button type="primary" @click="handleAddTags">确定</el-button>
      </template>
    </el-dialog>
    
    <!-- 添加备注对话框 -->
    <el-dialog v-model="showAddNoteDialog" title="添加备注" width="500px">
      <div class="add-note-content">
        <p>为 <strong>{{ currentTalent && currentTalent.candidateName }}</strong> 添加备注：</p>
        <el-input 
          v-model="talentNote" 
          type="textarea" 
          :rows="4" 
          placeholder="请输入备注信息"
        />
      </div>
      
      <template #footer>
        <el-button @click="showAddNoteDialog = false">取消</el-button>
        <el-button type="primary" @click="handleAddNote">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, nextTick, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Upload, Download, Search, Refresh, Plus, ArrowDown } from '@element-plus/icons-vue'
import * as companyApi from '@/api/company'
import type { TalentInfo, TalentTag } from '@/types'

// 筛选表单
const filterForm = reactive({
  keyword: '',
  tags: [] as number[],
  education: undefined as number | undefined,
  experience: '',
  dateRange: [] as string[]
})

// 人才列表
const talentList = ref<TalentInfo[]>([])
const tagOptions = ref<TalentTag[]>([])

// 分页
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 视图模式
const viewMode = ref('card')
const sortBy = ref('time')

// 标签管理
const showTagManager = ref(false)
const showTagInput = ref(false)
const newTagName = ref('')
const tagInputRef = ref()

// 对话框状态
const showTalentDetail = ref(false)
const showAddTagDialog = ref(false)
const showAddNoteDialog = ref(false)
const currentTalent = ref<TalentInfo | null>(null)

// 添加标签和备注
const selectedTags = ref<number[]>([])
const talentNote = ref('')

// 获取学历文本
const getEducationText = (level: number) => {
  const map: Record<number, string> = {
    1: '专科',
    2: '本科',
    3: '硕士',
    4: '博士'
  }
  return map[level] || '未知'
}

// 搜索处理
const handleSearch = () => {
  pagination.current = 1
  loadTalentList()
}

// 重置搜索
const handleReset = () => {
  Object.assign(filterForm, {
    keyword: '',
    tags: [],
    education: undefined,
    experience: '',
    dateRange: []
  })
  handleSearch()
}

// 排序处理
const handleSort = () => {
  loadTalentList()
}

// 分页处理
const handleSizeChange = (size: number) => {
  pagination.size = size
  loadTalentList()
}

const handleCurrentChange = (current: number) => {
  pagination.current = current
  loadTalentList()
}

// 显示新建标签输入框
const showNewTag = () => {
  showTagInput.value = true
  nextTick(() => {
    tagInputRef.value?.focus()
  })
}

// 添加标签
const addTag = async () => {
  if (!newTagName.value.trim()) {
    showTagInput.value = false
    return
  }
  
  try {
    const newTag = await companyApi.createTalentTag({
      name: newTagName.value.trim(),
      color: 'primary'
    })
    
    tagOptions.value.push(newTag)
    newTagName.value = ''
    showTagInput.value = false
    ElMessage.success('标签创建成功')
  } catch (error) {
    console.error('创建标签失败:', error)
  }
}

// 删除标签
const deleteTag = async (tag: TalentTag) => {
  try {
    await ElMessageBox.confirm(`确定要删除标签"${tag.name}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await companyApi.deleteTalentTag(tag.id)
    
    const index = tagOptions.value.findIndex(item => item.id === tag.id)
    if (index > -1) {
      tagOptions.value.splice(index, 1)
    }
    
    ElMessage.success('标签删除成功')
    loadTalentList()
  } catch (error) {
    console.error('删除标签失败:', error)
  }
}

// 查看人才详情
const viewTalent = (talent: TalentInfo) => {
  currentTalent.value = talent
  showTalentDetail.value = true
}

// 联系人才
const contactTalent = (talent: TalentInfo) => {
  ElMessage.info(`联系 ${talent.candidateName}：${talent.phone}`)
}

// 处理人才操作
const handleTalentAction = (command: string, talent: TalentInfo) => {
  currentTalent.value = talent
  
  switch (command) {
    case 'addTag':
      selectedTags.value = talent.tags?.map(tag => tag.id) || []
      showAddTagDialog.value = true
      break
    case 'addNote':
      talentNote.value = talent.notes || ''
      showAddNoteDialog.value = true
      break
    case 'invite':
      ElMessage.info('面试邀请功能开发中')
      break
    case 'remove':
      removeTalent(talent)
      break
  }
}

// 添加标签
const handleAddTags = async () => {
  if (!currentTalent.value) return
  
  try {
    await companyApi.updateTalentTags(currentTalent.value.id!, selectedTags.value)
    
    // 更新本地数据
    currentTalent.value.tags = tagOptions.value.filter(tag => selectedTags.value.includes(tag.id))
    
    ElMessage.success('标签添加成功')
    showAddTagDialog.value = false
    loadTalentList()
  } catch (error) {
    console.error('添加标签失败:', error)
  }
}

// 添加备注
const handleAddNote = async () => {
  if (!currentTalent.value) return
  
  try {
    await companyApi.updateTalentNote(currentTalent.value.id!, talentNote.value)
    
    // 更新本地数据
    currentTalent.value.notes = talentNote.value
    
    ElMessage.success('备注添加成功')
    showAddNoteDialog.value = false
  } catch (error) {
    console.error('添加备注失败:', error)
  }
}

// 移出人才库
const removeTalent = async (talent: TalentInfo) => {
  try {
    await ElMessageBox.confirm(`确定要将"${talent.candidateName}"移出人才库吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await companyApi.removeFromTalentPool(talent.id!)
    
    // 更新本地数据
    const index = talentList.value.findIndex(item => item.id === talent.id)
    if (index > -1) {
      talentList.value.splice(index, 1)
      pagination.total--
    }
    
    ElMessage.success('已移出人才库')
  } catch (error) {
    console.error('移出失败:', error)
  }
}

// 导入人才
const importTalents = () => {
  ElMessage.info('导入人才功能开发中')
}

// 导出人才
const exportTalents = () => {
  ElMessage.info('导出人才功能开发中')
}

// 加载人才列表
const loadTalentList = async () => {
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      sortBy: sortBy.value,
      ...filterForm
    }
    
    const response = await companyApi.getTalentPool(params)
    talentList.value = response.records
    pagination.total = response.total
  } catch (error) {
    console.error('加载人才列表失败:', error)
    ElMessage.error('加载人才列表失败')
  }
}

// 加载标签选项
const loadTagOptions = async () => {
  try {
    tagOptions.value = await companyApi.getTalentTags()
  } catch (error) {
    console.error('加载标签选项失败:', error)
  }
}

onMounted(() => {
  loadTalentList()
  loadTagOptions()
})
</script>

<style lang="scss" scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-bottom: 24px;
  
  .header-left {
    h2 {
      margin: 0 0 8px 0;
      font-size: 24px;
      color: #333;
    }
    
    p {
      margin: 0;
      color: #666;
      font-size: 14px;
    }
  }
  
  .header-right {
    display: flex;
    gap: 12px;
  }
}

.filter-card {
  margin-bottom: 20px;
  
  .filter-form {
    margin-bottom: 0;
  }
}

.tags-card {
  margin-bottom: 20px;
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .tags-content {
    padding-top: 16px;
    
    .tags-list {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
      
      .tag-item {
        margin: 0;
      }
    }
  }
}

.talents-card {
  .talents-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    padding-bottom: 16px;
    border-bottom: 1px solid #ebeef5;
    
    .result-count {
      font-size: 14px;
      color: #666;
    }
    
    .header-right {
      display: flex;
      align-items: center;
    }
  }
  
  .talents-list {
    .candidate-name {
      display: flex;
      align-items: center;
      gap: 8px;
    }
    
    .talent-tags {
      display: flex;
      flex-wrap: wrap;
      gap: 4px;
      
      .tag-item {
        margin: 0;
      }
    }
  }
  
  .talents-cards {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
    gap: 20px;
    
    .talent-card {
      border: 1px solid #ebeef5;
      border-radius: 8px;
      padding: 20px;
      transition: all 0.3s;
      
      &:hover {
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
      }
      
      .talent-header {
        display: flex;
        margin-bottom: 16px;
        
        .talent-avatar {
          margin-right: 16px;
        }
        
        .talent-info {
          flex: 1;
          
          h3 {
            margin: 0 0 8px 0;
            font-size: 16px;
            color: #333;
          }
          
          .talent-meta {
            display: flex;
            gap: 12px;
            font-size: 14px;
            color: #666;
            margin-bottom: 8px;
          }
          
          .talent-salary {
            font-size: 14px;
            color: #f56c6c;
            font-weight: 500;
          }
        }
        
        .talent-time {
          font-size: 12px;
          color: #999;
          text-align: right;
          white-space: nowrap;
        }
      }
      
      .talent-content {
        margin-bottom: 16px;
        
        .talent-summary {
          margin-bottom: 12px;
          
          p {
            margin: 0;
            font-size: 14px;
            color: #666;
            line-height: 1.5;
            overflow: hidden;
            text-overflow: ellipsis;
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
          }
        }
        
        .talent-skills,
        .talent-tags {
          display: flex;
          align-items: center;
          margin-bottom: 8px;
          
          .skills-title,
          .tags-title {
            font-size: 14px;
            color: #666;
            margin-right: 8px;
            white-space: nowrap;
          }
          
          .skills-list,
          .tags-list {
            display: flex;
            flex-wrap: wrap;
            gap: 6px;
          }
          
          .skill-tag {
            background: #f0f9ff;
            border-color: #67c23a;
            color: #67c23a;
          }
          
          .tag-item {
            margin: 0;
          }
        }
      }
      
      .talent-actions {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding-top: 16px;
        border-top: 1px solid #ebeef5;
        
        .el-button + .el-button {
          margin-left: 8px;
        }
      }
    }
  }
}

.talent-detail {
  .detail-header {
    display: flex;
    justify-content: space-between;
    margin-bottom: 24px;
    padding-bottom: 16px;
    border-bottom: 1px solid #ebeef5;
    
    .talent-basic {
      display: flex;
      align-items: center;
      
      .basic-info {
        margin-left: 16px;
        
        h2 {
          margin: 0 0 8px 0;
          color: #333;
        }
        
        .basic-meta {
          display: flex;
          gap: 16px;
          font-size: 14px;
          color: #666;
        }
      }
    }
    
    .talent-contact {
      text-align: right;
      
      p {
        margin: 4px 0;
        font-size: 14px;
        color: #666;
      }
    }
  }
  
  .detail-content {
    .detail-section {
      margin: 24px 0;
      
      h3 {
        margin: 0 0 12px 0;
        color: #333;
        font-size: 16px;
      }
      
      p {
        line-height: 1.6;
        color: #666;
      }
      
      .skills-list,
      .tags-list {
        display: flex;
        flex-wrap: wrap;
        gap: 8px;
        
        .skill-tag,
        .tag-item {
          margin: 0;
        }
      }
    }
  }
}

.pagination-container {
  text-align: center;
  margin-top: 32px;
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .filter-form {
    .el-form-item {
      margin-bottom: 16px;
    }
  }
  
  .talents-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .talents-cards {
    grid-template-columns: 1fr;
  }
  
  .talent-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .talent-meta {
    flex-wrap: wrap;
    gap: 8px !important;
  }
  
  .detail-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
}
</style>
