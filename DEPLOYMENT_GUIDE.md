# 生日蛋糕网页应用部署指南

## 项目概述

这是一个交互式生日蛋糕网页应用，包含以下功能：
- 🎂 精美的生日蛋糕视觉效果
- 🎆 烟花动画效果
- ⏰ 倒计时功能
- ✨ 许愿按钮和祝福语
- 🎵 背景音乐（兼容微信浏览器）
- 📱 响应式设计，适配移动设备

## 本地测试

项目已在本地启动，可以通过以下地址访问：
`http://localhost:8000`

## 部署到公网

### 方法一：GitHub Pages

1. **创建GitHub仓库**
   - 登录GitHub，创建一个新的仓库
   - 仓库名建议使用：`birthday-cake-app`

2. **推送代码到GitHub**
   ```bash
   # 添加远程仓库
   git remote add origin https://github.com/your-username/birthday-cake-app.git
   
   # 推送代码
   git push -u origin master
   ```

3. **启用GitHub Pages**
   - 进入仓库设置
   - 找到"Pages"选项
   - 选择"main"分支作为源
   - 点击"Save"
   - 等待几分钟，GitHub Pages将部署您的网站

4. **访问部署后的网站**
   - 网站地址格式：`https://your-username.github.io/birthday-cake-app/`

### 方法二：Vercel

1. **安装Vercel CLI**
   ```bash
   npm install -g vercel
   ```

2. **登录Vercel**
   ```bash
   vercel login
   ```

3. **部署项目**
   ```bash
   # 在项目根目录执行
   vercel
   ```

4. **配置部署**
   - 按照提示选择项目名称和配置
   - 部署完成后，Vercel将提供一个公开URL

### 方法三：Netlify

1. **登录Netlify**
   - 访问 https://app.netlify.com/
   - 使用GitHub账号登录

2. **创建新站点**
   - 点击"New site from Git"
   - 选择GitHub仓库
   - 配置构建命令（留空）和发布目录（留空）
   - 点击"Deploy site"

3. **访问部署后的网站**
   - Netlify将自动分配一个URL，如：`https://random-name.netlify.app/`

## 微信浏览器兼容性说明

1. **音频播放**
   - 微信浏览器要求用户首次交互后才能播放音频
   - 项目已实现：用户点击页面任意位置后自动播放背景音乐

2. **动画效果**
   - 所有动画使用CSS和Canvas实现，兼容微信浏览器
   - 确保在微信开发者工具中测试

## 自定义配置

### 修改生日日期
在`script.js`文件中修改以下行：
```javascript
const BIRTHDAY_DATE = new Date('2024-12-31T00:00:00').getTime();
```

### 添加自定义祝福语
在`script.js`文件中的`WISHES`数组中添加新的祝福语：
```javascript
const WISHES = [
    '愿你的每一天都充满阳光和快乐！🎂',
    '生日快乐！愿所有美好都围绕着你！🎉',
    // 添加更多祝福语
];
```

### 修改背景音乐
在`index.html`文件中修改音频源：
```html
<audio id="backgroundMusic" loop>
    <source src="your-music-url.mp3" type="audio/mpeg">
    您的浏览器不支持音频播放
</audio>
```

## 技术栈

- **HTML5** - 页面结构
- **CSS3** - 样式和动画
- **JavaScript** - 交互和逻辑
- **Canvas API** - 烟花动画

## 浏览器兼容性

- ✅ Chrome/Edge 90+
- ✅ Firefox 88+
- ✅ Safari 14+
- ✅ 微信浏览器
- ✅ 主流移动浏览器

## 联系方式

如果部署过程中遇到问题，请参考各平台的官方文档或寻求技术支持。