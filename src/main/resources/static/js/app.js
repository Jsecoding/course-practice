'use strict';

/*
 * 企业人事管理系统 - 前端脚本
 *
 * 当前 develop 已合并 A（登录认证）、B（员工管理）、C（部门管理）、D（数据统计）：
 * - 登录页调用 /api/auth/login，token 保存到 localStorage；
 * - 后台主界面调用 /api/auth/me、/api/auth/logout；
 * - 员工页调用 /api/emp/*；
 * - 部门页调用 /api/dept/*；
 * - 统计页调用 /api/stat/*。
 */

const TOKEN_KEY = 'emp_token';

const VIEW_META = Object.freeze({
    emp: {
        title: '员工管理',
        subtitle: '查询、新增、编辑、删除与批量删除员工'
    },
    dept: {
        title: '部门管理',
        subtitle: '查看部门人数，新增、编辑和删除部门'
    },
    stat: {
        title: '数据统计',
        subtitle: '人员总览、部门人员分布与薪资对比'
    }
});

const state = {
    pageNum: 1,
    pageSize: 8,
    total: 0,
    employees: [],
    employeeOptions: [],
    departments: [],
    selectedEmpnos: new Set(),
    editingEmpno: null,
    editingDeptno: null,
    confirmCallback: null,
    currentUser: null,
    statOverview: null,
    deptStats: [],
    loadSeq: 0,
    deptLoadSeq: 0,
    statLoadSeq: 0
};

function $(id) {
    return document.getElementById(id);
}

/* ---------------- 通用工具 ---------------- */

