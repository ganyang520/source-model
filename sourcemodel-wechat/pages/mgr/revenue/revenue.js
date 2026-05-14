const app = getApp();
const { get } = require('../../../utils/request.js');
const { checkAuth } = require('../../../utils/auth.js');

function niceStep(max) {
  const rough = max / 4;
  const magnitude = Math.pow(10, Math.floor(Math.log10(rough)));
  const normalized = rough / magnitude;
  if (normalized <= 1) return magnitude;
  if (normalized <= 2) return 2 * magnitude;
  if (normalized <= 5) return 5 * magnitude;
  return 10 * magnitude;
}

Page({
  data: {
    dimension: 'day',
    deviceIndex: 0,
    deviceOptions: ['全部设备'],
    totalRevenue: '0.00',
    periodText: '',
    chartData: [],
    chartMax: 0,
    details: []
  },

  onLoad() {
    if (!checkAuth()) return;
    this.loadDeviceOptions();
    this.loadData();
  },

  onShow() {
    this.loadData();
  },

  onPullDownRefresh() {
    this.loadData().then(() => {
      wx.stopPullDownRefresh();
    });
  },

  async loadDeviceOptions() {
    try {
      const res = await get('/revenue/ranking', { data: { period: 'month' } }, 'device');
      if (res.code === 200 && res.data && res.data.rankingList) {
        const devices = res.data.rankingList.map(item => item.deviceCode);
        this.setData({ deviceOptions: ['全部设备', ...devices] });
      }
    } catch (e) {
      console.error('加载设备列表失败:', e);
    }
  },

  selectDimension(e) {
    this.setData({ dimension: e.currentTarget.dataset.dim });
    this.loadData();
  },

  onDeviceChange(e) {
    this.setData({ deviceIndex: parseInt(e.detail.value) });
    this.loadData();
  },

  async loadData() {
    const { dimension, deviceIndex, deviceOptions } = this.data;
    const deviceCode = deviceIndex === 0 ? null : deviceOptions[deviceIndex];

    const now = new Date();
    let periodText;
    if (dimension === 'day') {
      periodText = '今日 ' + now.toLocaleDateString();
    } else if (dimension === 'week') {
      periodText = '本周';
    } else {
      periodText = '本月（' + now.getFullYear() + '年' + (now.getMonth() + 1) + '月）';
    }

    try {
      // 加载趋势图数据
      const trendParams = { period: dimension };
      if (deviceCode) trendParams.deviceCode = deviceCode;
      const trendRes = await get('/revenue/trend', { data: trendParams }, 'device');

      let chartData = [];
      let totalRevenue = '0.00';
      if (trendRes.code === 200 && trendRes.data) {
        chartData = trendRes.data.chartData || [];
        const total = chartData.reduce((s, d) => s + Number(d.value || 0), 0);
        totalRevenue = total.toFixed(2);
      }

      // 加载明细数据
      let details = [];
      if (deviceCode) {
        // 单设备：加载逐小时明细
        const dateStr = now.toISOString().slice(0, 10);
        try {
          const detailRes = await get('/revenue/detail', { data: { deviceCode, date: dateStr } }, 'device');
          if (detailRes.code === 200 && detailRes.data && detailRes.data.details) {
            details = detailRes.data.details.map((d, i) => ({
              id: i + 1,
              deviceName: d.deviceCode,
              amount: Number(d.revenue || 0).toFixed(2),
              date: (d.recordDate || dateStr) + ' ' + String(d.recordHour).padStart(2, '0') + ':00',
              charge: Number(d.chargeKwh || 0).toFixed(1),
              discharge: Number(d.dischargeKwh || 0).toFixed(1)
            }));
          }
        } catch (e) {
          console.error('加载明细失败:', e);
        }
      } else {
        // 全部设备：加载排行数据作为摘要
        const rankPeriod = dimension === 'day' ? 'week' : dimension;
        try {
          const rankRes = await get('/revenue/ranking', { data: { period: rankPeriod } }, 'device');
          if (rankRes.code === 200 && rankRes.data && rankRes.data.rankingList) {
            details = rankRes.data.rankingList.map((d, i) => ({
              id: i + 1,
              deviceName: d.deviceCode,
              amount: Number(d.revenue || 0).toFixed(2),
              date: periodText,
              charge: Number(d.chargeKwh || 0).toFixed(1),
              discharge: Number(d.dischargeKwh || 0).toFixed(1)
            }));
          }
        } catch (e) {
          console.error('加载排行摘要失败:', e);
        }
      }

      const max = chartData.length > 0 ? Math.max(...chartData.map(d => Number(d.value || 0))) : 0;

      this.setData({
        totalRevenue: totalRevenue.replace(/\B(?=(\d{3})+(?!\d))/g, ','),
        periodText,
        chartData,
        chartMax: max,
        details
      }, () => {
        this.drawChart();
      });
    } catch (error) {
      console.error('加载收益数据失败:', error);
    }
  },

  drawChart() {
    const { chartData, chartMax } = this.data;
    if (!chartData || chartData.length === 0) return;

    const query = wx.createSelectorQuery();
    query.select('#chartCanvas')
      .fields({ node: true, size: true })
      .exec((res) => {
        if (!res[0]) return;
        const canvas = res[0].node;
        const ctx = canvas.getContext('2d');
        const dpr = wx.getSystemInfoSync().pixelRatio;

        const cssW = res[0].width;
        const cssH = res[0].height;
        canvas.width = cssW * dpr;
        canvas.height = cssH * dpr;
        ctx.scale(dpr, dpr);

        const pad = { top: 16, right: 16, bottom: 28, left: 48 };
        const w = cssW - pad.left - pad.right;
        const h = cssH - pad.top - pad.bottom;

        const data = chartData.map(d => Number(d.value || 0));
        const maxVal = chartMax || Math.max(...data, 1);
        const yMax = maxVal === 0 ? 1 : Math.ceil(maxVal * 1.2);
        const yStep = niceStep(yMax);
        const yTicks = Math.ceil(yMax / yStep);

        ctx.clearRect(0, 0, cssW, cssH);

        // Y-axis grid + labels
        ctx.fillStyle = '#999999';
        ctx.font = '11px sans-serif';
        ctx.textAlign = 'right';
        ctx.textBaseline = 'middle';

        for (let i = 0; i <= yTicks; i++) {
          const val = i * yStep;
          const y = pad.top + h - (val / (yTicks * yStep)) * h;
          ctx.strokeStyle = '#f0f0f0';
          ctx.lineWidth = 1;
          ctx.beginPath();
          ctx.moveTo(pad.left, y);
          ctx.lineTo(cssW - pad.right, y);
          ctx.stroke();
          ctx.fillText(val.toFixed(2), pad.left - 6, y);
        }

        // X-axis labels
        ctx.fillStyle = '#999999';
        ctx.font = '11px sans-serif';
        ctx.textAlign = 'center';
        ctx.textBaseline = 'top';
        const labelStep = data.length > 12 ? 4 : 1;

        const points = data.map((v, i) => {
          const x = pad.left + (i / Math.max(data.length - 1, 1)) * w;
          const y = pad.top + h - (v / (yTicks * yStep)) * h;
          if (i % labelStep === 0 || i === data.length - 1) {
            ctx.fillText(chartData[i].label, x, pad.top + h + 8);
          }
          return { x, y };
        });

        // Area fill
        ctx.beginPath();
        ctx.moveTo(points[0].x, pad.top + h);
        for (let i = 0; i < points.length; i++) {
          ctx.lineTo(points[i].x, points[i].y);
        }
        ctx.lineTo(points[points.length - 1].x, pad.top + h);
        ctx.closePath();
        const grad = ctx.createLinearGradient(0, pad.top, 0, pad.top + h);
        grad.addColorStop(0, 'rgba(82, 196, 26, 0.2)');
        grad.addColorStop(1, 'rgba(82, 196, 26, 0.02)');
        ctx.fillStyle = grad;
        ctx.fill();

        // Line
        ctx.beginPath();
        ctx.strokeStyle = '#52c41a';
        ctx.lineWidth = 2;
        ctx.lineJoin = 'round';
        ctx.lineCap = 'round';
        for (let i = 0; i < points.length; i++) {
          if (i === 0) ctx.moveTo(points[i].x, points[i].y);
          else ctx.lineTo(points[i].x, points[i].y);
        }
        ctx.stroke();

        // Points
        for (let i = 0; i < points.length; i++) {
          ctx.beginPath();
          ctx.arc(points[i].x, points[i].y, 3.5, 0, Math.PI * 2);
          ctx.fillStyle = '#ffffff';
          ctx.fill();
          ctx.strokeStyle = '#52c41a';
          ctx.lineWidth = 2;
          ctx.stroke();
        }
      });
  },

  goBack() {
    const pages = getCurrentPages();
    if (pages.length > 1) {
      wx.navigateBack();
    } else {
      wx.redirectTo({ url: '/pages/mgr/home/home' });
    }
  },

  goBackHome() {
    wx.redirectTo({ url: '/pages/mgr/home/home' });
  }
});
