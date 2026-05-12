/**
 * 全局鉴权工具
 * 确保未登录用户无法进入任何业务页面，统一重定向到登录页
 */

const STORAGE_KEYS = ['token', 'role', 'username', 'nickName', 'userId', 'userInfo', 'deviceList'];

/**
 * 检查登录状态，未登录则跳转登录页
 * @returns {boolean} 是否已登录
 */
function checkAuth() {
  const token = wx.getStorageSync('token');
  const role = wx.getStorageSync('role');
  const userInfo = wx.getStorageSync('userInfo');

  if (!token || !role || !userInfo || !userInfo.userId) {
    wx.reLaunch({ url: '/pages/login/login' });
    return false;
  }
  return true;
}

/**
 * 清除所有登录存储
 */
function clearAuth() {
  STORAGE_KEYS.forEach(key => wx.removeStorageSync(key));
}

/**
 * 退出登录
 */
function logout() {
  clearAuth();
  wx.reLaunch({ url: '/pages/login/login' });
}

module.exports = {
  checkAuth,
  clearAuth,
  logout,
  STORAGE_KEYS
};
