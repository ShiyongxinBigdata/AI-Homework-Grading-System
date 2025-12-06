import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'

// 引入 Vant 样式
import 'vant/lib/index.css'
// 全局引入 Vant
import Vant from 'vant'

// 全局样式（新原型风格）
import './styles/global.css'

const app = createApp(App)

app.use(createPinia())
app.use(router)
app.use(Vant)

app.mount('#app')
