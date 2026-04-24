<template>
  <div class="bookings-container">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="联系人">
          <el-input v-model="searchForm.contactName" placeholder="请输入联系人" clearable />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="searchForm.contactPhone" placeholder="请输入电话" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="待确认" :value="1" />
            <el-option label="已确认" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已取消" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>预约列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增预约
          </el-button>
        </div>
      </template>
      
      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="contactName" label="联系人" width="100" />
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
        <el-table-column prop="scriptName" label="剧本名称" min-width="150" />
        <el-table-column prop="sessionTime" label="场次时间" width="180" />
        <el-table-column prop="playerCount" label="人数" width="80" />
        <el-table-column prop="deposit" label="定金" width="100">
          <template #default="{ row }">
            ¥{{ row.deposit }}
          </template>
        </el-table-column>
        <el-table-column prop="memberName" label="会员" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button 
              v-if="row.status === 1" 
              type="success" 
              link 
              @click="handleConfirm(row)"
            >确认</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchData"
        @current-change="fetchData"
      />
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="场次" prop="sessionId">
          <el-select v-model="form.sessionId" placeholder="请选择场次" style="width: 100%">
            <el-option 
              v-for="session in sessionList" 
              :key="session.id" 
              :label="`${session.scriptName} - ${session.date} ${session.startTime}`" 
              :value="session.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="会员">
          <el-select 
            v-model="form.memberId" 
            placeholder="请选择会员（可选）" 
            clearable 
            style="width: 100%"
            filterable
          >
            <el-option 
              v-for="member in memberList" 
              :key="member.id" 
              :label="`${member.name} (${member.phone})`" 
              :value="member.id" 
            />
          </el-select>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactName">
              <el-input v-model="form.contactName" placeholder="请输入联系人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="form.contactPhone" placeholder="请输入电话" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="人数" prop="playerCount">
              <el-input-number v-model="form.playerCount" :min="1" :max="12" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="定金" prop="deposit">
              <el-input-number v-model="form.deposit" :min="0" :precision="0" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="form.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">待确认</el-radio>
            <el-radio :value="2">已确认</el-radio>
            <el-radio :value="3">已完成</el-radio>
            <el-radio :value="4">已取消</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  getBookingList, 
  createBooking, 
  updateBooking, 
  deleteBooking,
  updateBookingStatus
} from '@/api/booking'
import { getSessionList } from '@/api/session'
import { getMemberList } from '@/api/member'

const route = useRoute()
const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const sessionList = ref([])
const memberList = ref([])

const searchForm = reactive({
  contactName: '',
  contactPhone: '',
  status: null
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref([])

const form = reactive({
  id: null,
  sessionId: null,
  memberId: null,
  contactName: '',
  contactPhone: '',
  playerCount: 6,
  deposit: 100,
  remark: '',
  status: 1
})

const rules = {
  sessionId: [{ required: true, message: '请选择场次', trigger: 'change' }],
  contactName: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  contactPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
}

const formRef = ref(null)

const dialogTitle = computed(() => isEdit.value ? '编辑预约' : '新增预约')

const getStatusType = (status) => {
  const map = { 1: 'warning', 2: 'primary', 3: 'success', 4: 'danger' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { 1: '待确认', 2: '已确认', 3: '已完成', 4: '已取消' }
  return map[status] || '未知'
}

const fetchSessionList = async () => {
  try {
    const res = await getSessionList({ pageNum: 1, pageSize: 100, status: 1 })
    sessionList.value = res.data.records || []
  } catch (error) {
    console.error('获取场次列表失败:', error)
  }
}

const fetchMemberList = async () => {
  try {
    const res = await getMemberList({ pageNum: 1, pageSize: 100, status: 1 })
    memberList.value = res.data.records || []
  } catch (error) {
    console.error('获取会员列表失败:', error)
  }
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getBookingList({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      ...searchForm
    })
    tableData.value = res.data.records || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error('获取预约列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

const handleReset = () => {
  searchForm.contactName = ''
  searchForm.contactPhone = ''
  searchForm.status = null
  pagination.pageNum = 1
  fetchData()
}

const resetForm = () => {
  form.id = null
  form.sessionId = route.query.sessionId ? parseInt(route.query.sessionId) : null
  form.memberId = null
  form.contactName = ''
  form.contactPhone = ''
  form.playerCount = 6
  form.deposit = 100
  form.remark = ''
  form.status = 1
}

const handleAdd = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  form.id = row.id
  form.sessionId = row.sessionId
  form.memberId = row.memberId
  form.contactName = row.contactName
  form.contactPhone = row.contactPhone
  form.playerCount = row.playerCount
  form.deposit = row.deposit
  form.remark = row.remark
  form.status = row.status
  dialogVisible.value = true
}

const handleConfirm = async (row) => {
  try {
    await ElMessageBox.confirm('确定要确认该预约吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await updateBookingStatus(row.id, 2)
    ElMessage.success('确认成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该预约吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteBooking(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        if (isEdit.value) {
          await updateBooking(form.id, form)
          ElMessage.success('更新成功')
        } else {
          await createBooking(form)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        fetchData()
      } catch (error) {
        console.error('提交失败:', error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

onMounted(() => {
  fetchSessionList()
  fetchMemberList()
  fetchData()
})
</script>

<style scoped>
.bookings-container {
  padding: 0;
}

.search-card {
  margin-bottom: 20px;
}

.table-card {
  border-radius: 8px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
