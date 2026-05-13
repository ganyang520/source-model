const app = getApp();
const { get } = require('../../../utils/request.js');
const { checkAuth } = require('../../../utils/auth.js');

Page({
  data: {
    timeRangeIndex: 0,
    timeRangeOptions: ['本周', '本月'],
    rankingList: []
  },

  onLoad() {
    if (!checkAuth()) return;
    this.loadRanking();
  },

  onPullDownRefresh() {
    this.loadRanking().then(() => {
      wx.stopPullDownRefresh();
    });
  },

  onTimeRangeChange(e) {
    this.setData({ timeRangeIndex: parseInt(e.detail.value) });
    this.loadRanking();
  },

  async loadRanking() {
    const rangeMap = ['week', 'month'];
    const period = rangeMap[this.data.timeRangeIndex];

    try {
      const res = await get('/revenue/ranking', { data: { period } }, 'device');

      if (res.code === 200 && res.data) {
        const list = (res.data.rankingList || []).map((item, index) => ({
          ...item,
          id: index + 1,
          revenue: Number(item.revenue).toLocaleString('en-US', {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
          })
        }));
        this.setData({ rankingList: list });
      }
    } catch (error) {
      console.error('加载排行失败:', error);
    }
  },

  getHealthClass(health) {
    if (health >= 80) return 'good';
    if (health >= 60) return 'warning';
    return 'poor';
  }
});
