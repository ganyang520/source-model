// pages/ops/alert/detail/detail.js
const app = getApp();
const { get, put } = require('../../../../utils/request.js');
const { checkAuth } = require('../../../../utils/auth.js');

Page({
  data: {
    alertId: null,
    alertInfo: null
  },

  onLoad(options) {
    if (!checkAuth()) return;
    const alertId = options.id;
    this.setData({ alertId });
    this.loadAlertDetail();
  },

  async loadAlertDetail() {
    try {
      const res = await get(`/alert/detail/${this.data.alertId}`, {}, 'device');

      if (res.code === 200 && res.data && res.data.alertInfo) {
        const record = res.data.alertInfo;
        const typeMap = {
          UNDER_VOLTAGE: '欠压告警',
          OVER_VOLTAGE: '过压告警',
          UNDER_CURRENT: '欠流告警',
          OVER_CURRENT: '过流告警',
          OVER_TEMP: '温度告警',
          WARM_TEMP: '过热告警'
        };
        const levelMap = {
          CRITICAL: { text: '严重', class: 'critical' },
          WARNING: { text: '警告', class: 'warning' },
          INFO: { text: '一般', class: 'info' }
        };
        const statusMap = {
          0: { text: '待处理', class: 'pending' },
          1: { text: '已确认', class: 'confirmed' },
          2: { text: '已解决', class: 'resolved' }
        };

        this.setData({
          alertInfo: {
            type: typeMap[record.alertType] || record.alertType,
            level: levelMap[record.severity]?.class || 'warning',
            levelText: levelMap[record.severity]?.text || record.severity,
            deviceName: record.deviceCode || '未知设备',
            time: this.formatTime(record.alertTime),
            status: statusMap[record.readedStatus || 0]?.class || 'pending',
            statusText: statusMap[record.readedStatus || 0]?.text || '待处理',
            description: record.remark || `设备 ${record.deviceCode} 触发${typeMap[record.alertType] || record.alertType}，告警值: ${record.alertValue || '-'}，阈值: ${record.thresholdValue || '-'}`,
            suggestion: this.getSuggestion(record.alertType),
            severity: record.severity,
            readedStatus: record.readedStatus || 0
          }
        });
      } else {
        wx.showToast({ title: res.message || '获取告警详情失败', icon: 'none' });
      }
    } catch (error) {
      console.error('加载告警详情失败:', error);
      wx.showToast({ title: '加载告警详情失败', icon: 'none' });
    }
  },

  getSuggestion(alertType) {
    const suggestions = {
      UNDER_VOLTAGE: '1. 检查电网供电是否正常\n2. 检查设备电源连接\n3. 如持续欠压，考虑停机检查',
      OVER_VOLTAGE: '1. 检查电压调节器是否正常\n2. 确认电网电压是否波动\n3. 如持续过压，降低充电功率',
      UNDER_CURRENT: '1. 检查设备负载情况\n2. 确认连接线路是否正常\n3. 如持续欠流，检查设备运行状态',
      OVER_CURRENT: '1. 立即降低设备功率\n2. 检查是否存在短路\n3. 确认设备是否过载运行',
      OVER_TEMP: '1. 检查空调系统是否正常运行\n2. 检查设备通风口是否堵塞\n3. 如温度持续升高，考虑降低设备功率或停机检查',
      WARM_TEMP: '1. 关注设备温度变化趋势\n2. 检查散热系统是否正常\n3. 必要时降低运行功率'
    };
    return suggestions[alertType] || '请联系运维人员进一步排查';
  },

  formatTime(dateStr) {
    if (!dateStr) return '未知时间';
    const date = new Date(dateStr);
    const y = date.getFullYear();
    const m = String(date.getMonth() + 1).padStart(2, '0');
    const d = String(date.getDate()).padStart(2, '0');
    const h = String(date.getHours()).padStart(2, '0');
    const min = String(date.getMinutes()).padStart(2, '0');
    const s = String(date.getSeconds()).padStart(2, '0');
    return `${y}-${m}-${d} ${h}:${min}:${s}`;
  },

  async handleConfirm() {
    try {
      const res = await put(`/alert/set_readed_status/${this.data.alertId}`, {}, 'device');

      if (res.code === 200) {
        wx.showToast({ title: '已确认告警', icon: 'success' });
        this.loadAlertDetail();
      } else {
        wx.showToast({ title: res.message || '操作失败', icon: 'none' });
      }
    } catch (error) {
      console.error('确认失败:', error);
      wx.showToast({ title: '操作失败', icon: 'none' });
    }
  },

  async handleResolve() {
    wx.showModal({
      title: '确认解决',
      content: '确定要标记该告警为已解决吗？',
      success: async (res) => {
        if (res.confirm) {
          try {
            const res = await put(`/alert/set_resolved_status/${this.data.alertId}`, {}, 'device');

            if (res.code === 200) {
              wx.showToast({ title: '已解决告警', icon: 'success' });
              this.loadAlertDetail();
            } else {
              wx.showToast({ title: res.message || '操作失败', icon: 'none' });
            }
          } catch (error) {
            console.error('解决失败:', error);
            wx.showToast({ title: '操作失败', icon: 'none' });
          }
        }
      }
    });
  }
});
