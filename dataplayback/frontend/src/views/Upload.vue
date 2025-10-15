<template>
    <div class="container">
        <div class="left">
            <el-form label-width="150px" class="form-left">
                <el-form-item label="获取时间戳方式">
                    <el-radio-group v-model="form.data.getTimeStamp">
                        <el-radio :label="0" border>自动获取时间戳列</el-radio>
                        <el-radio :label="1" border>手动指定时间戳列</el-radio>
                    </el-radio-group>
                </el-form-item>
                <el-form-item label="请输入时间戳所在列">
                    <el-input v-model="form.data.timeStampCol" :disabled="this.form.data.getTimeStamp === 0"/>
                </el-form-item>
                <el-form-item label="时间戳格式">
                    <el-input v-model="form.data.format" />
                </el-form-item>
                <el-form-item label="待回放的数据列">
                    <el-input v-model="form.data.column" placeholder="选择的列号，以逗号分隔（默认发送全部数据列）" />
                </el-form-item>
                <el-form-item label="待回放的文件" class="uploadLabel">
                    <!-- 进度条 -->
                    <el-progress v-if="isShowPercentage" :percentage="percentage" />
                    <el-upload ref="upload" class="upload" drag action="#" :file-list="fileList" :show-file-list="true" :auto-upload="false" :on-change="handleChange" :on-remove="handleRemove">
                        <i class="el-icon-upload" />
                        <div class="el-upload__text">
                            将文件拖到此处，或<em>点击上传</em>
                        </div>
                    </el-upload>
                </el-form-item>
                <el-form-item label="回放方式">
                    <el-radio-group v-model="form.data.method">
                        <el-radio :label="0" size="large" border>以时间戳回放</el-radio>
                        <el-radio :label="1" size="large" border>以记录条数回放</el-radio>
                    </el-radio-group>
                </el-form-item>
                <div v-if="form.data.method == 0">
                    <el-form-item label="起始时间">
                        <el-date-picker v-model="form.data.startTime" type="datetime" format="yyyy-MM-dd HH:mm:ss" value-format="yyyy-MM-dd HH:mm:ss"/>
                    </el-form-item>
                    <el-form-item label="结束时间">
                        <el-date-picker v-model="form.data.endTime" type="datetime" format="yyyy-MM-dd HH:mm:ss" value-format="yyyy-MM-dd HH:mm:ss"/>
                    </el-form-item>
                    <el-form-item label="回放速率">
                        <el-input v-model="form.data.speed" />
                    </el-form-item>
                    <el-form-item label="是否包含第一行">
                        <el-radio-group v-model="form.data.firstRow">
                            <el-radio-button :label="0" style="margin-right: 20px">包含</el-radio-button>
                            <el-radio-button :label="1"  >不包含</el-radio-button>
                        </el-radio-group>
                    </el-form-item>
                </div>
                <div v-if="form.data.method == 1">
                    <el-form-item label="起始行">
                        <el-input v-model="form.data.startRow" />
                    </el-form-item>
                    <el-form-item label="终止行">
                        <el-input v-model="form.data.endRow" />
                    </el-form-item>
                    <el-form-item label="回放间隔">
                        <el-input v-model="form.data.interval" />
                    </el-form-item>
                    <el-form-item label="回放行数">
                        <el-input-number v-model="form.data.batch" />
                    </el-form-item>
                </div>
            </el-form>
        </div>
        <div class="right">
            <el-form class="form-right">
                <el-form-item label="目标端口类型">
                    <el-radio-group v-model="form.destination.type">
                        <el-radio :label="0" size="large" border>Netty</el-radio>
                        <el-radio :label="1" size="large" border>Kafka</el-radio>
                    </el-radio-group>
                </el-form-item>
                <el-form-item label="地址">
                    <el-input v-model="form.destination.address" />
                </el-form-item>
                <el-form-item label="端口">
                    <el-input v-model="form.destination.port" />
                </el-form-item>
                <el-form-item label="Topic">
                    <el-input v-model="form.destination.topic" />
                </el-form-item>
            </el-form>
            <div class="btnDiv">
                <el-button type="primary" @click="handleSubmit" :disabled="!btnStat" :loading="!btnStat">{{btnStat ? '开始发送' : '回放中...'}}</el-button>
                <el-button @click="handledReset" v-if="btnStat">重置</el-button>
                 <el-button type="danger" @click="ws" v-if="retryConnection">重新连接WebSocket</el-button>
                <el-button
                    :type="isPaused ? 'warning' : 'success'"
                    @click="handledPause"
                    v-if="!btnStat"
                >{{ isPaused ? '暂停' : '继续' }}
                </el-button>
                <el-button type="danger" @click="handledCancle" v-if="!btnStat">取消</el-button>
            </div>
            <hr style="margin: 20px">
            <textarea
                id="logArea"
                v-model="logs"
                disabled
                ref="logArea"
                class="log-area"
            ></textarea>
        </div>
    </div>
