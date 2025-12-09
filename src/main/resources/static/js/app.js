const API_BASE = '/api';
const state = {
    token: localStorage.getItem('token'),
    username: localStorage.getItem('username'),
    role: localStorage.getItem('role'),
    programs: []
};

const elements = {
    authSection: document.getElementById('authSection'),
    dashboard: document.getElementById('dashboard'),
    loginForm: document.getElementById('loginForm'),
    registerForm: document.getElementById('registerForm'),
    filterForm: document.getElementById('filterForm'),
    programForm: document.getElementById('programForm'),
    resetFormBtn: document.getElementById('resetFormBtn'),
    logoutBtn: document.getElementById('logoutBtn'),
    currentUser: document.getElementById('currentUser'),
    currentRole: document.getElementById('currentRole'),
    programTable: document.getElementById('programTable'),
    editorPanel: document.getElementById('editorPanel'),
    userTable: document.getElementById('userTable'),
    adminPanel: document.getElementById('adminPanel'),
    statUsers: document.getElementById('statUsers'),
    statWait: document.getElementById('statWait'),
    statPrograms: document.getElementById('statPrograms'),
    statLive: document.getElementById('statLive'),
    statRating: document.getElementById('statRating'),
    statUpcoming: document.getElementById('statUpcoming'),
    statCategory: document.getElementById('statCategory')
};

let ratingChart;
let categoryChart;

function init() {
    elements.loginForm?.addEventListener('submit', onLogin);
    elements.registerForm?.addEventListener('submit', onRegister);
    elements.filterForm?.addEventListener('submit', (e) => {
        e.preventDefault();
        const formData = new FormData(elements.filterForm);
        // Очищаем пустые значения перед отправкой
        for (const [key, value] of formData.entries()) {
            if (!value || (typeof value === 'string' && value.trim() === '')) {
                formData.delete(key);
            }
        }
        loadPrograms(formData);
    });
    elements.programForm?.addEventListener('submit', onSaveProgram);
    elements.resetFormBtn?.addEventListener('click', resetProgramForm);
    elements.programTable?.addEventListener('click', onProgramTableClick);
    elements.logoutBtn?.addEventListener('click', logout);
    
    // Обработчик кнопки очистки фильтров
    document.getElementById('clearFiltersBtn')?.addEventListener('click', () => {
        if (elements.filterForm) {
            elements.filterForm.reset();
            const qInput = elements.filterForm.querySelector('input[name="q"]');
            const categoryInput = elements.filterForm.querySelector('input[name="category"]');
            if (qInput) qInput.value = '';
            if (categoryInput) categoryInput.value = '';
            loadPrograms();
        }
    });

    if (state.token) {
        switchToDashboard();
    }
}

async function onLogin(e) {
    e.preventDefault();
    const payload = Object.fromEntries(new FormData(elements.loginForm));
    try {
        const response = await fetch(`${API_BASE}/auth/login`, {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(payload)
        });
        if (!response.ok) throw await response.json();
        const data = await response.json();
        saveSession(data);
        notify('Вы успешно вошли в систему');
        switchToDashboard();
    } catch (error) {
        handleError(error);
    }
}

async function onRegister(e) {
    e.preventDefault();
    const payload = Object.fromEntries(new FormData(elements.registerForm));
    try {
        const response = await fetch(`${API_BASE}/auth/register`, {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(payload)
        });
        if (!response.ok) throw await response.json();
        const data = await response.json();
        saveSession(data);
        notify('Регистрация прошла успешно');
        switchToDashboard();
    } catch (error) {
        handleError(error);
    }
}

