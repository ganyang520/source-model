// pages/login/login.js
const app = getApp();
const request = require('../../utils/request.js');
const { gunzipToString } = require('../../utils/gzip.js');

/**
 * 解析 JWT payload (支持 GZIP 压缩，纯 JS 实现)
 */
function parseJwtPayload(token) {
  const parts = token.split('.');
  if (parts.length !== 3) return null;

  const headerBase64 = parts[0].replace(/-/g, '+').replace(/_/g, '/');
  const payloadBase64 = parts[1].replace(/-/g, '+').replace(/_/g, '/');

  let header;
  try {
    header = JSON.parse(atob(headerBase64));
  } catch (e) {
    return null;
  }

  // JWT payload 是 GZIP 压缩的 (header 声明 "zip":"GZIP")
  if (header.zip === 'GZIP') {
    const binaryStr = atob(payloadBase64);
    const len = binaryStr.length;
    const bytes = new Uint8Array(len);
    for (let i = 0; i < len; i++) {
      bytes[i] = binaryStr.charCodeAt(i);
    }
    const jsonStr = gunzipToString(bytes);
    return JSON.parse(jsonStr);
  }

  // 标准未压缩的 JWT
  return JSON.parse(atob(payloadBase64));
}

Page({
  data: {
    currentRole: 'operator',
    username: '',
    password: '',
    loading: false
  },

  onLoad() {
    const token = wx.getStorageSync('token');
    const role = wx.getStorageSync('role');
    const userInfo = wx.getStorageSync('userInfo');

    if (token && role && userInfo && userInfo.userId) {
      this.redirectToHome(role);
    }
  },

  selectRole(e) {
    const role = e.currentTarget.dataset.role;
    this.setData({ currentRole: role });
  },

  onUsernameInput(e) {
    this.setData({ username: e.detail.value });
  },

  onPasswordInput(e) {
    this.setData({ password: e.detail.value });
  },

  async handleLogin() {
    const { currentRole, username, password } = this.data;

    if (!currentRole) {
      wx.showToast({ title: '请选择身份', icon: 'none' });
      return;
    }
    if (!username.trim()) {
      wx.showToast({ title: '请输入用户名', icon: 'none' });
      return;
    }
    if (!password) {
      wx.showToast({ title: '请输入密码', icon: 'none' });
      return;
    }

    this.setData({ loading: true });

    try {
      const res = await request.post('/user/login', { data: { username, password, role: currentRole } }, 'user');
      console.log('登录响应:', res);

      if (res.code !== 200 || !res.data || !res.data.token) {
        wx.showToast({ title: res.message || '用户名或密码错误', icon: 'none' });
        this.setData({ loading: false });
        return;
      }

      const token = res.data.token;
      const userName = res.data.username || username;
      const nickName = res.data.nickName || username;
      const userRole = currentRole;

      // 解析 JWT payload (支持 GZIP 压缩)
      let userId = null;
      try {
        const payload = parseJwtPayload(token);
        if (payload) {
          userId = payload.userId || payload.sub;
        }
      } catch (e) {
        console.error('解析 token 失败:', e);
      }

      if (!userId) {
        wx.showToast({ title: 'Token 解析失败，请重试', icon: 'none' });
        this.setData({ loading: false });
        return;
      }

      // 批量存储登录信息
      wx.setStorageSync('token', token);
      wx.setStorageSync('role', userRole);
      wx.setStorageSync('username', userName);
      wx.setStorageSync('nickName', nickName);
      wx.setStorageSync('userId', userId);
      wx.setStorageSync('userInfo', {
        userId: userId,
        username: userName,
        nickname: nickName,
        role: userRole
      });

      // 存储设备基础信息
      if (res.data.DeviceBaseInfo && res.data.DeviceBaseInfo.deviceList) {
        wx.setStorageSync('deviceList', res.data.DeviceBaseInfo.deviceList);
      }

      wx.showToast({ title: '登录成功', icon: 'success', duration: 800 });

      // 用 redirectTo 替代 reLaunch，避免关闭所有页面导致白屏闪烁
      setTimeout(() => {
        this.redirectToHome(userRole);
      }, 300);
    } catch (error) {
      console.error('登录失败:', error);
      wx.showToast({ title: '网络错误，请检查服务器', icon: 'none' });
      this.setData({ loading: false });
    }
  },

  redirectToHome(role) {
    const url = role === 'operator' ? '/pages/ops/home/home' : '/pages/mgr/home/home';
    wx.redirectTo({ url });
  }
});
