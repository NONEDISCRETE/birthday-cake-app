// 全局变量
let countdownInterval;
let fireworks = [];
let particles = [];
let canvas, ctx;
let audioInitialized = false;

// 生日日期设置（可修改）
const BIRTHDAY_DATE = new Date('2025-11-14T00:00:00').getTime();

// 祝福语列表
const WISHES = [
     '外滩🐏！🎂',
    '愿你的每一天都充满阳光和快乐！🎂',
    '生日快乐！愿所有美好都围绕着你！🎉',
    '祝你生日快乐，永远年轻美丽！💖',
    '愿你的生日充满惊喜和祝福！🎈',
    '生日快乐！愿你的梦想都能实现！🌟',
    '祝你生日快乐，天天开心！😊',
    '愿你的生日是最特别的一天！🎁',
    '生日快乐！健康幸福永远伴随着你！💝'
];

// 页面加载完成后初始化
document.addEventListener('DOMContentLoaded', function() {
    initializeCountdown();
    initializeFireworks();
    initializeWishButton();
    initializeAudio();
    
    // 页面加载后延迟播放烟花
    setTimeout(launchFireworks, 1000);
    
    // 页面加载后自动显示生日祝福（3秒后）
    setTimeout(showAutomaticWish, 3000);
});

// 初始化倒计时
function initializeCountdown() {
    const countdownElement = document.getElementById('countdown');
    const daysElement = document.getElementById('days');
    const hoursElement = document.getElementById('hours');
    const minutesElement = document.getElementById('minutes');
    const secondsElement = document.getElementById('seconds');
    
    // 更新倒计时函数
    function updateCountdown() {
        const now = new Date().getTime();
        const distance = BIRTHDAY_DATE - now;
        
        // 时间计算
        const days = Math.floor(distance / (1000 * 60 * 60 * 24));
        const hours = Math.floor((distance % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60));
        const minutes = Math.floor((distance % (1000 * 60 * 60)) / (1000 * 60));
        const seconds = Math.floor((distance % (1000 * 60)) / 1000);
        
        // 更新显示
        daysElement.textContent = days.toString().padStart(2, '0');
        hoursElement.textContent = hours.toString().padStart(2, '0');
        minutesElement.textContent = minutes.toString().padStart(2, '0');
        secondsElement.textContent = seconds.toString().padStart(2, '0');
        
        // 如果倒计时结束
        if (distance < 0) {
            clearInterval(countdownInterval);
            countdownElement.innerHTML = '<h2>生日快乐！🎉</h2>';
            // 触发烟花效果
            launchFireworks();
        }
    }
    
    // 立即更新一次
    updateCountdown();
    // 设置定时器，每秒更新一次
    countdownInterval = setInterval(updateCountdown, 1000);
}

// 初始化烟花画布
function initializeFireworks() {
    canvas = document.getElementById('fireworksCanvas');
    ctx = canvas.getContext('2d');
    
    // 设置画布大小
    function resizeCanvas() {
        canvas.width = window.innerWidth;
        canvas.height = window.innerHeight;
    }
    
    resizeCanvas();
    window.addEventListener('resize', resizeCanvas);
    
    // 启动动画循环
    animateFireworks();
}

// 烟花类
class Firework {
    constructor() {
        this.x = Math.random() * canvas.width;
        this.y = canvas.height;
        this.targetY = Math.random() * canvas.height * 0.5;
        this.speed = Math.random() * 3 + 3;
        this.color = `hsl(${Math.random() * 360}, 100%, 50%)`;
        this.size = Math.random() * 3 + 2;
        this.exploded = false;
        this.vx = (Math.random() - 0.5) * 2;
    }
    
    update() {
        if (!this.exploded) {
            this.y -= this.speed;
            this.x += this.vx;
            
            // 检查是否到达目标高度
            if (this.y <= this.targetY) {
                this.explode();
            }
        }
    }
    
    explode() {
        this.exploded = true;
        // 创建粒子
        for (let i = 0; i < 100; i++) {
            particles.push(new Particle(this.x, this.y, this.color));
        }
    }
    
    draw() {
        if (!this.exploded) {
            ctx.fillStyle = this.color;
            ctx.beginPath();
            ctx.arc(this.x, this.y, this.size, 0, Math.PI * 2);
            ctx.fill();
        }
    }
}

// 粒子类
class Particle {
    constructor(x, y, color) {
        this.x = x;
        this.y = y;
        this.vx = (Math.random() - 0.5) * 10;
        this.vy = (Math.random() - 0.5) * 10;
        this.color = color;
        this.size = Math.random() * 3 + 1;
        this.life = 1;
        this.decay = Math.random() * 0.02 + 0.01;
    }
    