async function onSaveProgram(e) {
    e.preventDefault();
    const formData = new FormData(elements.programForm);
    const payload = Object.fromEntries(formData);
    payload.durationMinutes = Number(payload.durationMinutes);
    payload.rating = Number(payload.rating);
    payload.liveBroadcast = formData.get('liveBroadcast') === 'on';
    payload.startTime = new Date(payload.startTime).toISOString();

    const id = payload.id;
    delete payload.id;

    try {
        const method = id ? 'PUT' : 'POST';
        const endpoint = id ? `${API_BASE}/programs/${id}` : `${API_BASE}/programs`;
        await apiFetch(endpoint, {
            method,
            body: JSON.stringify(payload)
        });
        notify('Данные сохранены');
        resetProgramForm();
        // Перезагружаем программы с текущими фильтрами, если они есть, иначе все программы
        if (elements.filterForm) {
            const formData = new FormData(elements.filterForm);
            let hasFilters = false;
            for (const [key, value] of formData.entries()) {
                if (value && value.trim() !== '' && (key === 'q' || key === 'category')) {
                    hasFilters = true;
                    break;
                }
            }
            if (hasFilters) {
                loadPrograms(formData);
            } else {
                loadPrograms();
            }
        } else {
            loadPrograms();
        }
    } catch (error) {
        handleError(error);
    }
}

function resetProgramForm() {
    elements.programForm.reset();
    elements.programForm.querySelector('input[name="id"]').value = '';
}

async function loadPrograms(formData = null) {
    if (!state.token) {
        console.warn('Токен отсутствует, загрузка программ невозможна');
        renderPrograms([]);
        return;
    }
    
    let url = `${API_BASE}/programs`;
    
    // Если передан formData, обрабатываем параметры фильтрации
    if (formData) {
        const params = new URLSearchParams(formData);
        // Удаляем пустые параметры
        for (const [key, value] of params.entries()) {
            if (!value || value.trim() === '') {
                params.delete(key);
            }
        }
        const queryString = params.toString();
        if (queryString) {
            url = `${API_BASE}/programs?${queryString}`;
        }
    }
    
    try {
        console.log('Загрузка программ из:', url);
        const programs = await apiFetch(url);
        console.log('Получено программ:', programs?.length || 0);
        state.programs = programs || [];
        renderPrograms(state.programs);
        // Вызываем updateRatingChart с обработкой ошибок
        try {
            updateRatingChart(state.programs);
            updateCategoryChart(state.programs);
        } catch (chartError) {
            console.error('Ошибка при обновлении графика (не критично):', chartError);
        }
    } catch (error) {
        console.error('Ошибка при загрузке программ:', error);
        handleError(error);
        // Показываем пустую таблицу при ошибке
        renderPrograms([]);
        // Пытаемся очистить график даже при ошибке
        try {
            updateRatingChart([]);
            updateCategoryChart([]);
        } catch (chartError) {
            // Игнорируем ошибки графика
        }
    }
}

function renderPrograms(programs) {
    if (!elements.programTable) return;
    
    if (!programs || programs.length === 0) {
        elements.programTable.innerHTML = `
            <tr>
                <td colspan="8" style="text-align: center; padding: 2rem;">
                    Программы не найдены. Добавьте программы через форму редактирования.
                </td>
            </tr>
        `;
        return;
    }
    
    elements.programTable.innerHTML = programs.map((program, index) => {
        const isUpcoming = new Date(program.startTime) > new Date();
        const isLive = program.liveBroadcast && !isUpcoming;
        return `
        <tr>
            <td><strong>${program.title}</strong></td>
            <td><span class="category-tag">${program.category}</span></td>
            <td>${program.host}</td>
            <td>${formatDate(program.startTime)}</td>
            <td>${program.durationMinutes} мин</td>
            <td><span class="rating-badge">${program.rating.toFixed(1)} ⭐</span></td>
            <td>${isLive ? '<span class="live-badge">🔴 В ЭФИРЕ</span>' : (program.liveBroadcast ? 'Да' : 'Нет')}</td>
            <td>
                ${canEdit() ? `
                    <button data-action="edit" data-index="${index}" style="margin-right: 0.5rem;">Изменить</button>
                    <button class="ghost" data-action="delete" data-id="${program.id}">Удалить</button>
                ` : '—'}
            </td>
        </tr>
        `;
    }).join('');
}

function onProgramTableClick(event) {
    const button = event.target.closest('button');
    if (!button) return;
    const action = button.dataset.action;
    if (action === 'edit') {
        const program = state.programs[Number(button.dataset.index)];
        fillProgramForm(program);
    }
    if (action === 'delete') {
        deleteProgram(button.dataset.id);
    }
}

