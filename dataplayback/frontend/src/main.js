import Vue from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'
import axios from 'axios'
import ElementUI from 'element-ui';
import 'element-ui/lib/theme-chalk/index.css';

//将 axios 绑定到 Vue 原型上
Vue.prototype.$axios = axios;
// 配置 axios 默认的根路径
axios.defaults.baseURL = '/api';  // 相对于开发服务器的代理路径
// axios.defaults.baseURL = 'http://localhost:19000';  // 相对于开发服务器的代理路径
Vue.config.productionTip = false
Vue.use(ElementUI);


new Vue({
  router,
  store,
  render: h => h(App)
}).$mount('#app')
