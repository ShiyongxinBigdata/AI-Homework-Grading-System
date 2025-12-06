/**
 * AI智能作业批改系统 - 产品原型交互脚本
 */

document.addEventListener('DOMContentLoaded', function() {
    
    // 初始化：显示默认Tab
    showScreens('student-mobile');
    
    // Tab切换事件
    document.querySelectorAll('.proto-tab').forEach(tab => {
        tab.addEventListener('click', function() {
            // 移除所有active
            document.querySelectorAll('.proto-tab').forEach(t => t.classList.remove('active'));
            // 添加当前active
            this.classList.add('active');
            // 显示对应内容
            const target = this.dataset.target;
            showScreens(target);
        });
    });
    
    // 角色卡片点击
    document.querySelectorAll('.role-card').forEach(card => {
        card.addEventListener('click', function() {
            const parent = this.closest('.role-selector');
            parent.querySelectorAll('.role-card').forEach(c => c.classList.remove('active'));
            this.classList.add('active');
        });
    });
    
    // 分段控制器点击
    document.querySelectorAll('.segment-item').forEach(item => {
        item.addEventListener('click', function() {
            const parent = this.closest('.segment-control');
            parent.querySelectorAll('.segment-item').forEach(i => i.classList.remove('active'));
            this.classList.add('active');
        });
    });
    
    // TabBar点击
    document.querySelectorAll('.tab-item').forEach(item => {
        item.addEventListener('click', function() {
            const parent = this.closest('.tab-bar');
            parent.querySelectorAll('.tab-item').forEach(i => i.classList.remove('active'));
            this.classList.add('active');
        });
    });
    
    // PC菜单点击
    document.querySelectorAll('.pc-menu-item').forEach(item => {
        item.addEventListener('click', function() {
            const parent = this.closest('.pc-sidebar');
            parent.querySelectorAll('.pc-menu-item').forEach(i => i.classList.remove('active'));
            this.classList.add('active');
        });
    });
});

/**
 * 显示指定的界面组
 * @param {string} target - 目标界面组ID
 */
function showScreens(target) {
    // 隐藏所有界面组
    document.querySelectorAll('.screen-group').forEach(group => {
        group.classList.add('hidden');
    });
    // 显示目标界面组
    const targetGroup = document.getElementById(target);
    if (targetGroup) {
        targetGroup.classList.remove('hidden');
    }
}

/**
 * 模拟提交动画
 */
function simulateSubmit() {
    const btn = event.target;
    btn.disabled = true;
    btn.innerHTML = '<i class="fas fa-spinner fa-spin"></i> 提交中...';
    
    setTimeout(() => {
        btn.disabled = false;
        btn.innerHTML = '<i class="fas fa-check"></i> 提交成功';
        btn.style.background = 'var(--success)';
    }, 1500);
}

/**
 * 模拟上传图片
 */
function simulateUpload() {
    const grid = document.querySelector('.image-grid');
    if (!grid) return;
    
    const thumb = document.createElement('div');
    thumb.className = 'image-thumb';
    thumb.innerHTML = `
        <div style="width:100%;height:100%;background:var(--gradient-3);display:flex;align-items:center;justify-content:center;color:white;">
            <i class="fas fa-image"></i>
        </div>
        <span class="image-remove"><i class="fas fa-times"></i></span>
    `;
    grid.appendChild(thumb);
    
    // 删除图片
    thumb.querySelector('.image-remove').addEventListener('click', function(e) {
        e.stopPropagation();
        thumb.remove();
    });
}

