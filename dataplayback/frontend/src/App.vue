<template>
  <div id="app">
    <!-- <router-view/> -->
      <el-row>
          <el-col :span="4" v-show="isShow">
              <el-button type="primary" @click="addTask">新建任务</el-button>
              <!-- 已创建任务列表 -->
              <el-table :data="tasks" style="width: 100%" :row-style="isRed">
                  <el-table-column prop="name" label="任务">
                      <template slot-scope="scope">
                          <!-- 如果是编辑模式，则显示输入框 -->
                          <div v-if="editingTaskId === scope.row.id">
                              <el-input
                                      v-model="scope.row.name"
                                      @blur="saveTaskName(scope.row)"
                                      @keyup.native.enter="saveTaskName(scope.row)"
                                      size="small"
                                      placeholder="修改任务名称"
                              ></el-input>
                          </div>
                          <!-- 否则显示任务名称 -->
                          <div v-else>
                              {{ scope.row.name }}
                              <el-button @click="editTaskName(scope.row)" type="text" size="small">编辑</el-button>
                          </div>
                      </template>
                  </el-table-column>
                  <el-table-column label="操作">
                      <template slot-scope="scope">
                          <el-button @click="viewTask(scope.row.id, scope.row)" type="primary" size="small">查看</el-button>
                          <el-button @click="cancelTask(scope.row.id)" type="danger" size="small">删除</el-button>
                      </template>
                  </el-table-column>
              </el-table>

          </el-col>
          <el-col :span="1">
              <el-button :icon="iconStr" @click="changeShow"/>
          </el-col>
          <el-col :span="19">
              <keep-alive>
                  <router-view ref="uploadComponent" :key="selectedTaskId" :taskId="selectedTaskId"></router-view> <!-- 这里会显示对应的任务详情 -->
              </keep-alive>
          </el-col>
      </el-row>
  </div>
</template>

<script>
export default {
    data() {
      return{
          tasks: [], // 存储所有任务的数组
          isShow: true,
          iconStr: 'el-icon-arrow-left',
          selectedTaskId: null,
          num: 1, // 用来维护任务名称
          selectedArrData: [],
          editingTaskId: null, // 用于标记当前正在编辑的任务ID
      }
    },
    mounted() {
        this.addTask()
    },
    methods: {
        addTask(){
            const taskId = Math.random().toString(36).substr(2, 9); // 随机生成任务 ID
            const taskName = `回放任务 ${this.num++}`; // 任务名称
            const newTask = { id: taskId, name: taskName };

            // 将新任务加入任务列表
            this.tasks.push(newTask);
            this.selectedTaskId = taskId;
            this.selectedArrData = [newTask]

            // 跳转到新任务的详情页面
            this.$router.push({ name: 'upload', params: { taskId } });
        },
        // 跳转到指定任务详情页面
        viewTask(taskId, row) {
            this.selectedTaskId = taskId
            this.$router.push({ name: 'upload', params: { taskId } });
            this.selectedArrData = [row]
        },
        // 取消任务
        async cancelTask(taskId){
            if (this.tasks.length <= 1) {
                this.$notify.error({
                    title: '错误',
                    message: '任务列表必须至少有一个任务！'
                })
                return;
            }

            // 调用子组件的方法去取消
            const uploadComponent = this.$refs.uploadComponent
            await uploadComponent.handledCancle()

            // 计算当前任务的索引
            const taskIndex = this.tasks.findIndex(task => task.id === taskId);
            // 从任务列表中移除该任务
            this.tasks = this.tasks.filter(task => task.id !== taskId);
            // 计算下一个要跳转的任务 ID
            const nextTaskIndex = (taskIndex === 0) ? this.tasks.length - 1 : taskIndex - 1;
            const nextTaskId = this.tasks[nextTaskIndex].id;
            // 跳转到下一个任务
            this.selectedTaskId = nextTaskId;
            this.$router.push({ name: 'upload', params: { taskId: nextTaskId } });

        },
        changeShow(){
            this.isShow = !this.isShow
            this.iconStr = this.isShow ? 'el-icon-arrow-left' : 'el-icon-arrow-right'
        },
        isRed({ row }) {
            const checkIdList = this.selectedArrData.map((item) => item.id);
            if (checkIdList.includes(row.id)) {
                return {
                    backgroundColor: "#C0C4CC",
                };
            }
        },

        // 编辑任务名称
        editTaskName(task) {
            this.editingTaskId = task.id;  // 设置当前编辑任务的ID
        },

        // 保存任务名称
        saveTaskName(task) {
            this.editingTaskId = null; // 取消编辑状态
            // 这里可以进一步进行任务名称的验证或者保存到数据库的操作
            console.log('任务名称已保存：', task.name);
            console.log(this.tasks)
        },
    }
}
</script>

<style>
#app {
  font-family: Avenir, Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  text-align: center;
  color: #2c3e50;
}

nav {
  padding: 30px;
}

nav a {
  font-weight: bold;
  color: #2c3e50;
}

nav a.router-link-exact-active {
  color: #42b983;
}
</style>