</template>

<script>
import {w3cwebsocket} from "websocket";
export default {
    name: "Upload",
    props: ['taskId'],
    data() {
        return {
            url: {
                upload: '/file/uploads', // 上传文件的接口
                submit: '/dataPlayBack/start', // 数据回放接口
                changeState: '/dataPlayBack/changeState', // 暂停 继续 取消 接口
                getState: '/dataPlayBack/getStatus', // 打开页面是获取数据
            },
            form: {
                data: {
                    getTimeStamp: 1, // 0: 自动获取时间戳列 1: 手动指定时间戳列
                    timeStampCol: 1, // 时间戳所在列
                    format: 'yyyy-MM-dd HH:mm:ss', // 时间戳格式
                    column: '', // 待回放的数据列
                    method: 0, // 0: 以时间戳回放 1: 以记录条数回放
                    file: '', // 待回放的文件

                    startTime: '', // 起始时间
                    endTime: '', // 终止时间
                    speed: 1, // 回放速率
                    firstRow: 1, // 是否从第一行开始回放 0: 是 1: 否

                    startRow: 2, // 起始行
                    endRow: 10, // 终止行
                    interval: 0.1, //回放间隔
                    batch: 1, // 每次发送的行数
                },
                destination: {
                    type: 1, // 0: Netty 1: Kafka 目标端口类型
                    address: '10.61.2.113', // 目标主机
                    port: 9092, // 目标端口
                    topic: 'electron', // 目标主题
                }
            },
            logs: [], // 展示后端返回的信息
            btnStat: true, // 按钮状态 ture表示开始回放 并且有重置按钮  false表示回放中 并且有暂停 取消
            isPaused: true, // 是否暂停 暂停 继续
            fileList: [],
            percentage: 0,
            isShowPercentage: false,
            retryConnection: false,
        }
    },
    created() {
       this.ws()
    },
    mounted() {
        // 初始时自动滚动到底部
        this.scrollToBottom();
    },
    watch: {
        // 监视 logs 的变化，每次更新时自动滚动到 textarea 底部
        logs() {
            this.scrollToBottom();
        },
    },
    methods: {
        scrollToBottom() {
            const textarea = this.$refs.logArea;
            if (textarea) {
                textarea.scrollTop = textarea.scrollHeight;
            }
        },
        ws() {
            const taskId = this.$route.params.taskId;  // 从路由获取任务 ID
            // let ws = new WebSocket(`ws://10.61.2.113:19000/log/${taskId}`);  // 使用标准的 WebSocket
            let ws = new WebSocket(`ws://127.0.0.1:19000/log/${taskId}`);  // 使用标准的 WebSocket
            ws.onopen = (event) => {
                console.log('WebSocket连接已建立');
                this.retryConnection = false;  // 更新 retryConnection
            };

            ws.onmessage = (event) => {
                if (!event.data.includes(this.taskId)){
                    // 如果data中不包含taskId，说明当前data不是当前任务的
                    return;
                }
                const data = event.data;
                let commaIndex = data.indexOf(",");  // 找到第一个逗号的位置
                if (commaIndex !== -1) {  // 确保找到逗号
                    this.logs += data.slice(commaIndex + 1) + "\n";  // 从逗号开始到末尾的子串
                }
                // this.logs += data + "\n";
                if (data.includes("数据回放成功")) {
                    this.btnStat = true;
                    this.isPaused = true;
                }
                if (data.includes("error")) {
                    this.btnStat = true;
                    this.isPaused = true;
                }

                if (data.includes("开始") || data.includes("继续")){
                    // 正在运行 btnStat为false，isPaused为true
                    this.btnStat = false;
                    this.isPaused = true;
                }
                if (data.includes("暂停")){
                    // 暂停 btnStat为false，isPaused为false
                    this.btnStat = false;
                    this.isPaused = false;
                }
                if (data.includes("取消")){
                    // 停止 btnStat为true，isPaused为true
                    this.btnStat = true;
                    this.isPaused = true;
                }
            };

            ws.onclose = (event) => {
                console.log('WebSocket连接已关闭');
                alert('WebSocket连接已关闭，请重新尝试');
                this.retryConnection = true;  // 更新 retryConnection
            };

            ws.onerror = (event) => {
                console.log('WebSocket连接发生错误');
                alert('WebSocket连接发生错误，请重新尝试');
                this.retryConnection = true;  // 更新 retryConnection
            };
        },
        handleSubmit() {
            if (this.validateForm()) {
                // 如果验证通过，可以执行提交操作
                this.submit();
            }
        },
        submit() {
            this.btnStat = false
            var params = this.getParams();
            this.logs = []
            this.$axios(this.url.submit, {
                method: 'POST',
                data: params
            }).then(res => {
            }).catch(err => {
                this.btnStat = true
                this.$notify.error({
                    title: '错误',
                    message: '回放失败！',
                });
            })
        },
        // 暂停 继续
        handledPause(){
            const state = this.isPaused ? 'pause' : 'resume'
            this.isPaused = !this.isPaused
            this.$axios.get(this.url.changeState + '/' + this.taskId + '/' + state).then(res => {
            })
        },
        // 取消
        handledCancle() {
            this.btnStat = true
            this.isPaused = true
            this.$axios.get(this.url.changeState + '/' + this.taskId + '/stop').then(res => {
            })
        },
        // 重置表单
        handledReset(){
            this.form = {
                data: {
                    getTimeStamp: 1, // 0: 自动获取时间戳列 1: 手动指定时间戳列
                    timeStampCol: 1, // 时间戳所在列
                    format: 'yyyy-MM-dd HH:mm:ss', // 时间戳格式
                    column: '', // 待发送的数据列
                    method: 0, // 0: 以时间戳回放 1: 以记录条数回放
                    file: '', // 待回放的文件

                    startTime: '', // 起始时间
                    endTime: '', // 终止时间
                    speed: 1, // 回放速率
                    firstRow: 1, // 是否从第一行开始回放 0: 是 1: 否
                    startRow: 2, // 起始行
                    endRow: 10, // 终止行
                    interval: 0.1, //回放间隔
                    batch: 1, // 每次发送的行数
                },
                destination: {
                    type: 1, // 1: Netty 2: Kafka 目标端口类型
                    address: '10.61.2.113', // 目标主机
                    port: 9092, // 目标端口
                    topic: 'electron', // 目标主题
                }
            }
        },
        handleChange(file, fileList) {
            // 确保每次获取到的都是最新的文件
            this.fileList = [file]
            // 确保每次都百分数从0开始
            this.percentage = 0
            this.isShowPercentage = true
            // 发送文件到后端，然后后端读取文件，并返回给前端用户
            // 使用分片上传技术，设置分片大小
            // 判断文件大小，如果小于500MB，则直接上传，否则分片上传
            // 如果是100MB以内直接上传 100-1024MB分20次上传，其余分100次
            if (file.size < 100 * 1024 * 1024) {
                // 直接上传
                this.uploadChunk(this.fileList[0].raw, this.fileList[0].raw.name, 0, 1)
            }else if (file.size >= 100 * 1024 * 1024 && file.size < 1024 * 1024 * 1024) {
                this.computeSize(file.size, 20)
            }else {
                this.computeSize(file.size, 100)
            }
        },
        computeSize(fileSize, chunkCount){
            // 计算分片大小，控制大约发送20次
            const chunkSize = Math.floor(fileSize / chunkCount);  // 动态计算分片大小（单位字节）
            // 防止分片过小，确保每个分片至少为 10MB
            const MIN_CHUNK_SIZE = 10 * 1024 * 1024;  // 10MB
            const maxChunkSize = Math.max(chunkSize, MIN_CHUNK_SIZE);
            // 生成分片
            const chunks = this.sliceFile(this.fileList[0].raw, maxChunkSize)
            // 启动分片上传，使用文件名作为标识
            this.uploadChunks(chunks, this.fileList[0].raw.name)
        },
        // 文件分片
        sliceFile(file, chunkSize) {
            const chunks = []
            let start = 0
            let end = chunkSize
            while (start < file.size) {
                chunks.push(file.slice(start, end))
                start = end
                end = Math.min(start + chunkSize, file.size)
            }
            return chunks
        },
        // 上传分片
        uploadChunk(chunk, fileName, index, totalChunks) {
            const formData = new FormData()
            formData.append('file', chunk)
            formData.append('fileName', fileName)
            formData.append('index', index)
            formData.append('totalChunks', totalChunks)

            return this.$axios(this.url.upload, {
                method: 'post',
                data: formData,
                headers: {
                    'Content-Type': 'multipart/form-data',
                },
            }).then((res) => {
                if (res.data.code === 200) {
                    if (res.data.data === 'finish') {
                        // 上传完成后发起分页请求
                        this.$notify.success({
                            title: '成功',
                            message: '上传完成！',
                        })
                        this.form.data.file = this.fileList[0].raw.name
                        this.isShowPercentage = false
                    }
                } else {
                    this.isShowPercentage = false
                    this.fileList = []
                    this.form.data.file = ''
                    this.$notify.error({
                        title: '错误',
                        message: '上传失败',
                    })
                }

            }).catch((error) => {
                this.isShowPercentage = false
                this.fileList = []
                this.form.data.file = ''
                this.$notify.error({
                    title: '错误',
                    message: error.message,
                })
            })
        },
        // 上传进度条
        uploadChunks(chunks, fileName) {
            let index = 0
            const totalChunks = chunks.length
            const uploadNext = () => {
                if (index >= totalChunks) {
                    return
                }

                this.uploadChunk(chunks[index], fileName, index, totalChunks).then((res) => {
                    this.percentage = parseFloat(((index + 1) / totalChunks * 100).toFixed(1))
                    index++
                    uploadNext()
                })
            }

            uploadNext()
        },
        handleRemove() {
            this.fileList = [] // 删除文件后，清空文件列表
            this.form.data.file = ''
            this.isShowPercentage = false
        },
        validateForm() {
            // 针对其他数据字段进行验证
            if (!this.form.data.timeStampCol) {
                this.$notify.error({
                    title: '错误',
                    message: '时间戳所在列不能为空！',
                });
                return false;
            }
            // 转换为数字并检查是否为大于 0 的整数
            const timeStampColValue = Number(this.form.data.timeStampCol); // 转换为数字
            if (!Number.isInteger(timeStampColValue) || timeStampColValue <= 0) {
                this.$notify.error({
                    title: '错误',
                    message: '时间戳所在列必须是一个大于0的整数！',
                });
                return false;
            }
            if (!this.form.data.format) {
                this.$notify.error({
                    title: '错误',
                    message: '时间戳格式不能为空！',
                });
                return false;
            }

            if (!this.form.data.file) {
                this.$notify.error({
                    title: '错误',
                    message: '请上传待回放的文件！',
                });
                return false;
            }
            // 检查回放方式
            if (this.form.data.method === 0) {  // 以时间戳回放
                // 验证起始时间、终止时间、回放速率和是否包含第一行
                if (!this.form.data.startTime || !this.form.data.endTime) {
                    this.$notify.error({
                        title: '错误',
                        message: '起始时间和终止时间不能为空！',
                    });
                    return false;
                }

                // 验证终止时间不能早于起始时间
                if (new Date(this.form.data.startTime) >= new Date(this.form.data.endTime)) {
                    this.$notify.error({
                        title: '错误',
                        message: '终止时间不能早于或等于起始时间！',
                    });
                    return false;
                }

                // 验证回放速率是大于0的数字
                const speedValue = Number(this.form.data.speed)
                if (isNaN(speedValue) || speedValue === 0) {
                    this.$notify.error({
                        title: '错误',
                        message: '回放速率必须为数字且不能为0！',
                    });
                    return false;
                }

            }

            if (this.form.data.method === 1) {  // 以记录条数回放
                // 验证起始行、终止行、回放间隔、回放行数不能为空
                if (!this.form.data.startRow || !this.form.data.endRow || !this.form.data.interval || !this.form.data.batch) {
                    this.$notify.error({
                        title: '错误',
                        message: '起始行、终止行、回放间隔和回放行数不能为空！',
                    });
                    return false;
                }


                const startRowValue = Number(this.form.data.startRow)
                const endRowValue = Number(this.form.data.endRow)
                // 验证终止行不能小于起始行
                if (endRowValue <= startRowValue) {
                    this.$notify.error({
                        title: '错误',
                        message: '终止行不能小于或等于起始行！',
                    });
                    return false;
                }
                if (isNaN(startRowValue) || !Number.isInteger(startRowValue) || startRowValue <= 0) {
                    this.$notify.error({
                        title: '错误',
                        message: '起始行必须为大于0的整数！',
                    });
                    return false;
                }
                if (isNaN(endRowValue) || !Number.isInteger(endRowValue) || endRowValue <= 0) {
                    this.$notify.error({
                        title: '错误',
                        message: '终止行必须为大于0的整数！',
                    });
                    return false;
                }

                // 验证回放间隔是大于0的小数
                const intervalValue = Number(this.form.data.interval)
                if (isNaN(intervalValue) || intervalValue <= 0) {
                    this.$notify.error({
                        title: '错误',
                        message: '回放间隔必须为大于0数字！',
                    });
                    return false;
                }
            }
            // 地址、端口、Topic验证
            if (!this.form.destination.address) {
                this.$notify.error({
                    title: '错误',
                    message: '目标地址不能为空！',
                });
                return false;
            }

            if (!this.form.destination.port) {
                this.$notify.error({
                    title: '错误',
                    message: '目标端口不能为空！',
                });
                return false;
            }
            // 验证端口为数字
            const portValue = Number(this.form.destination.port)
            if (isNaN(portValue) || !Number.isInteger(portValue)) {
                this.$notify.error({
                    title: '错误',
                    message: '端口必须为整数！',
                });
                return false;
            }

            if (!this.form.destination.topic) {
                this.$notify.error({
                    title: '错误',
                    message: '目标Topic不能为空！',
                });
                return false;
            }

            // 所有验证通过
            return true;
        },
        getParams(){
            let formData = new FormData();
            formData.append("taskId", this.taskId)
            formData.append("getTimeStamp",this.form.data.getTimeStamp)
            formData.append("timeStampCol",this.form.data.timeStampCol)
            formData.append("format",this.form.data.format)
            formData.append("column",this.form.data.column)
            formData.append("method",this.form.data.method)
            formData.append("file",this.form.data.file)
            formData.append("startTime",this.form.data.startTime)
            formData.append("endTime",this.form.data.endTime)
            formData.append("speed",this.form.data.speed)
            formData.append("firstRow", this.form.data.firstRow)
            formData.append("startRow", this.form.data.startRow)
            formData.append("endRow",this.form.data.endRow)
            formData.append("interval",this.form.data.interval)
            formData.append("batch",this.form.data.batch)
            formData.append("type",this.form.destination.type)
            formData.append("address",this.form.destination.address)
            formData.append("port",this.form.destination.port)
            formData.append("topic",this.form.destination.topic)
            formData.append("state", "start")
            return formData
        },
    }
}
</script>

<style scoped>
.container{
    margin: 0;
    padding: 0;
    height: calc(100vh - 20px);
    display: flex;
    justify-content: space-between; /* 左右对齐 */
}
.left .right{
    display: flex;
    flex-direction: column;
    justify-content: center;  /* 内容上下居中 */
    height: 100%;
}
.left {
    margin-left: 20%;
    justify-content: flex-end; /* 右边内容左对齐 */
    padding-right: 20px; /* 可以根据需要调整边距 */
}

.right {
    width: 50%;
    margin-right: 15%;
    justify-content: flex-start; /* 右边内容左对齐 */
    padding-left: 20px; /* 可以根据需要调整边距 */
}

.uploadLabel{
    align-items: center;
}
.el-input {
    width: 400px;
}
.el-date-picker{
    width: 300px;
}
.el-input-number{
    width: 400px;
}
textarea{
    margin-top: 10px;
    border: none;
    resize: none;
    outline: none;
    background: transparent;
    overflow: auto;
    width: 800px;
    height: 450px;
    font-size: 18px;
    font-family: monospace;
}
</style>