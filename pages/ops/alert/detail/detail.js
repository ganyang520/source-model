// pages/ops/alert/detail/detail.js
const app = getApp();
const { get, post } = require('../../../../utils/request.js');
const { checkAuth } = require('../../../../utils/auth.js');

Page({
  data: {
    alertId: null,
    alertInfo: {
      type: '',
      level: 'warning',
      levelText: '一般',
      deviceName: '',
      time: '',
      status: 'pending',
      statusText: '待处理',
      description: '',
      suggestion: ''
    }
  },

  onLoad(options) {
    if (!checkAuth()) return;
    const alertId = options.id;
    this.setData({ alertId });
    this.loadAlertDetail();
  },

  /**
   * 加载告警详情
   */
  async loadAlertDetail() {
    try {
      // 调用后端接口获取告警详情
      const res = await get(`/ops/alerts/${this.data.alertId}`, {}, 'device');

      if (res.code === 200 && res.data) {
        this.setData({
          alertInfo: res.data
        });
      } else {
        await this.mockLoadAlertDetail();
      }
    } catch (error) {
      console.error('加载告警详情失败:', error);
      await this.mockLoadAlertDetail();
    }
  },

  /**
   * 模拟加载告警详情
   */
  mockLoadAlertDetail() {
    return new Promise((resolve) => {
      setTimeout(() => {
        this.setData({
          alertInfo: {
            type: '温度过高告警',
            level: 'critical',
            levelText: '严重',
            deviceName: '储能柜#01',
            time: '2026-05-10 10:23:45',
            status: 'pending',
            statusText: '待处理',
            description: '设备检测到电池温度持续高于 45°C，已超过安全阈值。当前温度为 48°C，建议立即采取措施。',
            suggestion: '1. 检查空调系统是否正常运行\n2. 检查设备通风口是否堵塞\n3. 如温度持续升高，考虑降低设备功率或停机检查'
          }
        });
        resolve();
      }, 500);
    });
  },

  /**
   * 确认告警
   */
  async handleConfirm() {
    try {
      // 调用后端接口确认告警
      const res = await post(`/ops/alerts/${this.data.alertId}/confirm`, {}, 'device');

      if (res.code === 200) {
        wx.showToast({
          title: '已确认告警',
          icon: 'success'
        });
        this.loadAlertDetail();
      } else {
        wx.showToast({
          title: res.message || '操作失败',
          icon: 'none'
        });
      }
    } catch (error) {
      console.error('确认失败:', error);
      wx.showToast({
        title: '操作失败',
        icon: 'none'
      });
    }
  },

  /**
   * 解决告警
   */
  async handleResolve() {
    wx.showModal({
      title: '确认解决',
      content: '确定要标记该告警为已解决吗？',
      success: async (res) => {
        if (res.confirm) {
          try {
            // 调用后端接口解决告警
            const res = await post(`/ops/alerts/${this.data.alertId}/resolve`, {}, 'device');

            if (res.code === 200) {
              wx.showToast({
                title: '已解决告警',
                icon: 'success'
              });
              this.loadAlertDetail();
            } else {
              wx.showToast({
                title: res.message || '操作失败',
                icon: 'none'
              });
            }
          } catch (error) {
            console.error('解决失败:', error);
            wx.showToast({
              title: '操作失败',
              icon: 'none'
            });
          }
        }
      }
    });
  }
});