function fillProgramForm(program) {
    elements.programForm.querySelector('input[name="id"]').value = program.id;
    elements.programForm.querySelector('input[name="title"]').value = program.title;
    elements.programForm.querySelector('input[name="category"]').value = program.category;
    elements.programForm.querySelector('input[name="host"]').value = program.host;
    elements.programForm.querySelector('input[name="startTime"]').value = program.startTime.substring(0, 16);
    elements.programForm.querySelector('input[name="durationMinutes"]').value = program.durationMinutes;
    elements.programForm.querySelector('input[name="rating"]').value = program.rating;
    elements.programForm.querySelector('textarea[name="description"]').value = program.description ?? '';
    elements.programForm.querySelector('input[name="liveBroadcast"]').checked = program.liveBroadcast;
}

async function deleteProgram(id) {
    if (!confirm('Удалить программу?')) return;
    try {
        await apiFetch(`${API_BASE}/programs/${id}`, {method: 'DELETE'});
        notify('Программа удалена');
        // Перезагружаем программы с текущими фильтрами, если они есть, иначе все программы
        if (elements.filterForm) {
            const formData = new FormData(elements.filterForm);
            let hasFilters = false;
            for (const [key, value] of formData.entries()) {
                if (value && value.trim() !== '' && (key === 'q' || key === 'category')) {
                    hasFilters = true;
                    break;
                }
            }
            if (hasFilters) {
                loadPrograms(formData);
            } else {
                loadPrograms();
            }
        } else {
            loadPrograms();
        }
    } catch (error) {
        handleError(error);
    }
}

async function loadStats() {
    try {
        const stats = await apiFetch(`${API_BASE}/stats`);
        elements.statUsers.textContent = stats.totalUsers || 0;
        elements.statPrograms.textContent = stats.totalPrograms || 0;
        elements.statLive.textContent = stats.liveProgramsCount || 0;
        elements.statRating.textContent = (stats.averageRating || 0).toFixed(1);
        elements.statUpcoming.textContent = stats.upcomingProgramsCount || 0;
        elements.statWait.textContent = Math.round(stats.averageWaitMinutes || 0);
        elements.statCategory.textContent = stats.mostPopularCategory || '—';
        
        // Обновляем график категорий с новыми данными
        if (stats.programsByCategory) {
            updateCategoryChartFromStats(stats.programsByCategory);
        }
    } catch (error) {
        handleError(error);
    }
}

async function loadUsers() {
    if (!isAdmin()) return;
    try {
        const users = await apiFetch(`${API_BASE}/users`);
        elements.userTable.innerHTML = users.map(user => `
            <tr>
                <td>${user.id}</td>
                <td>${user.username}</td>
                <td>${user.fullName}</td>
                <td>${user.email}</td>
                <td>${user.role}</td>
                <td>
                    <select data-user="${user.id}" class="role-select">
                        <option value="VIEWER" ${user.role === 'VIEWER' ? 'selected' : ''}>VIEWER</option>
                        <option value="EDITOR" ${user.role === 'EDITOR' ? 'selected' : ''}>EDITOR</option>
                        <option value="ADMIN" ${user.role === 'ADMIN' ? 'selected' : ''}>ADMIN</option>
                    </select>
                </td>
            </tr>
        `).join('');
        elements.userTable.querySelectorAll('.role-select').forEach(select => {
            select.addEventListener('change', (event) => changeRole(event.target.dataset.user, event.target.value));
        });
    } catch (error) {
        handleError(error);
    }
}

async function changeRole(userId, role) {
    try {
        await apiFetch(`${API_BASE}/users/${userId}/role`, {
            method: 'PATCH',
            body: JSON.stringify({role})
        });
        notify('Роль обновлена');
        loadUsers();
    } catch (error) {
        handleError(error);
    }
}

