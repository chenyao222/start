import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  // 侧边栏状态
  const sidebarCollapsed = ref(false)
  
  // 主题模式
  const isDark = ref(false)
  
  // 语言设置
  const language = ref('zh-cn')
  
  // 页面加载状态
  const pageLoading = ref(false)
  
  // 设备类型
  const device = ref<'desktop' | 'tablet' | 'mobile'>('desktop')
  
  // 屏幕尺寸
  const screenSize = ref({
    width: window.innerWidth,
    height: window.innerHeight
  })

  // 切换侧边栏
  const toggleSidebar = () => {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  // 设置侧边栏状态
  const setSidebarCollapsed = (collapsed: boolean) => {
    sidebarCollapsed.value = collapsed
  }

  // 切换主题
  const toggleTheme = () => {
    isDark.value = !isDark.value
    document.documentElement.classList.toggle('dark', isDark.value)
    localStorage.setItem('theme', isDark.value ? 'dark' : 'light')
  }

  // 设置主题
  const setTheme = (theme: 'light' | 'dark') => {
    isDark.value = theme === 'dark'
    document.documentElement.classList.toggle('dark', isDark.value)
    localStorage.setItem('theme', theme)
  }

  // 设置语言
  const setLanguage = (lang: string) => {
    language.value = lang
    localStorage.setItem('language', lang)
  }

  // 设置页面加载状态
  const setPageLoading = (loading: boolean) => {
    pageLoading.value = loading
  }

  // 更新屏幕尺寸
  const updateScreenSize = () => {
    screenSize.value = {
      width: window.innerWidth,
      height: window.innerHeight
    }
    
    // 根据屏幕宽度判断设备类型
    if (screenSize.value.width < 768) {
      device.value = 'mobile'
      sidebarCollapsed.value = true
    } else if (screenSize.value.width < 1024) {
      device.value = 'tablet'
    } else {
      device.value = 'desktop'
    }
  }

  // 初始化应用设置
  const initApp = () => {
    // 初始化主题
    const savedTheme = localStorage.getItem('theme')
    if (savedTheme) {
      setTheme(savedTheme as 'light' | 'dark')
    }
    
    // 初始化语言
    const savedLanguage = localStorage.getItem('language')
    if (savedLanguage) {
      setLanguage(savedLanguage)
    }
    
    // 初始化屏幕尺寸
    updateScreenSize()
    
    // 监听屏幕尺寸变化
    window.addEventListener('resize', updateScreenSize)
  }

  return {
    // 状态
    sidebarCollapsed,
    isDark,
    language,
    pageLoading,
    device,
    screenSize,
    
    // 方法
    toggleSidebar,
    setSidebarCollapsed,
    toggleTheme,
    setTheme,
    setLanguage,
    setPageLoading,
    updateScreenSize,
    initApp
  }
})
