<template>
  <div class="orders-container">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="订单号">
          <el-input v-model="searchForm.orderNo" placeholder="请输入订单号" clearable />
        </el-form-item>
        <el-form-item label="剧本名称">
          <el-input v-model="searchForm.scriptName" placeholder="请输入剧本名称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="待支付" :value="1" />
            <el-option label="已支付" :value="2" />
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
          <span>订单列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增订单
          </el-button>
        </div>
      </template>
      
      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="orderNo" label="订单号" min-width="180" />
        <el-table-column prop="memberName" label="会员" width="100" />
        <el-table-column prop="scriptName" label="剧本名称" min-width="150" />
        <el-table-column prop="sessionTime" label="场次时间" width="180" />
        <el-table-column prop="room" label="房间" width="100" />
        <el-table-column prop="playerCount" label="人数" width="80" />
        <el-table-column prop="totalAmount" label="总价" width="100">
          <template #default="{ row }">
            ¥{{ row.totalAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="discountAmount" label="优惠" width="100">
          <template #default="{ row }">
            <span class="discount-text">-¥{{ row.discountAmount || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="actualAmount" label="实付" width="100">
          <template #default="{ row }">
            <span class="actual-text">¥{{ row.actualAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="paymentMethod" label="支付方式" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">详情</el-button>
            <el-button 
              v-if="row.status === 1" 
              type="success" 
              link 
              @click="handlePay(row)"
            >支付</el-button>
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
        <el-form-item label="预约" prop="bookingId">
          <el-select v-model="form.bookingId" placeholder="请选择预约（可选）" clearable style="width: 100%">
            <el-option 
              v-for="booking in bookingList" 
              :key="booking.id" 
              :label="`${booking.contactName} - ${booking.scriptName}`" 
              :value="booking.id" 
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
        <el-form-item label="剧本名称" prop="scriptName">
          <el-input v-model="form.scriptName" placeholder="请输入剧本名称" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="场次时间" prop="sessionTime">
              <el-input v-model="form.sessionTime" placeholder="如：2024-01-01 14:00" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="房间" prop="room">
              <el-input v-model="form.room" placeholder="请输入房间" />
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
            <el-form-item label="总价" prop="totalAmount">
              <el-input-number v-model="form.totalAmount" :min="0" :precision="0" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="优惠金额" prop="discountAmount">
              <el-input-number v-model="form.discountAmount" :min="0" :precision="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="实付金额" prop="actualAmount">
              <el-input-number v-model="form.actualAmount" :min="0" :precision="0" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="支付方式" prop="paymentMethod">
          <el-select v-model="form.paymentMethod" placeholder="请选择支付方式" style="width: 100%">
            <el-option label="现金" value="现金" />
            <el-option label="微信" value="微信" />
            <el-option label="支付宝" value="支付宝" />
            <el-option label="会员余额" value="会员余额" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">待支付</el-radio>
            <el-radio :value="2">已支付</el-radio>
            <el-radio :value="3">已完成</el-radio>
            <el-radio :value="4">已取消</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="form.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="detailDialogVisible"
      title="订单详情"
      width="500px"
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item label="订单号">{{ currentOrder?.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="会员">{{ currentOrder?.memberName || '散客' }}</el-descriptions-item>
        <el-descriptions-item label="剧本名称">{{ currentOrder?.scriptName }}</el-descriptions-item>
        <el-descriptions-item label="场次时间">{{ currentOrder?.sessionTime }}</el-descriptions-item>
        <el-descriptions-item label="房间">{{ currentOrder?.room }}</el-descriptions-item>
        <el-descriptions-item label="人数">{{ currentOrder?.playerCount }}人</el-descriptions-item>
        <el-descriptions-item label="总价">¥{{ currentOrder?.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="优惠">-¥{{ currentOrder?.discountAmount || 0 }}</el-descriptions-item>
        <el-descriptions-item label="实付金额">
          <span style="color: #10b981; font-weight: 600;">¥{{ currentOrder?.actualAmount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="支付方式">{{ currentOrder?.paymentMethod }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentOrder?.status)" size="small">
            {{ getStatusText(currentOrder?.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDate(currentOrder?.createTime) }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  getOrderList, 
  createOrder, 
  updateOrder, 
  deleteOrder,
  updateOrderStatus
} from '@/api/order'
import { getBookingList } from '@/api/booking'
import { getMemberList } from '@/api/member'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const detailDialogVisible = ref(false)
const isEdit = ref(false)
const bookingList = ref([])
const memberList = ref([])
const currentOrder = ref(null)

const searchForm = reactive({
  orderNo: '',
  scriptName: '',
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
  bookingId: null,
  memberId: null,
  scriptName: '',
  sessionTime: '',
  room: '',
  playerCount: 6,
  totalAmount: 528,
  discountAmount: 0,
  actualAmount: 528,
  paymentMethod: '',
  status: 1,
  remark: ''
})

const rules = {
  scriptName: [{ required: true, message: '请输入剧本名称', trigger: 'blur' }],
  totalAmount: [{ required: true, message: '请输入总价', trigger: 'blur' }]
}

const formRef = ref(null)

const dialogTitle = computed(() => isEdit.value ? '编辑订单' : '新增订单')

const getStatusType = (status) => {
  const map = { 1: 'warning', 2: 'success', 3: 'primary', 4: 'danger' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { 1: '待支付', 2: '已支付', 3: '已完成', 4: '已取消' }
  return map[status] || '未知'
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString('zh-CN')
}

const fetchBookingList = async () => {
  try {
    const res = await getBookingList({ pageNum: 1, pageSize: 100, status: 2 })
    bookingList.value = res.data.records || []
  } catch (error) {
    console.error('获取预约列表失败:', error)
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
    const res = await getOrderList({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      ...searchForm
    })
    tableData.value = res.data.records || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error('获取订单列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

const handleReset = () => {
  searchForm.orderNo = ''
  searchForm.scriptName = ''
  searchForm.status = null
  pagination.pageNum = 1
  fetchData()
}

const resetForm = () => {
  form.id = null
  form.bookingId = null
  form.memberId = null
  form.scriptName = ''
  form.sessionTime = ''
  form.room = ''
  form.playerCount = 6
  form.totalAmount = 528
  form.discountAmount = 0
  form.actualAmount = 528
  form.paymentMethod = ''
  form.status = 1
  form.remark = ''
}

const handleAdd = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const handleView = (row) => {
  currentOrder.value = row
  detailDialogVisible.value = true
}

const handlePay = async (row) => {
  try {
    await ElMessageBox.confirm('确定要完成支付吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await updateOrderStatus(row.id, 2)
    ElMessage.success('支付成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteOrder(row.id)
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
          await updateOrder(form.id, form)
          ElMessage.success('更新成功')
        } else {
          await createOrder(form)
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
  fetchBookingList()
  fetchMemberList()
  fetchData()
})
</script>

<style scoped>
.orders-container {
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

.discount-text {
  color: #f59e0b;
  font-weight: 500;
}

.actual-text {
  color: #10b981;
  font-weight: 600;
}
</style>