function updateRatingChart(programs) {
    // Проверяем, что Chart.js загружен
    if (typeof Chart === 'undefined') {
        console.warn('Chart.js не загружен, график не будет отображен');
        return;
    }
    
    if (!programs || programs.length === 0) {
        // Если программ нет, очищаем график
        if (ratingChart) {
            ratingChart.data.labels = [];
            ratingChart.data.datasets[0].data = [];
            ratingChart.update();
        }
        return;
    }
    
    // Ограничиваем количество программ для графика (первые 10 по рейтингу)
    const sortedPrograms = [...programs]
        .sort((a, b) => b.rating - a.rating)
        .slice(0, 10);
    
    const labels = sortedPrograms.map(p => p.title.length > 20 ? p.title.substring(0, 20) + '...' : p.title);
    const data = sortedPrograms.map(p => p.rating);
    const ctx = document.getElementById('ratingChart');
    if (!ctx) return;

    if (ratingChart) {
        ratingChart.data.labels = labels;
        ratingChart.data.datasets[0].data = data;
        ratingChart.update();
        return;
    }

    try {
        ratingChart = new Chart(ctx, {
            type: 'bar',
            data: {
                labels,
                datasets: [{
                    label: 'Рейтинг',
                    data,
                    backgroundColor: function(context) {
                        const gradient = context.chart.ctx.createLinearGradient(0, 0, 0, 400);
                        gradient.addColorStop(0, 'rgba(102, 126, 234, 0.8)');
                        gradient.addColorStop(1, 'rgba(118, 75, 162, 0.8)');
                        return gradient;
                    },
                    borderRadius: 8,
                    borderSkipped: false,
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: true,
                plugins: {
                    legend: {
                        display: false
                    }
                },
                scales: {
                    y: {
                        beginAtZero: true,
                        max: 5,
                        ticks: {
                            precision: 1
                        },
                        grid: {
                            color: 'rgba(0,0,0,0.05)'
                        }
                    },
                    x: {
                        grid: {
                            display: false
                        }
                    }
                }
            }
        });
    } catch (error) {
        console.error('Ошибка при создании графика:', error);
    }
}

function updateCategoryChart(programs) {
    if (typeof Chart === 'undefined') {
        return;
    }
    
    if (!programs || programs.length === 0) {
        if (categoryChart) {
            categoryChart.data.labels = [];
            categoryChart.data.datasets[0].data = [];
            categoryChart.update();
        }
        return;
    }
    
    // Группируем по категориям
    const categoryCount = {};
    programs.forEach(p => {
        categoryCount[p.category] = (categoryCount[p.category] || 0) + 1;
    });
    
    const labels = Object.keys(categoryCount);
    const data = Object.values(categoryCount);
    
    const ctx = document.getElementById('categoryChart');
    if (!ctx) return;

    if (categoryChart) {
        categoryChart.data.labels = labels;
        categoryChart.data.datasets[0].data = data;
        categoryChart.update();
        return;
    }

    try {
        const colors = [
            'rgba(102, 126, 234, 0.8)',
            'rgba(245, 87, 108, 0.8)',
            'rgba(79, 172, 254, 0.8)',
            'rgba(67, 233, 123, 0.8)',
            'rgba(250, 112, 154, 0.8)',
            'rgba(255, 152, 0, 0.8)',
            'rgba(156, 39, 176, 0.8)'
        ];
        
        categoryChart = new Chart(ctx, {
            type: 'doughnut',
            data: {
                labels,
                datasets: [{
                    label: 'Программ',
                    data,
                    backgroundColor: labels.map((_, i) => colors[i % colors.length]),
                    borderWidth: 2,
                    borderColor: '#fff'
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: true,
                plugins: {
                    legend: {
                        position: 'bottom',
                        labels: {
                            padding: 15,
                            font: {
                                size: 12
                            }
                        }
                    }
                }
            }
        });
    } catch (error) {
        console.error('Ошибка при создании графика категорий:', error);
    }
}

function updateCategoryChartFromStats(programsByCategory) {
    if (typeof Chart === 'undefined' || !programsByCategory) {
        return;
    }
    
    const labels = Object.keys(programsByCategory);
    const data = Object.values(programsByCategory);
    
    const ctx = document.getElementById('categoryChart');
    if (!ctx) return;

    if (categoryChart) {
        categoryChart.data.labels = labels;
        categoryChart.data.datasets[0].data = data;
        categoryChart.update();
        return;
    }

    try {
        const colors = [
            'rgba(102, 126, 234, 0.8)',
            'rgba(245, 87, 108, 0.8)',
            'rgba(79, 172, 254, 0.8)',
            'rgba(67, 233, 123, 0.8)',
            'rgba(250, 112, 154, 0.8)',
            'rgba(255, 152, 0, 0.8)',
            'rgba(156, 39, 176, 0.8)'
        ];
        
        categoryChart = new Chart(ctx, {
            type: 'doughnut',
            data: {
                labels,
                datasets: [{
                    label: 'Программ',
                    data,
                    backgroundColor: labels.map((_, i) => colors[i % colors.length]),
                    borderWidth: 2,
                    borderColor: '#fff'
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: true,
                plugins: {
                    legend: {
                        position: 'bottom',
                        labels: {
                            padding: 15,
                            font: {
                                size: 12
                            }
                        }
                    }
                }
            }
        });
    } catch (error) {
        console.error('Ошибка при создании графика категорий:', error);
    }
}

async function apiFetch(url, options = {}) {
    const headers = {'Content-Type': 'application/json', ...(options.headers || {})};
    if (state.token) headers['Authorization'] = `Bearer ${state.token}`;
    
    console.log('API запрос:', options.method || 'GET', url);
    
    const response = await fetch(url, {...options, headers});
    if (!response.ok) {
        let error;
        try {
            error = await response.json();
        } catch {
            error = {message: response.statusText};
        }
        
        // Если ошибка авторизации, очищаем сессию
        if (response.status === 401 || response.status === 403) {
            console.warn('Ошибка авторизации, очистка сессии');
            logout();
        }
        
        throw error;
    }
    return response.status === 204 ? null : response.json();
}

function saveSession(data) {
    state.token = data.token;
    state.username = data.username;
    state.role = data.role;
    localStorage.setItem('token', data.token);
    localStorage.setItem('username', data.username);
    localStorage.setItem('role', data.role);
}

function switchToDashboard() {
    console.log('Переключение на дашборд, токен:', state.token ? 'есть' : 'нет');
    elements.authSection.hidden = true;
    elements.dashboard.hidden = false;
    elements.logoutBtn.hidden = false;
    elements.currentUser.textContent = state.username;
    elements.currentRole.textContent = state.role;
    elements.editorPanel.hidden = !canEdit();
    elements.adminPanel.hidden = !isAdmin();
    // Очищаем форму фильтров и загружаем все программы
    if (elements.filterForm) {
        elements.filterForm.reset();
        // Убеждаемся, что все поля действительно пустые (на случай автозаполнения браузера)
        const qInput = elements.filterForm.querySelector('input[name="q"]');
        const categoryInput = elements.filterForm.querySelector('input[name="category"]');
        if (qInput) qInput.value = '';
        if (categoryInput) categoryInput.value = '';
    }
    // Загружаем все программы при входе (без параметров)
    console.log('Инициализация загрузки всех программ...');
    // Загружаем программы асинхронно, чтобы не блокировать UI
    loadPrograms().catch(err => {
        console.error('Критическая ошибка при загрузке программ:', err);
    });
    // Загружаем статистику и пользователей независимо
    loadStats().catch(err => {
        console.error('Ошибка при загрузке статистики:', err);
    });
    if (isAdmin()) {
        loadUsers().catch(err => {
            console.error('Ошибка при загрузке пользователей:', err);
        });
    }
}

function logout() {
    state.token = null;
    state.username = null;
    state.role = null;
    localStorage.clear();
    elements.authSection.hidden = false;
    elements.dashboard.hidden = true;
    elements.logoutBtn.hidden = true;
}

function canEdit() {
    return ['EDITOR', 'ADMIN'].includes(state.role);
}

function isAdmin() {
    return state.role === 'ADMIN';
}

function notify(message, type = 'success') {
    const container = document.getElementById('notificationContainer');
    const el = document.createElement('div');
    el.className = `toast ${type}`;
    el.textContent = message;
    container.appendChild(el);
    setTimeout(() => el.remove(), 4000);
}

function handleError(error) {
    const details = error?.details?.join(', ');
    notify(error?.message || 'Произошла ошибка', 'error');
    if (details) console.error(details);
}

function formatDate(value) {
    if (!value) return '';
    return new Date(value).toLocaleString('ru-RU', {
        day: '2-digit', month: '2-digit', year: 'numeric',
        hour: '2-digit', minute: '2-digit'
    });
}

document.addEventListener('DOMContentLoaded', init);

