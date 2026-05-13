# WeChat Mini Program Agent Skills v2.0

## 📋 已安装技能 (9)

### ⭐ workflow-orchestrator (NEW - 工作流编排器)
- **触发词:** complete feature, full stack, end to end, 完整功能, 全栈
- **描述:** 自动编排多个技能完成复杂任务
- **预设工作流:**
  - 完整 CRUD 功能 (列表+表单+详情+后端)
  - 电商小程序 (商品+订单+购物车)
  - 内容发布平台 (动态+评论+点赞)
  - 个人工具应用 (待办事项等)
  - 预约服务平台 (预约+排班)

### init-project-architecture
- **触发词:** new project, create miniprogram, initialize, scaffold project
- **描述:** Initializes WeChat Mini Program global architecture with custom navigation bar calculations.

### adaptive-color-system
- **触发词:** color scheme, theme, design system, color palette, 配色, 主题
- **描述:** Generates professional color schemes based on project type with dark mode support.

### generate-mock-data
- **触发词:** mock data, demo data, test data, placeholder, 演示数据
- **描述:** Generates realistic mock data with Chinese context and proper placeholder images.

### generate-page
- **触发词:** create page, add page, new page, build page, 创建页面
- **描述:** Generates complete WeChat Mini Program pages with proper scroll-view usage, color schemes, and placeholder images.

### generate-cloud-function
- **触发词:** cloud function, backend, API, server, 云函数
- **描述:** Generates complete cloud functions with proper security, validation, and error handling.

### database-schema-design
- **触发词:** database, schema, collection, data model, 数据库
- **描述:** Designs optimized database schemas with proper indexes, permissions, and relationships.

### performance-optimizer
- **触发词:** slow, laggy, performance, optimize, freeze, 卡顿, 优化
- **描述:** Analyzes and fixes performance issues including setData optimization and list virtualization.

### diagnose-and-fix
- **触发词:** error, bug, not working, broken, 报错, 错误
- **描述:** Intelligently diagnoses errors and provides targeted fixes.

## 🎯 核心特性

### 🔗 工作流编排 (NEW!)
**自动化端到端开发:**
- 智能识别用户意图
- 自动选择和排序技能
- 确保数据和命名一致性
- 生成完整可用的功能模块

**示例:**
```
用户: "创建一个完整的文章管理功能"

Agent 自动执行:
1. ✅ 选择科技风配色
2. ✅ 设计 posts 数据库
3. ✅ 生成 CRUD 云函数
4. ✅ 创建演示数据 (30条)
5. ✅ 构建列表页 (虚拟滚动)
6. ✅ 构建表单页 (内容审核)
7. ✅ 构建详情页 (评论功能)

结果: 12个文件,开箱即用!
```

### 1. 智能配色系统
- 6 套专业配色方案(科技/电商/金融/教育/社交/健康)
- 完整设计令牌(颜色/间距/字体/阴影)
- 暗色模式自动适配

### 2. 演示数据生成
- Picsum Photos - 风景物品占位图
- Pravatar - 真实人物头像(70+)
- UI Avatars - 中文名字头像
- 真实中文场景数据模板

### 3. 现代化最佳实践
- 禁用废弃 API(wx.getSystemInfo → wx.getWindowInfo)
- scroll-view 完整配置(enhanced + show-scrollbar)
- 强制 SVG 图标(禁止文本 emoji)
- 云函数安全规范(服务端获取 openid)

## 💡 使用示例

**用户:** "创建一个电商首页"
**Agent 自动:**
- 应用电商配色方案(橙红渐变)
- 生成商品列表演示数据
- 使用 Picsum 占位图
- 配置 scroll-view 虚拟滚动
- 添加下拉刷新和上拉加载

**用户:** "性能优化,感觉有点卡"
**Agent 自动:**
- 检测 setData 调用频率
- 分析数据传输大小
- 检查列表虚拟滚动
- 提供针对性修复方案

## 📁 目录结构

```
.agent/skills/
├── README.md
├── init-project-architecture/
│   └── SKILL.md
├── adaptive-color-system/
│   └── SKILL.md
├── generate-mock-data/
│   └── SKILL.md
├── generate-page/
│   └── SKILL.md
├── generate-cloud-function/
│   └── SKILL.md
├── database-schema-design/
│   └── SKILL.md
├── performance-optimizer/
│   └── SKILL.md
└── diagnose-and-fix/
    └── SKILL.md
```

## 🔄 更新日志

### v2.0 (Current)
- ✅ 移除所有模板和示例文件
- ✅ 新增 adaptive-color-system 技能
- ✅ 新增 generate-mock-data 技能
- ✅ 所有技能优化为简洁描述
- ✅ 体积减少 90%

### v1.0
- 初始版本(包含大量模板)

## 📖 使用指南

技能会根据用户的关键词自动触发,无需手动选择。Agent 会:

1. **识别意图** - 匹配触发词
2. **调用技能** - 读取 SKILL.md
3. **动态生成** - 根据描述创建代码
4. **应用规范** - 自动应用最佳实践

## 🎨 配色方案预览

| 方案 | 主色 | 适用场景 |
|-----|------|---------|
| 科技/SaaS | #667eea → #764ba2 | 技术产品 |
| 电商/零售 | #ff6b6b → #feca57 | 购物平台 |
| 金融/商务 | #2c3e50 → #3498db | 企业服务 |
| 教育/工具 | #06d6a0 → #118ab2 | 在线教育 |
| 社交/娱乐 | #f72585 → #7209b7 | 社交应用 |
| 健康/生活 | #38b000 → #70e000 | 健康管理 |

## 🖼️ 占位图服务

| 服务 | 用途 | URL 示例 |
|-----|------|---------|
| Picsum | 风景/物品 | https://picsum.photos/400/300?random=1 |
| Pravatar | 真实头像 | https://i.pravatar.cc/150?img=12 |
| UI Avatars | 文字头像 | https://ui-avatars.com/api/?name=张三 |

## ⚡ 性能优化

Agent 会自动检测并修复:
- setData 频繁调用
- 数据传输过大
- 列表未虚拟滚动
- 图片未懒加载
- 缺少防抖节流

## 🔒 安全规范

Agent 强制执行:
- 服务端获取 openid(不信任前端)
- 数据库权限验证
- 输入数据校验
- 内容安全检测
- 错误统一处理

## 📚 相关资源

- [微信小程序官方文档](https://developers.weixin.qq.com/miniprogram/dev/framework/)
- [云开发文档](https://developers.weixin.qq.com/miniprogram/dev/wxcloud/basis/getting-started.html)
- [设计指南](https://developers.weixin.qq.com/miniprogram/design/)

---

**Version:** 2.0  
**Last Updated:** 2026-05-10  
**Total Skills:** 9  
**Optimized:** Yes ✅
