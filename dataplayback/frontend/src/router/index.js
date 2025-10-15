import Vue from "vue";
import VueRouter from 'vue-router'
// import TaskDetail from "@/views/TaskDetail.vue";
import Upload from "@/views/Upload.vue";
Vue.use(VueRouter)

const originalPush = VueRouter.prototype.push
// 解决ElementUI导航栏中的vue-router在3.0版本以上重复点菜单报错问题
VueRouter.prototype.push = function push(location) {
    return originalPush.call(this, location).catch(err => err)
}


const routes = [
    {
        path: '/task/:taskId',
        name: 'upload',
        component: Upload,
        props: true, // 允许将 taskId 作为prop传递给组件
    },
]

const router = new VueRouter({
    mode: 'history',
    base: process.env.BASE_URL,
    routes
})

export default router

/*
import Vue from 'vue'
import VueRouter from 'vue-router'

Vue.use(VueRouter)

const routes = [
  {
    path: '/',
    name: 'upload',
    component: () => import('../views/Upload.vue')
  },
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

export default router
*/