function escapeHtml(value) {
    return String(value == null ? '' : value)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

function formatMoney(value) {
    if (value === null || value === undefined || value === '') {
        return '—';
    }
    const number = Number(value);
    if (Number.isNaN(number)) {
        return String(value);
    }
    return number.toLocaleString('zh-CN', {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
    });
}

function formatCount(value) {
    if (value === null || value === undefined || value === '') {
        return '—';
    }
    const number = Number(value);
    if (Number.isNaN(number)) {
        return String(value);
    }
    return number.toLocaleString('zh-CN');
}

function getToken() {
    return window.localStorage.getItem(TOKEN_KEY) || '';
}

function setToken(token) {
    window.localStorage.setItem(TOKEN_KEY, token);
}

function clearToken() {
    window.localStorage.removeItem(TOKEN_KEY);
}

function showToast(message, type) {
    const container = $('toastContainer');
    if (!container) {
        return;
    }
    const toast = document.createElement('div');
    let className = 'toast';
    if (type === 'success') {
        className += ' toast-success';
    } else if (type === 'error') {
        className += ' toast-error';
    }
    toast.className = className;
    toast.textContent = message;
    container.appendChild(toast);
    window.setTimeout(function () {
        toast.remove();
    }, type === 'error' ? 4500 : 3000);
}

function showFormError(element, message) {
    if (!element) {
        return;
    }
    element.textContent = message;
    element.hidden = false;
}

function hideFormError(element) {
    if (element) {
        element.hidden = true;
        element.textContent = '';
    }
}

function createRequestError(message, status, code) {
    const error = new Error(message);
    error.status = status;
    if (code !== undefined) {
        error.code = code;
    }
    return error;
}

function handleUnauthorized() {
    clearToken();
    if (document.body.dataset.page === 'login') {
        return;
    }
    window.location.replace('index.html?expired=1');
}

/**
 * 统一请求封装：JSON 序列化、Authorization 注入、401 回登录页和统一错误处理。
 */
async function apiFetch(path, options) {
    const opts = options || {};
    const method = opts.method || 'GET';
    const headers = { Accept: 'application/json' };

    if (opts.body !== undefined) {
        headers['Content-Type'] = 'application/json';
    }
    if (opts.auth !== false) {
        const token = getToken();
        if (token) {
            headers.Authorization = 'Bearer ' + token;
        }
    }

    let response;
    try {
        response = await fetch(path, {
            method: method,
            headers: headers,
            body: opts.body === undefined ? undefined : JSON.stringify(opts.body)
        });
    } catch (networkError) {
        throw createRequestError('网络异常，请检查后端服务是否已启动。', 0);
    }

    if (response.status === 401) {
        handleUnauthorized();
        throw createRequestError('登录已失效，请重新登录。', 401);
    }

    const text = await response.text();
    let payload = null;
    if (text) {
        try {
            payload = JSON.parse(text);
        } catch (parseError) {
            throw createRequestError('服务器返回了无法解析的内容。', response.status);
        }
    }

    if (!response.ok) {
        const message = payload && payload.message
            ? payload.message
            : '请求失败（HTTP ' + response.status + '）';
        throw createRequestError(message, response.status, payload ? payload.code : undefined);
    }

    if (payload && ((typeof payload.code === 'number' && payload.code !== 0) || payload.flag === false)) {
        throw createRequestError(payload.message || '操作失败。', response.status, payload.code);
    }
    return payload;
}

/* ---------------- 登录页 ---------------- */

function extractToken(payload) {
    if (!payload) {
        return '';
    }
    const data = payload.data;
    if (data && (data.token || data.accessToken)) {
        return data.token || data.accessToken;
    }
    return payload.token || payload.accessToken || '';
}

function initLoginPage() {
    const form = $('loginForm');
    if (!form) {
        return;
    }
    const params = new URLSearchParams(window.location.search);
    if (params.get('expired') === '1') {
        showFormError($('loginError'), '登录已失效，请重新登录。');
    }
    form.addEventListener('submit', handleLoginSubmit);
}

async function handleLoginSubmit(event) {
    event.preventDefault();
    const errorElement = $('loginError');
    const submitButton = $('loginSubmit');
    const username = $('username').value.trim();
    const password = $('password').value;

    hideFormError(errorElement);
    if (!username) {
        showFormError(errorElement, '请输入用户名。');
        $('username').focus();
        return;
    }
    if (!password) {
        showFormError(errorElement, '请输入密码。');
        $('password').focus();
        return;
    }

    submitButton.disabled = true;
    submitButton.textContent = '登录中…';
    try {
        const result = await apiFetch('/api/auth/login', {
            method: 'POST',
            auth: false,
            body: { username: username, password: password }
        });
        const token = extractToken(result);
        if (!token) {
            throw createRequestError('登录成功，但响应中没有 token 字段。', 0);
        }
        setToken(token);
        window.location.href = 'app.html';
    } catch (error) {
        showFormError(errorElement, error.message || '登录失败，请稍后重试。');
    } finally {
        submitButton.disabled = false;
        submitButton.textContent = '登录';
    }
}

/* ---------------- 后台主界面 ---------------- */

function initAppPage() {
    if (!getToken()) {
        window.location.replace('index.html');
        return;
    }
    bindAppEvents();
    showView(getInitialView(), false);
    initAppData();
}

function getInitialView() {
    const hashView = window.location.hash.replace('#', '');
    return VIEW_META[hashView] ? hashView : 'emp';
}

async function initAppData() {
    const pageSizeSelect = $('pageSizeSelect');
    if (pageSizeSelect) {
        pageSizeSelect.value = String(state.pageSize);
    }

    const userLoaded = await loadCurrentUser();
    if (!userLoaded) {
        return;
    }
    await loadDepartments();
    await loadEmployees(1);

    if (getInitialView() === 'stat') {
        await loadStatistics();
    }
}

async function loadCurrentUser() {
    const nameElement = $('currentUserName');
    try {
        const result = await apiFetch('/api/auth/me');
        const user = result && result.data ? result.data : {};
        state.currentUser = user;
        if (nameElement) {
            const role = user.role ? '（' + user.role + '）' : '';
            nameElement.textContent = (user.realName || user.username || '已登录用户') + role;
        }
        return true;
    } catch (error) {
        if (error.status === 401) {
            return false;
        }
        if (nameElement) {
            nameElement.textContent = '已登录用户';
        }
        showToast('获取当前用户信息失败：' + error.message, 'error');
        return true;
    }
}

/* ---------------- 部门管理 ---------------- */

async function loadDepartments() {
    const seq = ++state.deptLoadSeq;
    try {
        const result = await apiFetch('/api/dept/list');
        if (seq !== state.deptLoadSeq) {
            return false;
        }
        const data = result && result.data;
        const list = Array.isArray(data) ? data : [];
        state.departments = list
            .filter(function (dept) {
                return dept && dept.deptno !== null && dept.deptno !== undefined;
            })
            .map(function (dept) {
                const empCount = Number(dept.empCount);
                return {
                    deptno: Number(dept.deptno),
                    dname: dept.dname || ('部门 ' + dept.deptno),
                    loc: dept.loc || '',
                    empCount: Number.isNaN(empCount) ? 0 : empCount
                };
            });
        renderDeptOptions();
        renderDepartmentCards();
        return true;
    } catch (error) {
        if (seq !== state.deptLoadSeq || error.status === 401) {
            return false;
        }
        showToast(error.message || '部门数据加载失败。', 'error');
        renderDepartmentCards(error.message || '部门数据加载失败。');
        return false;
    }
}

function renderDeptOptions() {
    fillDeptSelect($('filterDeptno'), '全部部门');
    fillDeptSelect($('empDeptno'), '请选择部门');
}

function fillDeptSelect(select, placeholder) {
    if (!select) {
        return;
    }
    const currentValue = select.value;
    select.innerHTML = '';
    const placeholderOption = document.createElement('option');
    placeholderOption.value = '';
    placeholderOption.textContent = placeholder;
    select.appendChild(placeholderOption);
    state.departments.forEach(function (dept) {
        const option = document.createElement('option');
        option.value = String(dept.deptno);
        option.textContent = dept.dname;
        select.appendChild(option);
    });
    if (currentValue && Array.prototype.some.call(select.options, function (option) {
        return option.value === currentValue;
    })) {
        select.value = currentValue;
    }
}

function renderDepartmentCards(emptyMessage) {
    const grid = $('deptGrid');
    const summary = $('deptSummary');
    if (summary) {
        summary.textContent = state.departments.length > 0
            ? '共 ' + state.departments.length + ' 个部门，卡片显示各部门员工人数，支持新增、编辑和删除。'
            : '共 0 个部门';
    }
    if (!grid) {
        return;
    }
    if (state.departments.length === 0) {
        grid.innerHTML = '<div class="placeholder-card compact"><p>' +
            escapeHtml(emptyMessage || '暂无部门数据。') + '</p></div>';
        return;
    }
    grid.innerHTML = state.departments.map(function (dept) {
        const count = Number(dept.empCount) || 0;
        return '<article class="dept-card">' +
            '<div class="dept-card-head">' +
            '<span class="dept-no">#' + escapeHtml(dept.deptno) + '</span>' +
            '<span class="dept-count">' + escapeHtml(count) + ' 人</span>' +
            '</div>' +
            '<h3>' + escapeHtml(dept.dname) + '</h3>' +
            '<p class="dept-loc">办公城市：' + escapeHtml(dept.loc || '未填写') + '</p>' +
            '<div class="dept-card-actions">' +
            '<button class="link-btn" type="button" data-dept-action="edit" data-deptno="' +
            escapeHtml(dept.deptno) + '">编辑</button>' +
            '<button class="link-btn danger" type="button" data-dept-action="delete" data-deptno="' +
            escapeHtml(dept.deptno) + '">删除</button>' +
            '</div>' +
            '</article>';
    }).join('');
}

function resetDeptForm() {
    const form = $('deptForm');
    if (form) {
        form.reset();
    }
    hideFormError($('deptFormError'));
    const deptnoInput = $('deptDeptno');
    if (deptnoInput) {
        deptnoInput.disabled = false;
    }
}

function openDeptModal(deptno) {
    const isEdit = deptno !== null && deptno !== undefined && deptno !== '';
    state.editingDeptno = isEdit ? Number(deptno) : null;
    resetDeptForm();

    $('deptModalTitle').textContent = isEdit ? '编辑部门' : '新增部门';
    $('deptDeptnoHint').textContent = isEdit
        ? '修改部门时编号不可更改。'
        : '部门编号必须是正整数，且不能重复。';

    if (isEdit) {
        const dept = state.departments.find(function (item) {
            return item.deptno === Number(deptno);
        });
        if (!dept) {
            showToast('部门不存在，请刷新部门列表。', 'error');
            return;
        }
        $('deptDeptno').value = String(dept.deptno);
        $('deptDeptno').disabled = true;
        $('deptDname').value = dept.dname || '';
        $('deptLoc').value = dept.loc || '';
    }

    openModal($('deptModal'));
    window.setTimeout(function () {
        if (isEdit) {
            $('deptDname').focus();
        } else {
            $('deptDeptno').focus();
        }
    }, 0);
}

function collectDeptForm() {
    const deptnoRaw = $('deptDeptno').value.trim();
    return {
        deptno: deptnoRaw === '' ? null : Number(deptnoRaw),
        dname: $('deptDname').value.trim(),
        loc: $('deptLoc').value.trim()
    };
}

function validateDeptForm(dept) {
    if (dept.deptno === null) {
        return '部门编号不能为空。';
    }
    if (!Number.isInteger(dept.deptno) || dept.deptno <= 0) {
        return '部门编号必须是正整数。';
    }
    if (!dept.dname) {
        return '部门名称不能为空。';
    }
    if (dept.dname.length > 20) {
        return '部门名称最多 20 个字符。';
    }
    if (dept.loc.length > 20) {
        return '办公城市最多 20 个字符。';
    }
    return '';
}

async function handleDeptFormSubmit(event) {
    event.preventDefault();
    const errorElement = $('deptFormError');
    const submitButton = $('deptSubmitBtn');
    hideFormError(errorElement);

    const dept = collectDeptForm();
    const validationMessage = validateDeptForm(dept);
    if (validationMessage) {
        showFormError(errorElement, validationMessage);
        return;
    }

    const isEdit = state.editingDeptno !== null;
    const payload = {
        deptno: isEdit ? state.editingDeptno : dept.deptno,
        dname: dept.dname,
        loc: dept.loc === '' ? null : dept.loc
    };

    submitButton.disabled = true;
    submitButton.textContent = '保存中…';
    try {
        const result = await apiFetch(isEdit ? '/api/dept/update' : '/api/dept/add', {
            method: 'POST',
            body: payload
        });
        showToast((result && result.message) || (isEdit ? '修改成功' : '新增成功'), 'success');
        closeModal($('deptModal'));
        await loadDepartments();
    } catch (error) {
        if (error.status === 401) {
            return;
        }
        showFormError(errorElement, error.message || (isEdit ? '修改失败。' : '新增失败。'));
    } finally {
        submitButton.disabled = false;
        submitButton.textContent = '保存';
    }
}

async function deleteDepartment(deptno) {
    const result = await apiFetch('/api/dept/delete/' + encodeURIComponent(String(deptno)), {
        method: 'POST'
    });
    showToast((result && result.message) || '删除成功', 'success');
    await loadDepartments();
}

/* ---------------- 员工管理 ---------------- */

function renderManagerOptions(selectedValue) {
    const select = $('empMgr');
    if (!select) {
        return;
    }
    select.innerHTML = '';
    const noneOption = document.createElement('option');
    noneOption.value = '';
    noneOption.textContent = '无上级';
    select.appendChild(noneOption);

    state.employeeOptions.forEach(function (employee) {
        const empno = Number(employee.empno);
        if (state.editingEmpno !== null && empno === state.editingEmpno) {
            return;
        }
        const option = document.createElement('option');
        option.value = String(employee.empno);
        option.textContent = '#' + employee.empno + ' ' + (employee.ename || '未命名') +
            (employee.job ? '（' + employee.job + '）' : '');
        select.appendChild(option);
    });

    if (selectedValue !== null && selectedValue !== undefined && selectedValue !== '') {
        const value = String(selectedValue);
        if (Array.prototype.some.call(select.options, function (option) {
            return option.value === value;
        })) {
            select.value = value;
        }
    }
}

async function loadEmployeeOptions() {
    const result = await apiFetch('/api/emp/options');
    const data = result && result.data;
    state.employeeOptions = Array.isArray(data) ? data : [];
}

function collectEmployeeQuery(pageNum) {
    const body = {
        pageNum: pageNum,
        pageSize: state.pageSize
    };
    const ename = $('filterEname').value.trim();
    const job = $('filterJob').value.trim();
    const deptno = $('filterDeptno').value;
    const minSal = $('filterMinSal').value.trim();
    const maxSal = $('filterMaxSal').value.trim();

    if (ename) {
        body.ename = ename;
    }
    if (job) {
        body.job = job;
    }
    if (deptno) {
        body.deptno = Number(deptno);
    }
    if (minSal !== '') {
        body.minSal = Number(minSal);
    }
    if (maxSal !== '') {
        body.maxSal = Number(maxSal);
    }
    return body;
}

function setEmployeeTableLoading() {
    const tbody = $('empTableBody');
    if (tbody) {
        tbody.innerHTML = '<tr><td colspan="10" class="empty-cell">正在加载员工数据…</td></tr>';
    }
    const totalElement = $('empTotal');
    if (totalElement) {
        totalElement.textContent = '加载中…';
    }
    const checkAll = $('checkAll');
    if (checkAll) {
        checkAll.checked = false;
        checkAll.indeterminate = false;
        checkAll.disabled = true;
    }
    const pagination = $('pagination');
    if (pagination) {
        pagination.innerHTML = '';
    }
}

async function loadEmployees(pageNum) {
    const targetPage = Number(pageNum) || 1;
    const body = collectEmployeeQuery(targetPage);
    if (body.minSal !== undefined && body.maxSal !== undefined && body.minSal > body.maxSal) {
        showToast('最低工资不能大于最高工资。', 'error');
        return;
    }

    const seq = ++state.loadSeq;
    setEmployeeTableLoading();
    try {
        const result = await apiFetch('/api/emp/page', {
            method: 'POST',
            body: body
        });
        if (seq !== state.loadSeq) {
            return;
        }
        const page = result && result.data ? result.data : {};
        state.employees = Array.isArray(page.list) ? page.list : [];
        state.total = Number(page.total !== undefined && page.total !== null
            ? page.total
            : (result && result.count !== undefined && result.count !== null ? result.count : 0));
        if (Number.isNaN(state.total) || state.total < 0) {
            state.total = 0;
        }
        state.pageNum = Number(page.pageNum) || targetPage;
        state.pageSize = Number(page.pageSize) || state.pageSize;
        state.selectedEmpnos.clear();
        renderEmployeeTable();
        renderPagination();
        syncPageSizeSelect();
    } catch (error) {
        if (seq !== state.loadSeq || error.status === 401) {
            return;
        }
        state.employees = [];
        state.total = 0;
        state.selectedEmpnos.clear();
        renderEmployeeTable(error.message || '加载员工数据失败。');
        renderPagination();
        showToast(error.message || '加载员工数据失败。', 'error');
    }
}

function renderEmployeeTable(emptyMessage) {
    const tbody = $('empTableBody');
    if (!tbody) {
        return;
    }
    const totalElement = $('empTotal');
    if (totalElement) {
        totalElement.textContent = '共 ' + state.total + ' 条';
    }

    if (state.employees.length === 0) {
        const message = emptyMessage || '暂无符合条件的员工数据。';
        tbody.innerHTML = '<tr><td colspan="10" class="empty-cell">' +
            '<span class="empty-icon">📭</span>' + escapeHtml(message) + '</td></tr>';
        syncCheckAll();
        updateBatchDeleteButton();
        return;
    }

    tbody.innerHTML = state.employees.map(function (employee) {
        const empnoValue = Number(employee.empno);
        const safeEmpno = escapeHtml(employee.empno);
        const checked = Number.isInteger(empnoValue) && state.selectedEmpnos.has(empnoValue)
            ? ' checked'
            : '';
        const deptText = employee.dname || (employee.deptno !== null && employee.deptno !== undefined
            ? '#' + employee.deptno
            : '—');
        const managerText = employee.mgrName || (employee.mgr !== null && employee.mgr !== undefined
            ? '#' + employee.mgr
            : '—');
        const hiredateText = employee.hiredate || '—';

        return '<tr>' +
            '<td class="col-check"><input class="row-check" type="checkbox" data-empno="' +
            safeEmpno + '"' + checked + ' aria-label="选择员工 ' + safeEmpno + '"></td>' +
            '<td>' + safeEmpno + '</td>' +
            '<td><span class="cell-name">' + escapeHtml(employee.ename) + '</span></td>' +
            '<td>' + escapeHtml(employee.job) + '</td>' +
            '<td>' + escapeHtml(deptText) + '</td>' +
            '<td>' + escapeHtml(managerText) + '</td>' +
            '<td>' + escapeHtml(hiredateText) + '</td>' +
            '<td class="num amount">' + escapeHtml(formatMoney(employee.sal)) + '</td>' +
            '<td class="num amount">' + escapeHtml(formatMoney(employee.comm)) + '</td>' +
            '<td class="actions-col"><span class="row-actions">' +
            '<button class="link-btn" type="button" data-action="edit" data-empno="' +
            safeEmpno + '">编辑</button>' +
            '<button class="link-btn danger" type="button" data-action="delete" data-empno="' +
            safeEmpno + '">删除</button>' +
            '</span></td>' +
            '</tr>';
    }).join('');

    syncCheckAll();
    updateBatchDeleteButton();
}

function renderPagination() {
    const container = $('pagination');
    if (!container) {
        return;
    }
    const totalPages = Math.max(1, Math.ceil(state.total / state.pageSize));
    const currentPage = Math.min(Math.max(1, state.pageNum), totalPages);
    container.innerHTML =
        '<button class="btn btn-small btn-ghost" type="button" data-page="' + (currentPage - 1) + '"' +
        (currentPage <= 1 ? ' disabled' : '') + '>上一页</button>' +
        '<span class="page-info">第 ' + currentPage + ' / ' + totalPages + ' 页</span>' +
        '<button class="btn btn-small btn-ghost" type="button" data-page="' + (currentPage + 1) + '"' +
        (currentPage >= totalPages ? ' disabled' : '') + '>下一页</button>';
}

function syncPageSizeSelect() {
    const select = $('pageSizeSelect');
    if (!select) {
        return;
    }
    const value = String(state.pageSize);
    if (Array.prototype.some.call(select.options, function (option) {
        return option.value === value;
    })) {
        select.value = value;
    }
}

function syncCheckAll() {
    const checkAll = $('checkAll');
    if (!checkAll) {
        return;
    }
    const total = state.employees.length;
    let selected = 0;
    state.employees.forEach(function (employee) {
        if (state.selectedEmpnos.has(Number(employee.empno))) {
            selected += 1;
        }
    });
    checkAll.checked = total > 0 && selected === total;
    checkAll.indeterminate = selected > 0 && selected < total;
    checkAll.disabled = total === 0;
}

function updateBatchDeleteButton() {
    const button = $('batchDeleteBtn');
    if (!button) {
        return;
    }
    button.disabled = state.selectedEmpnos.size === 0;
    button.textContent = state.selectedEmpnos.size > 0
        ? '批量删除（' + state.selectedEmpnos.size + '）'
        : '批量删除';
}

function resetEmployeeForm() {
    const form = $('empForm');
    if (form) {
        form.reset();
    }
    hideFormError($('empFormError'));
    const empnoInput = $('empEmpno');
    if (empnoInput) {
        empnoInput.disabled = false;
        empnoInput.readOnly = false;
    }
}

async function openEmployeeModal(empno) {
    const isEdit = empno !== null && empno !== undefined && empno !== '';
    state.editingEmpno = isEdit ? Number(empno) : null;
    resetEmployeeForm();
    $('empModalTitle').textContent = isEdit ? '编辑员工' : '新增员工';
    $('empEmpnoHint').textContent = isEdit
        ? '修改员工时工号不可更改。'
        : '新增时可留空，系统按当前最大工号 + 1 生成。';

    const empnoInput = $('empEmpno');
    if (isEdit) {
        empnoInput.value = String(empno);
        empnoInput.disabled = true;
    }

    try {
        await loadEmployeeOptions();
    } catch (error) {
        if (error.status === 401) {
            return;
        }
        state.employeeOptions = [];
        showToast('员工下拉选项加载失败：' + error.message, 'error');
    }

    renderDeptOptions();
    renderManagerOptions(null);

    if (isEdit) {
        try {
            const result = await apiFetch('/api/emp/' + encodeURIComponent(String(empno)));
            const employee = result && result.data ? result.data : {};
            fillEmployeeForm(employee);
            renderManagerOptions(employee.mgr);
        } catch (error) {
            if (error.status === 401) {
                return;
            }
            showToast(error.message || '员工详情加载失败。', 'error');
            return;
        }
    }

    openModal($('empModal'));
    window.setTimeout(function () {
        $('empEname').focus();
    }, 0);
}

function fillEmployeeForm(employee) {
    $('empEmpno').value = employee.empno === null || employee.empno === undefined ? '' : String(employee.empno);
    $('empEname').value = employee.ename || '';
    $('empJob').value = employee.job || '';
    $('empDeptno').value = employee.deptno === null || employee.deptno === undefined ? '' : String(employee.deptno);
    $('empHiredate').value = employee.hiredate || '';
    $('empSal').value = employee.sal === null || employee.sal === undefined ? '' : String(employee.sal);
    $('empComm').value = employee.comm === null || employee.comm === undefined ? '' : String(employee.comm);
}

function collectEmployeeForm() {
    const empnoRaw = $('empEmpno').value.trim();
    const mgrRaw = $('empMgr').value;
    const deptnoRaw = $('empDeptno').value;
    const salRaw = $('empSal').value.trim();
    const commRaw = $('empComm').value.trim();
    return {
        empno: empnoRaw === '' ? null : Number(empnoRaw),
        ename: $('empEname').value.trim(),
        job: $('empJob').value.trim(),
        mgr: mgrRaw === '' ? null : Number(mgrRaw),
        hiredate: $('empHiredate').value,
        sal: salRaw === '' ? null : Number(salRaw),
        comm: commRaw === '' ? null : Number(commRaw),
        deptno: deptnoRaw === '' ? null : Number(deptnoRaw)
    };
}

function isValidMoney(value) {
    if (typeof value !== 'number' || Number.isNaN(value) || value < 0) {
        return false;
    }
    return /^\d{1,5}(\.\d{1,2})?$/.test(String(value));
}

function validateEmployeeForm(employee) {
    if (!employee.ename) {
        return '姓名不能为空。';
    }
    if (employee.ename.length > 20) {
        return '姓名最多 20 个字符。';
    }
    if (!employee.job) {
        return '岗位不能为空。';
    }
    if (employee.job.length > 20) {
        return '岗位最多 20 个字符。';
    }
    if (!employee.hiredate) {
        return '入职日期不能为空。';
    }
    if (employee.deptno === null) {
        return '请选择部门。';
    }
    if (employee.empno !== null && (!Number.isInteger(employee.empno) || employee.empno < 1)) {
        return '工号必须是正整数。';
    }
    if (employee.mgr !== null && (!Number.isInteger(employee.mgr) || employee.mgr < 1)) {
        return '上级工号必须是正整数。';
    }
    if (employee.empno !== null && employee.mgr !== null && employee.empno === employee.mgr) {
        return '上级不能是本人。';
    }
    if (employee.sal !== null && !isValidMoney(employee.sal)) {
        return '工资必须是非负数，且最多 5 位整数、2 位小数。';
    }
    if (employee.comm !== null && !isValidMoney(employee.comm)) {
        return '奖金必须是非负数，且最多 5 位整数、2 位小数。';
    }
    return '';
}

async function handleEmployeeFormSubmit(event) {
    event.preventDefault();
    const errorElement = $('empFormError');
    const submitButton = $('empSubmitBtn');
    hideFormError(errorElement);
    const employee = collectEmployeeForm();
    const validationMessage = validateEmployeeForm(employee);
    if (validationMessage) {
        showFormError(errorElement, validationMessage);
        return;
    }

    const isEdit = state.editingEmpno !== null;
    const payload = {
        ename: employee.ename,
        job: employee.job,
        mgr: employee.mgr,
        hiredate: employee.hiredate,
        sal: employee.sal,
        comm: employee.comm,
        deptno: employee.deptno
    };
    if (isEdit) {
        payload.empno = state.editingEmpno;
    } else if (employee.empno !== null) {
        payload.empno = employee.empno;
    }

    submitButton.disabled = true;
    submitButton.textContent = '保存中…';
    try {
        const result = await apiFetch(isEdit ? '/api/emp/update' : '/api/emp/add', {
            method: 'POST',
            body: payload
        });
        showToast((result && result.message) || (isEdit ? '修改成功' : '新增成功'), 'success');
        closeModal($('empModal'));
        await loadEmployees(state.pageNum);
    } catch (error) {
        if (error.status === 401) {
            return;
        }
        showFormError(errorElement, error.message || (isEdit ? '修改失败。' : '新增失败。'));
    } finally {
        submitButton.disabled = false;
        submitButton.textContent = '保存';
    }
}

/* ---------------- 删除与确认弹窗 ---------------- */

function openModal(element) {
    if (element) {
        element.hidden = false;
        document.body.classList.add('modal-open');
    }
}

function closeModal(element) {
    if (element) {
        element.hidden = true;
    }
    if (!document.querySelector('.modal-overlay:not([hidden])')) {
        document.body.classList.remove('modal-open');
    }
}

function openConfirm(options) {
    state.confirmCallback = options.onConfirm;
    $('confirmTitle').textContent = options.title || '确认操作';
    $('confirmMessage').textContent = options.message || '';
    $('confirmOkBtn').textContent = options.okText || '确认';
    $('confirmOkBtn').disabled = false;
    openModal($('confirmModal'));
}

function closeConfirm() {
    state.confirmCallback = null;
    closeModal($('confirmModal'));
}

async function handleConfirmOk() {
    const callback = state.confirmCallback;
    if (typeof callback !== 'function') {
        closeConfirm();
        return;
    }
    const button = $('confirmOkBtn');
    button.disabled = true;
    try {
        await callback();
    } catch (error) {
        if (error.status !== 401) {
            showToast(error.message || '操作失败。', 'error');
        }
    } finally {
        button.disabled = false;
        closeConfirm();
    }
}

async function deleteEmployee(empno) {
    const result = await apiFetch('/api/emp/delete/' + encodeURIComponent(String(empno)), {
        method: 'POST'
    });
    showToast((result && result.message) || '删除成功', 'success');
    const nextPage = state.employees.length === 1 && state.pageNum > 1
        ? state.pageNum - 1
        : state.pageNum;
    await loadEmployees(nextPage);
}

async function batchDeleteEmployees(empnos) {
    const result = await apiFetch('/api/emp/batchDelete', {
        method: 'POST',
        body: { empnos: empnos }
    });
    showToast((result && result.message) || '批量删除成功', 'success');
    const nextPage = empnos.length >= state.employees.length && state.pageNum > 1
        ? state.pageNum - 1
        : state.pageNum;
    await loadEmployees(nextPage);
}

/* ---------------- 数据统计 ---------------- */

function setStatLoading() {
    const cards = $('statCards');
    if (cards) {
        cards.innerHTML = '<div class="stat-card stat-card-loading"><span class="stat-label">正在加载统计…</span></div>';
    }
    const distribution = $('deptDistribution');
    if (distribution) {
        distribution.innerHTML = '<p class="muted">正在加载统计…</p>';
    }
    const summary = $('deptDistSummary');
    if (summary) {
        summary.textContent = '';
    }
    const tbody = $('statDeptTableBody');
    if (tbody) {
        tbody.innerHTML = '<tr><td colspan="7" class="empty-cell">正在加载统计…</td></tr>';
    }
}

async function loadStatistics() {
    const seq = ++state.statLoadSeq;
    setStatLoading();
    try {
        const results = await Promise.all([
            apiFetch('/api/stat/overview'),
            apiFetch('/api/stat/dept')
        ]);
        if (seq !== state.statLoadSeq) {
            return;
        }
        const overviewResult = results[0];
        const deptResult = results[1];
        state.statOverview = overviewResult && overviewResult.data ? overviewResult.data : null;
        state.deptStats = deptResult && Array.isArray(deptResult.data) ? deptResult.data : [];
        renderStatOverview();
        renderDeptDistribution();
        renderStatDeptTable();
    } catch (error) {
        if (seq !== state.statLoadSeq || error.status === 401) {
            return;
        }
        showToast(error.message || '统计数据加载失败。', 'error');
        renderStatError(error.message || '统计数据加载失败。');
    }
}

function renderStatError(message) {
    const cards = $('statCards');
    if (cards) {
        cards.innerHTML = '<div class="stat-card stat-card-loading"><span class="stat-label">' +
            escapeHtml(message) + '</span></div>';
    }
    const distribution = $('deptDistribution');
    if (distribution) {
        distribution.innerHTML = '<p class="muted">' + escapeHtml(message) + '</p>';
    }
    const tbody = $('statDeptTableBody');
    if (tbody) {
        tbody.innerHTML = '<tr><td colspan="7" class="empty-cell">' + escapeHtml(message) + '</td></tr>';
    }
}

function moneyUnit(value) {
    return value === null || value === undefined || value === '' ? '' : '元';
}

function statCardMarkup(label, value, unit) {
    return '<div class="stat-card">' +
        '<span class="stat-label">' + escapeHtml(label) + '</span>' +
        '<div class="stat-value">' + escapeHtml(value) +
        (unit ? '<span class="stat-unit">' + escapeHtml(unit) + '</span>' : '') +
        '</div>' +
        '</div>';
}

function renderStatOverview() {
    const root = $('statCards');
    if (!root) {
        return;
    }
    if (!state.statOverview) {
        root.innerHTML = '<div class="stat-card stat-card-loading"><span class="stat-label">暂无统计数据</span></div>';
        return;
    }
    const overview = state.statOverview;
    root.innerHTML = [
        statCardMarkup('员工总数', formatCount(overview.totalEmp), '人'),
        statCardMarkup('部门总数', formatCount(overview.totalDept), '个'),
        statCardMarkup('平均工资', formatMoney(overview.avgSal), moneyUnit(overview.avgSal)),
        statCardMarkup('最高工资', formatMoney(overview.maxSal), moneyUnit(overview.maxSal)),
        statCardMarkup('最低工资', formatMoney(overview.minSal), moneyUnit(overview.minSal)),
        statCardMarkup('工资总额', formatMoney(overview.totalSalary), moneyUnit(overview.totalSalary))
    ].join('');
}

function renderDeptDistribution() {
    const container = $('deptDistribution');
    const summary = $('deptDistSummary');
    if (!container) {
        return;
    }
    if (state.deptStats.length === 0) {
        container.innerHTML = '<p class="muted">暂无部门统计数据。</p>';
        if (summary) {
            summary.textContent = '';
        }
        return;
    }
    const totalEmployees = state.deptStats.reduce(function (sum, item) {
        return sum + (Number(item.empCount) || 0);
    }, 0);
    const maxCount = Math.max.apply(null, state.deptStats.map(function (item) {
        return Number(item.empCount) || 0;
    }).concat([1]));
    if (summary) {
        summary.textContent = '共 ' + state.deptStats.length + ' 个部门，' + totalEmployees + ' 名员工';
    }
    container.innerHTML = state.deptStats.map(function (item) {
        const count = Number(item.empCount) || 0;
        const percent = Math.max(0, Math.min(100, Math.round(count / maxCount * 100)));
        const location = item.loc || '未填写';
        return '<div class="distribution-row">' +
            '<div class="distribution-label">' +
            '<span>' + escapeHtml(item.dname) + '</span>' +
            '<small>#' + escapeHtml(item.deptno) + ' · ' + escapeHtml(location) + '</small>' +
            '</div>' +
            '<div class="distribution-track"><div class="distribution-bar" style="width:' + percent + '%"></div></div>' +
            '<div class="distribution-count">' + escapeHtml(count) + ' 人</div>' +
            '</div>';
    }).join('');
}

function renderStatDeptTable() {
    const tbody = $('statDeptTableBody');
    if (!tbody) {
        return;
    }
    if (state.deptStats.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" class="empty-cell">暂无部门统计数据。</td></tr>';
        return;
    }
    tbody.innerHTML = state.deptStats.map(function (item) {
        return '<tr>' +
            '<td><span class="cell-name">' + escapeHtml(item.dname) + '</span>' +
            '<span class="cell-sub">#' + escapeHtml(item.deptno) + '</span></td>' +
            '<td>' + escapeHtml(item.loc || '—') + '</td>' +
            '<td class="num">' + escapeHtml(formatCount(item.empCount)) + '</td>' +
            '<td class="num amount">' + escapeHtml(formatMoney(item.avgSal)) + '</td>' +
            '<td class="num amount">' + escapeHtml(formatMoney(item.maxSal)) + '</td>' +
            '<td class="num amount">' + escapeHtml(formatMoney(item.minSal)) + '</td>' +
            '<td class="num amount">' + escapeHtml(formatMoney(item.totalSal)) + '</td>' +
            '</tr>';
    }).join('');
}

/* ---------------- 视图与事件 ---------------- */

function showView(view, loadData) {
    const target = VIEW_META[view] ? view : 'emp';
    document.querySelectorAll('.nav-item').forEach(function (button) {
        const active = button.dataset.view === target;
        button.classList.toggle('is-active', active);
        if (active) {
            button.setAttribute('aria-current', 'page');
        } else {
            button.removeAttribute('aria-current');
        }
    });
    document.querySelectorAll('.view').forEach(function (section) {
        section.hidden = section.id !== 'view-' + target;
    });
    const titleElement = $('viewTitle');
    const subtitleElement = $('viewSubtitle');
    if (titleElement) {
        titleElement.textContent = VIEW_META[target].title;
    }
    if (subtitleElement) {
        subtitleElement.textContent = VIEW_META[target].subtitle;
    }
    if (loadData) {
        if (target === 'emp') {
            loadEmployees(state.pageNum);
        } else if (target === 'dept') {
            loadDepartments();
        } else if (target === 'stat') {
            loadStatistics();
        }
    }
}

function bindCloseButton(buttonId, modalId) {
    const button = $(buttonId);
    if (button) {
        button.addEventListener('click', function () {
            if (modalId === 'confirmModal') {
                closeConfirm();
            } else {
                closeModal($(modalId));
            }
        });
    }
}

function bindAppEvents() {
    const filterForm = $('empFilterForm');
    if (filterForm) {
        filterForm.addEventListener('submit', function (event) {
            event.preventDefault();
            loadEmployees(1);
        });
    }

    const resetFilterButton = $('resetFilterBtn');
    if (resetFilterButton) {
        resetFilterButton.addEventListener('click', function () {
            if (filterForm) {
                filterForm.reset();
            }
            loadEmployees(1);
        });
    }

    const addButton = $('addEmployeeBtn');
    if (addButton) {
        addButton.addEventListener('click', function () {
            openEmployeeModal(null);
        });
    }

    const tableBody = $('empTableBody');
    if (tableBody) {
        tableBody.addEventListener('change', function (event) {
            const checkbox = event.target.closest('.row-check');
            if (!checkbox) {
                return;
            }
            const empno = Number(checkbox.dataset.empno);
            if (checkbox.checked) {
                state.selectedEmpnos.add(empno);
            } else {
                state.selectedEmpnos.delete(empno);
            }
            syncCheckAll();
            updateBatchDeleteButton();
        });
        tableBody.addEventListener('click', function (event) {
            const actionButton = event.target.closest('button[data-action]');
            if (!actionButton) {
                return;
            }
            const empno = actionButton.dataset.empno;
            if (actionButton.dataset.action === 'edit') {
                openEmployeeModal(empno);
            } else if (actionButton.dataset.action === 'delete') {
                openConfirm({
                    title: '删除员工',
                    message: '确定删除工号 ' + empno + ' 的员工吗？此操作不可恢复。',
                    okText: '删除',
                    onConfirm: function () {
                        return deleteEmployee(empno);
                    }
                });
            }
        });
    }

    const checkAll = $('checkAll');
    if (checkAll) {
        checkAll.addEventListener('change', function () {
            state.employees.forEach(function (employee) {
                const empno = Number(employee.empno);
                if (checkAll.checked) {
                    state.selectedEmpnos.add(empno);
                } else {
                    state.selectedEmpnos.delete(empno);
                }
            });
            document.querySelectorAll('#empTableBody .row-check').forEach(function (checkbox) {
                checkbox.checked = checkAll.checked;
            });
            syncCheckAll();
            updateBatchDeleteButton();
        });
    }

    const batchDeleteButton = $('batchDeleteBtn');
    if (batchDeleteButton) {
        batchDeleteButton.addEventListener('click', function () {
            const empnos = Array.from(state.selectedEmpnos);
            if (empnos.length === 0) {
                return;
            }
            openConfirm({
                title: '批量删除员工',
                message: '确定删除选中的 ' + empnos.length + ' 名员工吗？任意一条失败时整批不会删除。',
                okText: '批量删除',
                onConfirm: function () {
                    return batchDeleteEmployees(empnos);
                }
            });
        });
    }

    const pageSizeSelect = $('pageSizeSelect');
    if (pageSizeSelect) {
        pageSizeSelect.addEventListener('change', function () {
            state.pageSize = Number(pageSizeSelect.value) || 8;
            loadEmployees(1);
        });
    }

    const pagination = $('pagination');
    if (pagination) {
        pagination.addEventListener('click', function (event) {
            const pageButton = event.target.closest('button[data-page]');
            if (!pageButton || pageButton.disabled) {
                return;
            }
            const targetPage = Number(pageButton.dataset.page);
            if (Number.isInteger(targetPage) && targetPage >= 1) {
                loadEmployees(targetPage);
            }
        });
    }

    const addDeptButton = $('addDeptBtn');
    if (addDeptButton) {
        addDeptButton.addEventListener('click', function () {
            openDeptModal(null);
        });
    }

    const deptGrid = $('deptGrid');
    if (deptGrid) {
        deptGrid.addEventListener('click', function (event) {
            const actionButton = event.target.closest('button[data-dept-action]');
            if (!actionButton) {
                return;
            }
            const deptno = actionButton.dataset.deptno;
            const dept = state.departments.find(function (item) {
                return item.deptno === Number(deptno);
            });
            if (actionButton.dataset.deptAction === 'edit') {
                openDeptModal(deptno);
            } else if (actionButton.dataset.deptAction === 'delete') {
                openConfirm({
                    title: '删除部门',
                    message: '确定删除部门「' + (dept ? dept.dname : deptno) + '」（#' + deptno +
                        '）吗？部门下还有员工时会被拒绝。',
                    okText: '删除',
                    onConfirm: function () {
                        return deleteDepartment(deptno);
                    }
                });
            }
        });
    }

    const deptForm = $('deptForm');
    if (deptForm) {
        deptForm.addEventListener('submit', handleDeptFormSubmit);
    }

    const refreshStatButton = $('refreshStatBtn');
    if (refreshStatButton) {
        refreshStatButton.addEventListener('click', function () {
            loadStatistics();
        });
    }

    document.querySelectorAll('.nav-item').forEach(function (button) {
        button.addEventListener('click', function () {
            const view = button.dataset.view;
            if (!VIEW_META[view]) {
                return;
            }
            history.replaceState(null, '', '#' + view);
            showView(view, true);
        });
    });

    window.addEventListener('hashchange', function () {
        showView(getInitialView(), true);
    });

    const logoutButton = $('logoutBtn');
    if (logoutButton) {
        logoutButton.addEventListener('click', handleLogout);
    }

    const employeeForm = $('empForm');
    if (employeeForm) {
        employeeForm.addEventListener('submit', handleEmployeeFormSubmit);
    }

    bindCloseButton('empModalClose', 'empModal');
    bindCloseButton('empCancelBtn', 'empModal');
    bindCloseButton('deptModalClose', 'deptModal');
    bindCloseButton('deptCancelBtn', 'deptModal');
    bindCloseButton('confirmClose', 'confirmModal');
    bindCloseButton('confirmCancelBtn', 'confirmModal');

    ['empModal', 'deptModal'].forEach(function (modalId) {
        const modal = $(modalId);
        if (modal) {
            modal.addEventListener('click', function (event) {
                if (event.target === modal) {
                    closeModal(modal);
                }
            });
        }
    });

    const confirmModal = $('confirmModal');
    if (confirmModal) {
        confirmModal.addEventListener('click', function (event) {
            if (event.target === confirmModal) {
                closeConfirm();
            }
        });
    }

    const confirmOkButton = $('confirmOkBtn');
    if (confirmOkButton) {
        confirmOkButton.addEventListener('click', handleConfirmOk);
    }

    document.addEventListener('keydown', function (event) {
        if (event.key !== 'Escape') {
            return;
        }
        const confirmModalElement = $('confirmModal');
        if (confirmModalElement && !confirmModalElement.hidden) {
            closeConfirm();
            return;
        }
        const deptModalElement = $('deptModal');
        if (deptModalElement && !deptModalElement.hidden) {
            closeModal(deptModalElement);
            return;
        }
        const employeeModalElement = $('empModal');
        if (employeeModalElement && !employeeModalElement.hidden) {
            closeModal(employeeModalElement);
        }
    });
}

async function handleLogout() {
    try {
        await apiFetch('/api/auth/logout', { method: 'POST' });
    } catch (error) {
        // 无论退出接口是否成功，都清理本地登录态并返回登录页。
    } finally {
        clearToken();
        window.location.replace('index.html');
    }
}

/* ---------------- 入口 ---------------- */

document.addEventListener('DOMContentLoaded', function () {
    const page = document.body.dataset.page;
    if (page === 'login') {
        initLoginPage();
    } else if (page === 'app') {
        initAppPage();
    }
});
