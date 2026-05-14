// 全局角色常量
const ROLE = {
  OPERATOR: 'operator',         // 运维人员
  OPERATOR_MGR: 'operator_mgr'  // 商业运营人员
};

const { clearAuth } = require('./utils/auth.js');

App({
  onLaunch() {
    // 小程序启动时的初始化逻辑
  },
  onShow() {
    // 小程序显示时的处理
  },
  onHide() {
    // 小程序隐藏时的处理
  },
  globalData: {
    // 全局数据
  },
  ROLE,

  /**
   * 退出登录：清除所有缓存并跳转到登录页
   */
  logout() {
    clearAuth();
    wx.reLaunch({ url: '/pages/login/login' });
  }
});
