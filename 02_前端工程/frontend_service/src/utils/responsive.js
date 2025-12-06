/**
 * 响应式工具 - 判断设备类型
 */
import { ref, onMounted, onUnmounted } from 'vue';

// 断点定义
const BREAKPOINTS = {
  sm: 640,
  md: 768,
  lg: 1024,
  xl: 1280
};

/**
 * 判断是否为移动端
 */
export function isMobile() {
  return window.innerWidth < BREAKPOINTS.md;
}

/**
 * 判断是否为PC端
 */
export function isPC() {
  return window.innerWidth >= BREAKPOINTS.md;
}

/**
 * 响应式Hook - 监听窗口大小变化
 */
export function useResponsive() {
  const isMobileView = ref(isMobile());
  const isPCView = ref(isPC());
  const windowWidth = ref(window.innerWidth);

  const handleResize = () => {
    windowWidth.value = window.innerWidth;
    isMobileView.value = isMobile();
    isPCView.value = isPC();
  };

  onMounted(() => {
    window.addEventListener('resize', handleResize);
  });

  onUnmounted(() => {
    window.removeEventListener('resize', handleResize);
  });

  return {
    isMobileView,
    isPCView,
    windowWidth
  };
}

/**
 * 获取当前设备类型
 */
export function getDeviceType() {
  const width = window.innerWidth;
  if (width < BREAKPOINTS.sm) return 'xs';
  if (width < BREAKPOINTS.md) return 'sm';
  if (width < BREAKPOINTS.lg) return 'md';
  if (width < BREAKPOINTS.xl) return 'lg';
  return 'xl';
}

export default {
  isMobile,
  isPC,
  useResponsive,
  getDeviceType,
  BREAKPOINTS
};