    update() {
        this.x += this.vx;
        this.y += this.vy;
        this.vy += 0.3; // 重力
        this.life -= this.decay;
    }
    
    draw() {
        ctx.fillStyle = this.color;
        ctx.globalAlpha = this.life;
        ctx.beginPath();
        ctx.arc(this.x, this.y, this.size, 0, Math.PI * 2);
        ctx.fill();
        ctx.globalAlpha = 1;
    }
    
    isDead() {
        return this.life <= 0;
    }
}

// 烟花动画循环
function animateFireworks() {
    ctx.clearRect(0, 0, canvas.width, canvas.height);
    
    // 更新和绘制烟花
    for (let i = fireworks.length - 1; i >= 0; i--) {
        fireworks[i].update();
        fireworks[i].draw();
        
        if (fireworks[i].exploded) {
            fireworks.splice(i, 1);
        }
    }
    
    // 更新和绘制粒子
    for (let i = particles.length - 1; i >= 0; i--) {
        particles[i].update();
        particles[i].draw();
        
        if (particles[i].isDead()) {
            particles.splice(i, 1);
        }
    }
    
    requestAnimationFrame(animateFireworks);
}

// 发射烟花
function launchFireworks() {
    // 连续发射多个烟花
    for (let i = 0; i < 10; i++) {
        setTimeout(() => {
            fireworks.push(new Firework());
        }, i * 200);
    }
}

// 自动显示生日祝福
function showAutomaticWish() {
    const wishMessage = document.getElementById('wishMessage');
    // 随机选择一条祝福语
    const randomWish = WISHES[Math.floor(Math.random() * WISHES.length)];
    
    // 显示祝福语
    wishMessage.textContent = randomWish;
    wishMessage.classList.add('show');
    
    // 触发烟花效果
    launchFireworks();
    
    // 播放音频
    playAudio();
    
    // 3秒后隐藏祝福语
    setTimeout(() => {
        wishMessage.classList.remove('show');
    }, 3000);
}

// 初始化许愿按钮
function initializeWishButton() {
    const wishButton = document.getElementById('wishButton');
    
    wishButton.addEventListener('click', function() {
        showAutomaticWish();
    });
}

// 初始化音频
function initializeAudio() {
    const audio = document.getElementById('backgroundMusic');
    
    // 添加音频错误处理
    audio.addEventListener('error', function(e) {
        console.log('音频加载错误:', e);
        console.log('错误代码:', audio.error.code);
    });
    
    // 添加音频加载完成事件
    audio.addEventListener('canplaythrough', function() {
        console.log('音频加载完成，可以播放');
    });
    
    // 微信浏览器需要用户交互才能播放音频
    function handleUserInteraction() {
        if (!audioInitialized) {
            console.log('用户首次交互，尝试播放音频');
            playAudio();
            audioInitialized = true;
            
            // 移除事件监听器
            document.removeEventListener('click', handleUserInteraction);
            document.removeEventListener('touchstart', handleUserInteraction);
        }
    }
    
    // 添加用户交互事件监听器
    document.addEventListener('click', handleUserInteraction);
    document.addEventListener('touchstart', handleUserInteraction);
    // 添加键盘事件监听器（兼容更多交互方式）
    document.addEventListener('keydown', handleUserInteraction);
}

// 播放音频
function playAudio() {
    const audio = document.getElementById('backgroundMusic');
    
    // 检查音频是否已加载
    if (audio.readyState === 0) {
        console.log('音频尚未加载，等待加载完成后播放');
        audio.addEventListener('canplaythrough', function playWhenReady() {
            audio.play().catch(error => {
                console.log('音频播放失败:', error);
            });
            audio.removeEventListener('canplaythrough', playWhenReady);
        });
        return;
    }
    
    audio.play().catch(error => {
        console.log('音频播放失败:', error);
        // 尝试设置音量后再次播放
        audio.volume = 0.5;
        setTimeout(() => {
            audio.play().catch(err => {
                console.log('再次尝试播放失败:', err);
            });
        }, 100);
    });
}

// 页面可见性变化时处理音频
document.addEventListener('visibilitychange', function() {
    const audio = document.getElementById('backgroundMusic');
    if (document.hidden) {
        audio.pause();
    } else if (audioInitialized) {
        audio.play().catch(error => {
            console.log('页面可见时播放音频失败:', error);
        });
    }
});