// SharePlate - Core Application Module
const SharePlate = {
    API_BASE: '/shareplate/api',
    currentUser: null,
    
    // ===== API Utilities =====
    async api(endpoint, options = {}) {
        // Wrapper around fetch
        // Automatically adds Content-Type: application/json
        // Handles response parsing
        // On 401, redirect to login
        // Returns parsed JSON
        const url = `${this.API_BASE}${endpoint}`;
        const config = {
            headers: { 'Content-Type': 'application/json' },
            ...options
        };
        try {
            const response = await fetch(url, config);
            if (response.status === 401) {
                window.location.href = 'login.html';
                return;
            }
            if (response.status === 204) return null;
            const data = await response.json();
            if (!response.ok) {
                throw { status: response.status, message: data.error || 'An error occurred' };
            }
            return data;
        } catch (error) {
            if (error.status) throw error;
            console.error('API Error:', error);
            throw { status: 500, message: 'Network error. Please check your connection.' };
        }
    },
    
    async get(endpoint) { return this.api(endpoint); },
    async post(endpoint, data) { return this.api(endpoint, { method: 'POST', body: JSON.stringify(data) }); },
    async put(endpoint, data) { return this.api(endpoint, { method: 'PUT', body: JSON.stringify(data) }); },
    async delete(endpoint) { return this.api(endpoint, { method: 'DELETE' }); },
    
    // ===== Auth =====
    async checkAuth() {
        try {
            this.currentUser = await this.get('/auth/me');
            return this.currentUser;
        } catch (e) {
            window.location.href = 'login.html';
        }
    },
    
    async logout() {
        try {
            await this.post('/auth/logout');
        } finally {
            window.location.href = 'login.html';
        }
    },
    
    // ===== Toast Notifications =====
    showToast(message, type = 'success', duration = 4000) {
        // Create toast container if not exists
        let container = document.getElementById('toast-container');
        if (!container) {
            container = document.createElement('div');
            container.id = 'toast-container';
            container.className = 'toast-container';
            document.body.appendChild(container);
        }
        
        const toast = document.createElement('div');
        toast.className = `toast toast-${type}`;
        const icons = { success: 'check-circle', error: 'x-circle', warning: 'alert-triangle', info: 'info' };
        toast.innerHTML = `
            <i data-lucide="${icons[type] || 'info'}"></i>
            <span>${this.escapeHtml(message)}</span>
            <button class="toast-close" onclick="this.parentElement.remove()">
                <i data-lucide="x"></i>
            </button>
        `;
        container.appendChild(toast);
        if (typeof lucide !== 'undefined') lucide.createIcons();
        setTimeout(() => toast.classList.add('toast-visible'), 10);
        setTimeout(() => {
            toast.classList.remove('toast-visible');
            setTimeout(() => toast.remove(), 300);
        }, duration);
    },
    
    success(msg) { this.showToast(msg, 'success'); },
    error(msg) { this.showToast(msg, 'error'); },
    warning(msg) { this.showToast(msg, 'warning'); },
    info(msg) { this.showToast(msg, 'info'); },
    
    // ===== Modal =====
    showModal(title, content, actions = []) {
        // Create modal with overlay
        // title: string
        // content: HTML string
        // actions: [{label, class, onClick}]
        let overlay = document.getElementById('modal-overlay');
        if (overlay) overlay.remove();
        
        overlay = document.createElement('div');
        overlay.id = 'modal-overlay';
        overlay.className = 'modal-overlay';
        
        const actionsHtml = actions.map((a, i) => 
            `<button class="btn ${a.class || 'btn-secondary'}" id="modal-action-${i}">${a.label}</button>`
        ).join('');
        
        overlay.innerHTML = `
            <div class="modal">
                <div class="modal-header">
                    <h3>${this.escapeHtml(title)}</h3>
                    <button class="btn btn-ghost btn-icon modal-close-btn">
                        <i data-lucide="x"></i>
                    </button>
                </div>
                <div class="modal-body">${content}</div>
                <div class="modal-footer">${actionsHtml}</div>
            </div>
        `;
        document.body.appendChild(overlay);
        
        // Bind close
        overlay.querySelector('.modal-close-btn').onclick = () => this.closeModal();
        overlay.onclick = (e) => { if (e.target === overlay) this.closeModal(); };
        
        // Bind actions
        actions.forEach((a, i) => {
            const btn = document.getElementById(`modal-action-${i}`);
            if (btn && a.onClick) btn.onclick = a.onClick;
        });
        
        if (typeof lucide !== 'undefined') lucide.createIcons();
        setTimeout(() => overlay.classList.add('modal-visible'), 10);
        return overlay;
    },
    
    closeModal() {
        const overlay = document.getElementById('modal-overlay');
        if (overlay) {
            overlay.classList.remove('modal-visible');
            setTimeout(() => overlay.remove(), 300);
        }
    },
    
    // ===== Confirmation Dialog =====
    confirm(message, onConfirm, title = 'Confirm Action') {
        this.showModal(title, `
            <div class="confirm-content">
                <div class="confirm-icon">
                    <i data-lucide="alert-triangle"></i>
                </div>
                <p>${this.escapeHtml(message)}</p>
            </div>
        `, [
            { label: 'Cancel', class: 'btn-secondary', onClick: () => this.closeModal() },
            { label: 'Confirm', class: 'btn-danger', onClick: () => { this.closeModal(); onConfirm(); } }
        ]);
    },
    
    // ===== Loading =====
    showLoading(container) {
        if (typeof container === 'string') container = document.querySelector(container);
        if (container) {
            container.innerHTML = `
                <div class="loading-state">
                    <div class="spinner"></div>
                    <p>Loading...</p>
                </div>
            `;
        }
    },
    
    hideLoading(container) {
        if (typeof container === 'string') container = document.querySelector(container);
        if (container) {
            const loader = container.querySelector('.loading-state');
            if (loader) loader.remove();
        }
    },
    
    // ===== Empty State =====
    showEmptyState(container, icon, message, actionLabel, actionCallback) {
        if (typeof container === 'string') container = document.querySelector(container);
        if (container) {
            container.innerHTML = `
                <div class="empty-state">
                    <div class="empty-state-icon"><i data-lucide="${icon}"></i></div>
                    <h3>${this.escapeHtml(message)}</h3>
                    ${actionLabel ? `<button class="btn btn-primary empty-action">${actionLabel}</button>` : ''}
                </div>
            `;
            if (typeof lucide !== 'undefined') lucide.createIcons();
            if (actionCallback) {
                const btn = container.querySelector('.empty-action');
                if (btn) btn.onclick = actionCallback;
            }
        }
    },
    
    // ===== Pagination =====
    renderPagination(container, currentPage, totalPages, onPageChange) {
        if (typeof container === 'string') container = document.querySelector(container);
        if (!container || totalPages <= 1) { if (container) container.innerHTML = ''; return; }
        
        let html = '<div class="pagination">';
        html += `<button class="btn btn-ghost btn-sm" ${currentPage <= 1 ? 'disabled' : ''} data-page="${currentPage-1}"><i data-lucide="chevron-left"></i></button>`;
        
        for (let i = 1; i <= totalPages; i++) {
            if (totalPages > 7 && i > 2 && i < totalPages - 1 && Math.abs(i - currentPage) > 1) {
                if (i === 3 || i === totalPages - 2) html += '<span class="pagination-dots">...</span>';
                continue;
            }
            html += `<button class="btn btn-sm ${i === currentPage ? 'btn-primary' : 'btn-ghost'}" data-page="${i}">${i}</button>`;
        }
        
        html += `<button class="btn btn-ghost btn-sm" ${currentPage >= totalPages ? 'disabled' : ''} data-page="${currentPage+1}"><i data-lucide="chevron-right"></i></button>`;
        html += '</div>';
        container.innerHTML = html;
        
        container.querySelectorAll('[data-page]').forEach(btn => {
            btn.addEventListener('click', () => {
                const page = parseInt(btn.dataset.page);
                if (page >= 1 && page <= totalPages) onPageChange(page);
            });
        });
        if (typeof lucide !== 'undefined') lucide.createIcons();
    },
    
    // ===== Badge Helper =====
    statusBadge(status) {
        const statusMap = {
            'AVAILABLE': 'available', 'PARTIALLY_ALLOCATED': 'assigned',
            'FULLY_ALLOCATED': 'approved', 'EXPIRED': 'expired', 'WITHDRAWN': 'withdrawn',
            'PENDING': 'pending', 'APPROVED': 'approved', 'REJECTED': 'rejected',
            'CANCELLED': 'cancelled', 'FULFILLED': 'delivered',
            'ASSIGNED': 'assigned', 'ACCEPTED': 'approved', 'PICKED_UP': 'picked-up',
            'DELIVERED': 'delivered', 'FAILED': 'failed', 'DECLINED': 'rejected',
            'ACTIVE': 'approved', 'INACTIVE': 'cancelled', 'SUSPENDED': 'rejected',
            'BUSY': 'assigned', 'OFFLINE': 'cancelled'
        };
        const cls = statusMap[status] || 'pending';
        const display = status ? status.replace(/_/g, ' ') : 'UNKNOWN';
        return `<span class="badge badge-${cls}">${display}</span>`;
    },
    
    // ===== Date Formatting =====
    formatDate(dateStr) {
        if (!dateStr) return '—';
        const d = new Date(dateStr);
        return d.toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
    },
    
    formatDateTime(dateStr) {
        if (!dateStr) return '—';
        const d = new Date(dateStr);
        return d.toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' });
    },
    
    formatRelativeTime(dateStr) {
        if (!dateStr) return '';
        const d = new Date(dateStr);
        const now = new Date();
        const diff = now - d;
        const mins = Math.floor(diff / 60000);
        if (mins < 1) return 'Just now';
        if (mins < 60) return `${mins}m ago`;
        const hours = Math.floor(mins / 60);
        if (hours < 24) return `${hours}h ago`;
        const days = Math.floor(hours / 24);
        if (days < 30) return `${days}d ago`;
        return this.formatDate(dateStr);
    },
    
    // ===== XSS Prevention =====
    escapeHtml(str) {
        if (!str) return '';
        const div = document.createElement('div');
        div.textContent = str;
        return div.innerHTML;
    },
    
    // ===== Sidebar =====
    initSidebar(role) {
        // Build sidebar navigation based on role
        const sidebar = document.getElementById('sidebar');
        if (!sidebar) return;
        
        const navItems = {
            ADMIN: [
                { icon: 'layout-dashboard', label: 'Dashboard', href: 'dashboard.html' },
                { icon: 'package', label: 'Donations', href: 'donations.html' },
                { icon: 'clipboard-list', label: 'Requests', href: 'requests.html' },
                { icon: 'truck', label: 'Deliveries', href: 'deliveries.html' },
                { icon: 'heart-handshake', label: 'Donors', href: 'admin.html?tab=donors' },
                { icon: 'building-2', label: 'NGOs', href: 'admin.html?tab=ngos' },
                { icon: 'users', label: 'Volunteers', href: 'admin.html?tab=volunteers' },
                { icon: 'activity', label: 'Activity Logs', href: 'admin.html?tab=logs' },
                { icon: 'database', label: 'DB Overview', href: 'db-overview.html' },
                { icon: 'user', label: 'Profile', href: 'profile.html' }
            ],
            DONOR: [
                { icon: 'layout-dashboard', label: 'Dashboard', href: 'dashboard.html' },
                { icon: 'package', label: 'My Donations', href: 'donations.html' },
                { icon: 'clipboard-list', label: 'Requests', href: 'requests.html' },
                { icon: 'truck', label: 'Deliveries', href: 'deliveries.html' },
                { icon: 'user', label: 'Profile', href: 'profile.html' }
            ],
            NGO: [
                { icon: 'layout-dashboard', label: 'Dashboard', href: 'dashboard.html' },
                { icon: 'search', label: 'Browse Donations', href: 'donations.html' },
                { icon: 'clipboard-list', label: 'My Requests', href: 'requests.html' },
                { icon: 'truck', label: 'Deliveries', href: 'deliveries.html' },
                { icon: 'user', label: 'Profile', href: 'profile.html' }
            ],
            VOLUNTEER: [
                { icon: 'layout-dashboard', label: 'Dashboard', href: 'dashboard.html' },
                { icon: 'truck', label: 'My Deliveries', href: 'deliveries.html' },
                { icon: 'user', label: 'Profile', href: 'profile.html' }
            ]
        };
        
        const items = navItems[role] || navItems.DONOR;
        const currentPage = window.location.pathname.split('/').pop();
        
        sidebar.innerHTML = `
            <div class="sidebar-header">
                <div class="sidebar-logo">
                    <i data-lucide="leaf"></i>
                    <span>SharePlate</span>
                </div>
            </div>
            <nav class="sidebar-nav">
                ${items.map(item => `
                    <a href="${item.href}" class="sidebar-nav-item ${currentPage === item.href.split('?')[0] ? 'active' : ''}">
                        <i data-lucide="${item.icon}"></i>
                        <span>${item.label}</span>
                    </a>
                `).join('')}
            </nav>
            <div class="sidebar-footer">
                <div class="sidebar-user">
                    <div class="avatar">${this.currentUser ? this.currentUser.fullName.charAt(0).toUpperCase() : 'U'}</div>
                    <div class="sidebar-user-info">
                        <div class="sidebar-user-name">${this.currentUser ? this.escapeHtml(this.currentUser.fullName) : 'User'}</div>
                        <div class="sidebar-user-role">${role}</div>
                    </div>
                </div>
            </div>
        `;
        if (typeof lucide !== 'undefined') lucide.createIcons();
    },
    
    // ===== Topbar =====
    initTopbar() {
        const topbar = document.getElementById('topbar');
        if (!topbar) return;
        
        topbar.innerHTML = `
            <button class="btn btn-ghost btn-icon sidebar-toggle" id="sidebarToggle">
                <i data-lucide="menu"></i>
            </button>
            <div class="topbar-search">
                <i data-lucide="search"></i>
                <input type="text" placeholder="Search..." class="form-input">
            </div>
            <div class="topbar-actions">
                <button class="btn btn-ghost btn-icon">
                    <i data-lucide="bell"></i>
                </button>
                <div class="profile-dropdown">
                    <button class="profile-trigger btn btn-ghost" id="profileTrigger">
                        <div class="avatar avatar-sm">${this.currentUser ? this.currentUser.fullName.charAt(0).toUpperCase() : 'U'}</div>
                        <span class="profile-name">${this.currentUser ? this.escapeHtml(this.currentUser.fullName) : ''}</span>
                        <i data-lucide="chevron-down"></i>
                    </button>
                    <div class="profile-menu" id="profileMenu">
                        <a href="profile.html" class="profile-menu-item">
                            <i data-lucide="user"></i> Profile
                        </a>
                        <div class="divider"></div>
                        <a href="#" class="profile-menu-item" onclick="SharePlate.logout(); return false;">
                            <i data-lucide="log-out"></i> Logout
                        </a>
                    </div>
                </div>
            </div>
        `;
        
        // Toggle sidebar
        document.getElementById('sidebarToggle')?.addEventListener('click', () => {
            document.querySelector('.app-container')?.classList.toggle('sidebar-collapsed');
        });
        
        // Profile dropdown toggle
        document.getElementById('profileTrigger')?.addEventListener('click', (e) => {
            e.stopPropagation();
            document.getElementById('profileMenu')?.classList.toggle('show');
        });
        
        document.addEventListener('click', () => {
            document.getElementById('profileMenu')?.classList.remove('show');
        });
        
        if (typeof lucide !== 'undefined') lucide.createIcons();
    },
    
    // ===== Initialize Authenticated Page =====
    async initPage(requiredRoles = null) {
        const user = await this.checkAuth();
        if (!user) return null;
        
        if (requiredRoles && !requiredRoles.includes(user.role)) {
            window.location.href = 'dashboard.html';
            return null;
        }
        
        this.initSidebar(user.role);
        this.initTopbar();
        
        return user;
    },
    
    // ===== Table Render Helper =====
    renderTable(containerId, columns, rows, actions = null) {
        const container = document.getElementById(containerId);
        if (!container) return;
        
        if (!rows || rows.length === 0) {
            this.showEmptyState(`#${containerId}`, 'inbox', 'No records found');
            return;
        }
        
        let html = '<div class="table-container"><table class="data-table"><thead><tr>';
        columns.forEach(col => { html += `<th>${col.label}</th>`; });
        if (actions) html += '<th>Actions</th>';
        html += '</tr></thead><tbody>';
        
        rows.forEach(row => {
            html += '<tr>';
            columns.forEach(col => {
                const val = col.render ? col.render(row) : (row[col.key] || '—');
                html += `<td>${val}</td>`;
            });
            if (actions) {
                html += `<td class="table-actions">${actions(row)}</td>`;
            }
            html += '</tr>';
        });
        
        html += '</tbody></table></div>';
        container.innerHTML = html;
        if (typeof lucide !== 'undefined') lucide.createIcons();
    }
};
