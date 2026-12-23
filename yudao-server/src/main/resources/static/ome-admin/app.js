(function () {
  const KEYS = {
    session: 'ome_admin_session_v3',
  };
  const API_BASE = '';
  const PERM = {
    DASHBOARD_QUERY: 'ome:admin:dashboard:query',
    DEVICE_QUERY: 'ome:admin:device:query',
    SHADOW_QUERY: 'ome:admin:shadow:query',
    ALERT_QUERY: 'ome:admin:alert:query',
    OTA_QUERY: 'ome:admin:ota:query',
    USER_QUERY: 'ome:admin:user:query',
    HOME_QUERY: 'ome:admin:home:query',
    SESSION_QUERY: 'ome:admin:session:query',
    EVENT_QUERY: 'ome:admin:event:query',
    CLARIFICATION_QUERY: 'ome:admin:clarification:query',
    BELIEF_QUERY: 'ome:admin:belief:query',
    VOICE_QUERY: 'ome:admin:voice:query',
    CORRECTION_QUERY: 'ome:admin:correction:query',
    QUOTA_QUERY: 'ome:admin:quota:query',
    PIPELINE_QUERY: 'ome:admin:pipeline:query',
    SUBSCRIPTION_QUERY: 'ome:admin:subscription:query',
    ORDER_QUERY: 'ome:admin:order:query',
    TICKET_QUERY: 'ome:admin:ticket:query',
    PRIVACY_QUERY: 'ome:admin:privacy:query',
    STAFF_QUERY: 'ome:admin:staff:query',
    ROLE_QUERY: 'ome:admin:role:query',
    LOG_QUERY: 'ome:admin:log:query',
    SETTING_QUERY: 'ome:admin:setting:query',
    DEVICE_UPDATE: 'ome:admin:device:update',
    DEVICE_DELETE: 'ome:admin:device:delete',
    ALERT_UPDATE: 'ome:admin:alert:update',
    OTA_UPDATE: 'ome:admin:ota:update',
    USER_UPDATE: 'ome:admin:user:update',
    USER_DELETE: 'ome:admin:user:delete',
    SESSION_UPDATE: 'ome:admin:session:update',
    CLARIFICATION_UPDATE: 'ome:admin:clarification:update',
    CORRECTION_UPDATE: 'ome:admin:correction:update',
    PIPELINE_UPDATE: 'ome:admin:pipeline:update',
    SUBSCRIPTION_UPDATE: 'ome:admin:subscription:update',
    ORDER_UPDATE: 'ome:admin:order:update',
    TICKET_UPDATE: 'ome:admin:ticket:update',
    STAFF_UPDATE: 'ome:admin:staff:update',
    STAFF_DELETE: 'ome:admin:staff:delete',
    ROLE_CREATE: 'ome:admin:role:create',
    ROLE_UPDATE: 'ome:admin:role:update',
    ROLE_DELETE: 'ome:admin:role:delete',
    SETTING_UPDATE: 'ome:admin:setting:update',
  };
  const ROLE_LABELS = {
    super_admin: '超级管理员',
    ome_operator: '运营',
    ome_support: '客服',
    ome_device_ops: '设备运维',
    common: '普通角色',
  };
  let cachedData = null;
  let loadingSnapshot = false;

  const DEFAULT_SETTINGS = {
    doorAlert: true,
    powerAlert: true,
    lensAlert: true,
    nightQuiet: true,
    clipDelete: true,
    careSignalOnly: true,
    confidenceHigh: 90,
    confidenceMid: 60,
    quota: {
      recogLimit: 60,
      asrLimit: 60,
      recipeLimit: 25,
      costTarget: 4,
      costLimit: 5,
    },
  };

  const NAV = [
    { group: '总览', items: [{ id: 'dashboard', label: '工作台', perm: PERM.DASHBOARD_QUERY }] },
    {
      group: '运营',
      items: [
        {
          id: 'devices',
          label: '设备管理',
          badge: 'alerts',
          tabs: [
            { id: 'devices', label: '设备中心', perm: PERM.DEVICE_QUERY },
            { id: 'shadows', label: '设备影子', perm: PERM.SHADOW_QUERY },
            { id: 'alerts', label: '设备告警', badge: 'alerts', perm: PERM.ALERT_QUERY },
            { id: 'ota', label: '固件 OTA', perm: PERM.OTA_QUERY },
          ],
        },
        {
          id: 'users',
          label: '用户家庭',
          tabs: [
            { id: 'users', label: '用户账号', perm: PERM.USER_QUERY },
            { id: 'families', label: '家庭空间', perm: PERM.HOME_QUERY },
          ],
        },
        {
          id: 'sessions',
          label: '识别运营',
          badge: 'pending',
          tabs: [
            { id: 'sessions', label: '开门会话', badge: 'sessions', perm: PERM.SESSION_QUERY },
            { id: 'events', label: '识别事件', perm: PERM.EVENT_QUERY },
            { id: 'pending', label: '待确认队列', badge: 'pending', perm: PERM.CLARIFICATION_QUERY },
            { id: 'beliefs', label: '家庭食材', perm: PERM.BELIEF_QUERY },
            { id: 'voices', label: '语音记录', perm: PERM.VOICE_QUERY },
            { id: 'corrections', label: '纠错回流', perm: PERM.CORRECTION_QUERY },
          ],
        },
        {
          id: 'quotas',
          label: '云服务',
          badge: 'pipeline',
          tabs: [
            { id: 'quotas', label: '云配额', perm: PERM.QUOTA_QUERY },
            { id: 'pipeline', label: '管道健康', badge: 'pipeline', perm: PERM.PIPELINE_QUERY },
          ],
        },
        {
          id: 'subscriptions',
          label: '商业服务',
          badge: 'tickets',
          tabs: [
            { id: 'subscriptions', label: '订阅管理', perm: PERM.SUBSCRIPTION_QUERY },
            { id: 'orders', label: '补货订单', perm: PERM.ORDER_QUERY },
            { id: 'tickets', label: '售后工单', badge: 'tickets', perm: PERM.TICKET_QUERY },
          ],
        },
      ],
    },
    {
      group: '系统',
      items: [
        {
          id: 'privacy',
          label: '系统管理',
          tabs: [
            { id: 'privacy', label: '隐私审计', perm: PERM.PRIVACY_QUERY },
            { id: 'staff', label: '运营账号', perm: PERM.STAFF_QUERY },
            { id: 'roles', label: '角色权限', perm: PERM.ROLE_QUERY },
            { id: 'logs', label: '操作日志', perm: PERM.LOG_QUERY },
            { id: 'settings', label: '系统设置', perm: PERM.SETTING_QUERY },
          ],
        },
      ],
    },
  ];

  const TITLES = {
    dashboard: '工作台',
    devices: '设备中心',
    shadows: '设备影子',
    alerts: '设备告警',
    users: '用户账号',
    families: '家庭空间',
    sessions: '开门会话',
    events: '识别事件',
    pending: '待确认队列',
    beliefs: '家庭食材',
    voices: '语音记录',
    corrections: '纠错回流',
    quotas: '云配额',
    pipeline: '管道健康',
    subscriptions: '订阅管理',
    orders: '补货订单',
    ota: '固件 OTA',
    tickets: '售后工单',
    privacy: '隐私审计',
    staff: '运营账号',
    roles: '角色权限',
    logs: '操作日志',
    settings: '系统设置',
  };

  const state = {
    authView: 'login',
    authError: '',
    agreed: false,
    loginDraft: { username: 'admin', password: 'admin123' },
    passwordVisible: false,
    registerDraft: { name: '', phone: '', username: '', role: '运营', password: '', confirm: '' },
    registerPasswordVisible: false,
    registerConfirmVisible: false,
    page: 'dashboard',
    query: {},
    advancedQuery: false,
    drawer: null,
    confirm: null,
    actionMenu: null,
    selectOpen: null,
    userMenuOpen: false,
    profile: null,
    resetContentScroll: false,
  };

  function $(sel) {
    return document.querySelector(sel);
  }

  function esc(value) {
    return String(value == null ? '' : value).replace(/[&<>"']/g, function (ch) {
      return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[ch];
    });
  }

  function read(key, fallback) {
    try {
      const raw = localStorage.getItem(key);
      return raw ? JSON.parse(raw) : fallback;
    } catch (err) {
      return fallback;
    }
  }

  function write(key, value) {
    localStorage.setItem(key, JSON.stringify(value));
  }

  function nowText() {
    const d = new Date();
    const p = function (n) {
      return String(n).padStart(2, '0');
    };
    return (
      d.getFullYear() +
      '-' +
      p(d.getMonth() + 1) +
      '-' +
      p(d.getDate()) +
      ' ' +
      p(d.getHours()) +
      ':' +
      p(d.getMinutes())
    );
  }

  function emptyData() {
    return {
      devices: [],
      alerts: [],
      users: [],
      families: [],
      events: [],
      pending: [],
      corrections: [],
      quotas: [],
      subscriptions: [],
      orders: [],
      ota: [],
      tickets: [],
      privacy: [],
      logs: [],
      sessions: [],
      shadows: [],
      installChecks: [],
      beliefs: [],
      voices: [],
      staff: [],
      roles: [],
      permissionTree: [],
      settings: Object.assign({}, DEFAULT_SETTINGS),
      pipeline: { model: '—', asr: '—', queue: 0, avg: '—', retry: 0, dlq: 0, timeout: 0, stages: [], jobs: [], dead: [] },
    };
  }

  function authHeaders(extra) {
    const headers = Object.assign({
      'Content-Type': 'application/json',
      'tenant-id': '1',
    }, extra || {});
    const current = session();
    if (current && current.token) {
      headers.Authorization = 'Bearer ' + current.token;
    }
    return headers;
  }

  async function api(path, options) {
    const opts = Object.assign({}, options || {});
    const headers = authHeaders();
    if (opts.token) {
      headers.Authorization = 'Bearer ' + opts.token;
      delete opts.token;
    }
    opts.headers = headers;
    const resp = await fetch(API_BASE + path, opts);
    const body = await resp.json().catch(function () { return {}; });
    if (!resp.ok || (body.code != null && body.code !== 0)) {
      throw new Error(body.msg || ('请求失败 ' + resp.status));
    }
    return body.data;
  }

  function getAccounts() {
    const data = cachedData || emptyData();
    return data.staff || [];
  }

  function getData() {
    const base = emptyData();
    if (!cachedData) return base;
    const merged = Object.assign(base, cachedData);
    merged.pipeline = Object.assign(emptyData().pipeline, cachedData.pipeline || {});
    merged.settings = Object.assign({}, DEFAULT_SETTINGS, cachedData.settings || {});
    return merged;
  }

  function saveData(data) {
    cachedData = data;
  }

  function session() {
    return read(KEYS.session, null);
  }

  function setSession(account) {
    write(KEYS.session, account);
  }

  function hasPerm(code) {
    const current = session();
    if (!current) return false;
    const roles = current.roles || [];
    if (roles.indexOf('super_admin') >= 0) return true;
    const permissions = current.permissions || [];
    return permissions.indexOf(code) >= 0;
  }

  function roleText(roles, fallback) {
    const list = (roles || []).filter(function (code) { return code !== 'super_admin'; });
    if (!list.length) {
      if ((roles || []).indexOf('super_admin') >= 0) return ROLE_LABELS.super_admin;
      return fallback || '未分配角色';
    }
    if ((roles || []).indexOf('super_admin') >= 0) return ROLE_LABELS.super_admin;
    return list.map(function (code) { return ROLE_LABELS[code] || code; }).join(' / ');
  }

  function addLog() {}

  async function loadSnapshot() {
    if (!session() || loadingSnapshot) return;
    loadingSnapshot = true;
    try {
      cachedData = await api('/admin-api/ome/admin/snapshot');
    } finally {
      loadingSnapshot = false;
    }
  }

  function toast(text) {
    const el = $('#toast');
    el.hidden = false;
    el.textContent = text;
    clearTimeout(toast.timer);
    toast.timer = setTimeout(function () {
      el.hidden = true;
    }, 1800);
  }

  function tag(text, kind) {
    return '<span class="tag tag--' + kind + '">' + esc(text) + '</span>';
  }

  function statusTag(text) {
    if (/未通过|失败|超时|离线|断电|需清洁|超限|降级|死信/.test(text) || text === '高') return tag(text, 'danger');
    if (/在线|有效|已关闭|已完成|已核销|洁净|正常|已全量|已回流|已通过|已写回|已播报|已确认/.test(text) || text === '通过') return tag(text, 'ok');
    if (/待|处理中|一般|轻微|灰度|催办|采集中|上传中|排队中|需复检|录制中|未知/.test(text) || text === '中') return tag(text, 'warn');
    return tag(text, 'info');
  }

  function qv(key, fallback) {
    const value = state.query[key];
    if (value == null || value === '') return fallback == null ? '' : fallback;
    return value;
  }

  function textHit(value, key) {
    const keyword = String(qv(key)).trim().toLowerCase();
    if (!keyword) return true;
    return String(value == null ? '' : value).toLowerCase().indexOf(keyword) >= 0;
  }

  function keywordHit(values) {
    const keyword = String(qv('keyword')).trim().toLowerCase();
    if (!keyword) return true;
    return (values || []).some(function (value) {
      return String(value == null ? '' : value).toLowerCase().indexOf(keyword) >= 0;
    });
  }

  function selectHit(value, key) {
    const selected = qv(key, 'all');
    return selected === 'all' || String(value) === String(selected);
  }

  function hasAdvancedQuery(fields) {
    return (fields || []).some(function (field) {
      const value = qv(field.key, field.type === 'select' ? 'all' : '');
      if (field.type === 'select') return value && value !== 'all';
      return String(value || '').trim() !== '';
    });
  }

  function renderQueryField(field) {
    if (field.type === 'select') {
      return (
        '<label class="query__item">' +
          '<span>' + field.label + '</span>' +
          renderSelect('q:' + field.key, qv(field.key, 'all'), field.options) +
        '</label>'
      );
    }
    return (
      '<label class="query__item">' +
        '<span>' + field.label + '</span>' +
        '<input data-query="' + field.key + '" placeholder="' + esc(field.placeholder || ('请输入' + field.label)) + '" value="' + esc(qv(field.key)) + '" />' +
      '</label>'
    );
  }

  function queryBar(fields, count, placeholder) {
    const extra = fields || [];
    const advanced = !!state.advancedQuery;
    const advancedActive = hasAdvancedQuery(extra);
    return (
      '<div class="query">' +
        '<div class="query__bar">' +
          '<input class="query__search" data-query="keyword" placeholder="' + esc(placeholder || '请输入关键词搜索') + '" value="' + esc(qv('keyword')) + '" />' +
          '<button type="button" class="btn" data-act="apply-query">查询</button>' +
          '<button type="button" class="btn btn--ghost" data-act="reset-query">重置</button>' +
          (extra.length
            ? '<button type="button" class="btn btn--ghost' + (advanced || advancedActive ? ' is-active' : '') + '" data-act="toggle-advanced-query">' + (advanced ? '收起' : '高级搜索') + '</button>'
            : '') +
          '<span class="query__count">共 ' + count + ' 条</span>' +
        '</div>' +
        (advanced && extra.length
          ? '<div class="query__grid">' + extra.map(renderQueryField).join('') + '</div>'
          : '') +
      '</div>'
    );
  }

  function badges(data) {
    return {
      alerts: data.alerts.filter(function (item) { return item.status !== '已关闭'; }).length,
      pending: data.pending.filter(function (item) { return item.status !== '已确认'; }).length,
      tickets: data.tickets.filter(function (item) { return item.status !== '已完成'; }).length,
      sessions: (data.sessions || []).filter(function (item) { return /采集中|上传中|处理中|上传超时|失败/.test(item.status); }).length,
      pipeline: data.pipeline ? data.pipeline.dlq + data.pipeline.retry : 0,
    };
  }

  function renderLogin() {
    const isRegister = state.authView === 'register';
    return (
      '<div class="login">' +
        '<section class="login__hero">' +
          '<div class="login__brand"><img src="./assets/logo-ome.jpg" alt="" /><strong>元点 Ome</strong></div>' +
          '<h1>家庭食材状态云服务<br />运营管理后台</h1>' +
        '</section>' +
        '<section class="login__panel"><div class="login__card">' +
          (isRegister ? renderRegisterForm() : renderLoginForm()) +
        '</div></section>' +
      '</div>'
    );
  }

  function passwordInput(name, value, placeholder, visible, autocomplete) {
    return (
      '<div class="password-field">' +
        '<input name="' + name + '" type="' + (visible ? 'text' : 'password') + '"' +
          (autocomplete ? ' autocomplete="' + autocomplete + '"' : '') +
          ' placeholder="' + placeholder + '" value="' + esc(value) + '" />' +
        '<button type="button" class="password-toggle" data-password-toggle="' + name + '" aria-label="' + (visible ? '隐藏密码' : '显示密码') + '">' +
          (visible
            ? '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 3l18 18M10.6 10.6A3 3 0 0 0 12 15a3 3 0 0 0 2.4-4.4M9.9 5.1A10.8 10.8 0 0 1 12 5c5 0 9.3 3.1 11 7.5a12.3 12.3 0 0 1-4.2 5.1M6.1 6.1A12.4 12.4 0 0 0 1 12.5C2.7 16.9 7 20 12 20c1.5 0 2.9-.3 4.2-.8"/></svg>'
            : '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M1 12.5C2.7 8.1 7 5 12 5s9.3 3.1 11 7.5C21.3 16.9 17 20 12 20S2.7 16.9 1 12.5z"/><circle cx="12" cy="12.5" r="3"/></svg>') +
        '</button>' +
      '</div>'
    );
  }

  function authErrorText(err, fallback) {
    if (err && err.message === 'Failed to fetch') return '无法连接服务器，请确认后台已启动后重试';
    return (err && err.message) || fallback;
  }

  function renderLoginForm() {
    return (
      '<h2>欢迎回来</h2>' +
      '<p>使用运营账号进入元点 Ome 后台</p>' +
      '<form id="login-form">' +
        '<div class="field"><label>账号或手机号</label><input name="username" autocomplete="username" placeholder="请输入账号或手机号" value="' + esc(state.loginDraft.username) + '" /></div>' +
        '<div class="field"><label>密码</label>' + passwordInput('password', state.loginDraft.password, '请输入密码', state.passwordVisible, 'current-password') + '</div>' +
        '<div class="auth-error">' + esc(state.authError) + '</div>' +
        '<button class="btn btn--block" type="submit">登录</button>' +
      '</form>' +
      '<div class="auth-switch">还没有账号？<button type="button" data-auth="register">去注册</button></div>'
    );
  }

  function renderRegisterForm() {
    return (
      '<h2>创建运营账号</h2>' +
      '<p>注册后默认开通「客服」角色，其他权限由管理员分配</p>' +
      '<form id="register-form">' +
        '<div class="field"><label>姓名</label><input name="name" maxlength="16" placeholder="请输入姓名" value="' + esc(state.registerDraft.name) + '" /></div>' +
        '<div class="field"><label>手机号</label><input name="phone" maxlength="11" placeholder="请输入手机号" value="' + esc(state.registerDraft.phone) + '" /></div>' +
        '<div class="field"><label>账号</label><input name="username" maxlength="20" placeholder="用于登录的账号" value="' + esc(state.registerDraft.username) + '" /></div>' +
        '<div class="field"><label>申请角色</label>' +
          renderSelect('role', state.registerDraft.role, [
            { value: '运营', label: '运营' },
            { value: '客服', label: '客服' },
            { value: '设备运维', label: '设备运维' },
          ], 'select--block') +
        '</div>' +
        '<div class="field"><label>密码</label>' + passwordInput('password', state.registerDraft.password, '至少 6 位', state.registerPasswordVisible) + '</div>' +
        '<div class="field"><label>确认密码</label>' + passwordInput('confirm', state.registerDraft.confirm, '请再次输入密码', state.registerConfirmVisible) + '</div>' +
        '<button type="button" class="auth-agree" data-agree="1"><span class="auth-agree__box ' + (state.agreed ? 'is-on' : '') + '"></span><span>我已阅读并同意《运营后台使用规范》和《隐私与数据访问说明》</span></button>' +
        '<div class="auth-error">' + esc(state.authError) + '</div>' +
        '<button class="btn btn--block" type="submit">注册并进入</button>' +
      '</form>' +
      '<div class="auth-switch">已有账号？<button type="button" data-auth="login">去登录</button></div>'
    );
  }

  function userAvatar(extraClass) {
    const user = session();
    const src = user && user.avatar;
    return (
      '<span class="user-avatar' + (extraClass ? ' ' + extraClass : '') + '">' +
        (src
          ? '<img src="' + esc(src) + '" alt="" />'
          : '<svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="8" r="4" /><path d="M4 20.5c0-4.1 3.6-6.5 8-6.5s8 2.4 8 6.5v.5H4v-.5z" /></svg>') +
      '</span>'
    );
  }

  function renderUserMenu(user) {
    if (!state.userMenuOpen) return '';
    return (
      '<div class="top-user__menu" role="menu">' +
        '<div class="top-user__card">' +
          userAvatar() +
          '<div><strong>' + esc(user.name) + '</strong><span>' + esc(user.role) + ' · ' + esc(user.username) + '</span></div>' +
        '</div>' +
        '<div class="top-user__label">用户设置</div>' +
        '<button type="button" class="top-user__item" role="menuitem" data-open="profile">' +
          '<svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="8" r="3.4" /><path d="M5 19.5c.8-3.4 3.4-5.2 7-5.2s6.2 1.8 7 5.2" /></svg>' +
          '<span>个人资料与密码</span>' +
        '</button>' +
        (hasPerm(PERM.SETTING_QUERY)
          ? '<button type="button" class="top-user__item" role="menuitem" data-page="settings">' +
              '<svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="3" /><path d="M19.4 15a1.7 1.7 0 0 0 .3 1.9l.1.1a2 2 0 1 1-2.8 2.8l-.1-.1a1.7 1.7 0 0 0-1.9-.3 1.7 1.7 0 0 0-1 1.5V21a2 2 0 1 1-4 0v-.2a1.7 1.7 0 0 0-1.1-1.5 1.7 1.7 0 0 0-1.9.3l-.1.1a2 2 0 1 1-2.8-2.8l.1-.1a1.7 1.7 0 0 0 .3-1.9 1.7 1.7 0 0 0-1.5-1H3a2 2 0 1 1 0-4h.2a1.7 1.7 0 0 0 1.5-1.1 1.7 1.7 0 0 0-.3-1.9l-.1-.1a2 2 0 1 1 2.8-2.8l.1.1a1.7 1.7 0 0 0 1.9.3h.1a1.7 1.7 0 0 0 1-1.5V3a2 2 0 1 1 4 0v.2a1.7 1.7 0 0 0 1 1.5 1.7 1.7 0 0 0 1.9-.3l.1-.1a2 2 0 1 1 2.8 2.8l-.1.1a1.7 1.7 0 0 0-.3 1.9v.1a1.7 1.7 0 0 0 1.5 1H21a2 2 0 1 1 0 4h-.2a1.7 1.7 0 0 0-1.4 1z" /></svg>' +
              '<span>系统设置</span>' +
            '</button>'
          : '') +
        '<button type="button" class="top-user__item top-user__item--danger" role="menuitem" data-logout="1">' +
          '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" /><path d="M16 17l5-5-5-5" /><path d="M21 12H9" /></svg>' +
          '<span>退出登录</span>' +
        '</button>' +
      '</div>'
    );
  }

  function renderShell(data) {
    const user = session();
    const count = badges(data);
    const currentNav = findNav(state.page);
    const nav = allowedNav().map(function (group) {
      return (
        '<div class="side__group">' + group.group + '</div>' +
        group.items.map(function (item) {
          const badge = item.badge && count[item.badge] ? '<span class="side__badge">' + count[item.badge] + '</span>' : '';
          const on = currentNav && currentNav.id === item.id;
          return '<button type="button" class="side__item ' + (on ? 'is-on' : '') + '" data-page="' + item.id + '"><span>' + item.label + '</span>' + badge + '</button>';
        }).join('')
      );
    }).join('');

    return (
      '<div class="shell">' +
        '<aside class="side">' +
          '<div class="side__brand"><img src="./assets/logo-ome.jpg" alt="" /><span>元点 Ome 后台</span></div>' +
          nav +
          '<div class="side__foot">云服务运营台</div>' +
        '</aside>' +
        '<section class="main">' +
          '<header class="top">' +
            '<div class="top__title">' + pageTitle() + '</div>' +
            '<div class="top__meta">' +
              '<div class="top-user' + (state.userMenuOpen ? ' is-open' : '') + '">' +
                '<button type="button" class="top-user__btn" data-user-menu="1" aria-haspopup="true" aria-expanded="' + (state.userMenuOpen ? 'true' : 'false') + '">' +
                  userAvatar() +
                  '<span class="top-user__text"><strong>' + esc(user.name) + '</strong><small>' + esc(user.role) + '</small></span>' +
                  '<i class="top-user__arrow" aria-hidden="true"></i>' +
                '</button>' +
                renderUserMenu(user) +
              '</div>' +
            '</div>' +
          '</header>' +
          '<div class="content">' + renderPage(data) + '</div>' +
        '</section>' +
      '</div>' +
      renderDrawer(data) +
      renderConfirmModal()
    );
  }

  function actionMenu(key, items) {
    const open = state.actionMenu && state.actionMenu.key === key;
    const listStyle = open
      ? ' style="right:' + state.actionMenu.right + 'px;top:' + state.actionMenu.top + 'px"'
      : '';
    return (
      '<div class="action-menu' + (open ? ' is-open' : '') + '">' +
        '<button type="button" class="action-menu__btn" data-action-toggle="' + esc(key) + '" data-action-count="' + items.length + '" aria-label="更多操作" aria-haspopup="true" aria-expanded="' + (open ? 'true' : 'false') + '">' +
          '<svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true"><circle cx="5" cy="12" r="1.8" /><circle cx="12" cy="12" r="1.8" /><circle cx="19" cy="12" r="1.8" /></svg>' +
        '</button>' +
        (open
          ? '<div class="action-menu__list"' + listStyle + '>' +
              items.map(function (item) {
                return '<button type="button" class="action-menu__item' + (item.danger ? ' action-menu__item--danger' : '') + '" ' + item.attrs + '>' + esc(item.label) + '</button>';
              }).join('') +
            '</div>'
          : '') +
      '</div>'
    );
  }

  function renderSelect(id, value, options, extraClass) {
    const current = options.find(function (item) { return item.value === value; }) || options[0];
    const open = state.selectOpen === id;
    return (
      '<div class="select' + (extraClass ? ' ' + extraClass : '') + (open ? ' is-open' : '') + '" data-select="' + id + '">' +
        '<button type="button" class="select__btn" data-select-toggle="' + id + '">' +
          '<span>' + esc(current.label) + '</span>' +
          '<i class="select__arrow" aria-hidden="true"></i>' +
        '</button>' +
        (open
          ? '<div class="select__menu">' +
              options.map(function (item) {
                return (
                  '<button type="button" class="select__option' + (item.value === value ? ' is-on' : '') + '" data-select-id="' + id + '" data-select-value="' + esc(item.value) + '">' +
                    '<span>' + esc(item.label) + '</span>' +
                    (item.value === value ? '<i class="select__check" aria-hidden="true"></i>' : '') +
                  '</button>'
                );
              }).join('') +
            '</div>'
          : '') +
        (id === 'role' ? '<input type="hidden" name="role" value="' + esc(value) + '" />' : '') +
      '</div>'
    );
  }


  function table(headers, rows) {
    if (!rows.length) return '<div class="table-card"><div class="empty">没有符合条件的记录</div></div>';
    return (
      '<div class="table-card"><table><thead><tr>' +
        headers.map(function (h) { return '<th>' + h + '</th>'; }).join('') +
      '</tr></thead><tbody>' + rows.join('') + '</tbody></table></div>'
    );
  }

  function allowedTabs(item) {
    if (!item.tabs) return [];
    return item.tabs.filter(function (tab) { return !tab.perm || hasPerm(tab.perm); });
  }

  function allowedNav() {
    return NAV.map(function (group) {
      const items = group.items.filter(function (item) {
        if (item.tabs) return allowedTabs(item).length > 0;
        return !item.perm || hasPerm(item.perm);
      });
      return { group: group.group, items: items };
    }).filter(function (group) { return group.items.length > 0; });
  }

  function navItems() {
    const list = [];
    allowedNav().forEach(function (group) {
      group.items.forEach(function (item) { list.push(item); });
    });
    return list;
  }

  function findNav(page) {
    return navItems().find(function (item) {
      if (item.id === page && (!item.perm || hasPerm(item.perm))) return true;
      return allowedTabs(item).some(function (tab) { return tab.id === page; });
    });
  }

  function ensureAllowedPage() {
    if (findNav(state.page)) return;
    const items = navItems();
    if (!items.length) {
      state.page = '';
      return;
    }
    const first = items[0];
    if (first.tabs) {
      const tabs = allowedTabs(first);
      state.page = tabs.length ? tabs[0].id : first.id;
    } else {
      state.page = first.id;
    }
  }

  function pageTitle() {
    const item = findNav(state.page);
    return item ? item.label : (TITLES[state.page] || '');
  }

  function renderPageTabs(data) {
    const item = findNav(state.page);
    if (!item || !item.tabs) return '';
    const count = badges(data);
    return (
      '<div class="page-tabs">' +
        allowedTabs(item).map(function (tab) {
          const badge = tab.badge && count[tab.badge] ? '<span class="page-tabs__badge">' + count[tab.badge] + '</span>' : '';
          return '<button type="button" class="page-tabs__item' + (state.page === tab.id ? ' is-on' : '') + '" data-page="' + tab.id + '"><span>' + tab.label + '</span>' + badge + '</button>';
        }).join('') +
      '</div>'
    );
  }

  function renderPage(data) {
    if (!findNav(state.page)) {
      if (!navItems().length) {
        return '<div class="card"><h3>当前账号暂无运营后台访问权限</h3><p class="page-note">请联系超级管理员在「系统管理 - 运营账号」中分配角色。</p></div>';
      }
      ensureAllowedPage();
    }
    return renderPageTabs(data) + renderPageBody(data);
  }

  function renderPageBody(data) {
    if (state.page === 'dashboard') return renderDashboard(data);
    if (state.page === 'devices') return renderDevices(data);
    if (state.page === 'shadows') return renderShadows(data);
    if (state.page === 'alerts') return renderAlerts(data);
    if (state.page === 'users') return renderUsers(data);
    if (state.page === 'families') return renderFamilies(data);
    if (state.page === 'sessions') return renderSessions(data);
    if (state.page === 'events') return renderEvents(data);
    if (state.page === 'beliefs') return renderBeliefs(data);
    if (state.page === 'voices') return renderVoices(data);
    if (state.page === 'pipeline') return renderPipeline(data);
    if (state.page === 'pending') return renderPending(data);
    if (state.page === 'corrections') return renderCorrections(data);
    if (state.page === 'quotas') return renderQuotas(data);
    if (state.page === 'subscriptions') return renderSubscriptions(data);
    if (state.page === 'orders') return renderOrders(data);
    if (state.page === 'ota') return renderOta(data);
    if (state.page === 'tickets') return renderTickets(data);
    if (state.page === 'privacy') return renderPrivacy(data);
    if (state.page === 'staff') return renderStaff(data);
    if (state.page === 'roles') return renderRoles(data);
    if (state.page === 'logs') return renderLogs(data);
    return renderSettings();
  }

  function renderDashboard(data) {
    const online = data.devices.filter(function (d) { return d.online; }).length;
    const pending = data.pending.filter(function (d) { return d.status !== '已确认'; }).length;
    const alerts = data.alerts.filter(function (d) { return d.status !== '已关闭'; }).length;
    const avgCost = (data.quotas.length ? data.quotas.reduce(function (sum, item) { return sum + item.cost; }, 0) / data.quotas.length : 0).toFixed(1);
    const commission = data.orders.reduce(function (sum, item) { return sum + item.commission; }, 0).toFixed(1);
    const bars = [42, 55, 48, 63, 70, 66, 81].map(function (n) {
      return '<div class="bar"><span style="height:' + n + '%"></span></div>';
    }).join('');
    return (
      '<div class="kpis">' +
        '<div class="kpi"><div class="kpi__label">在线设备</div><div class="kpi__value">' + online + ' / ' + data.devices.length + '</div><div class="kpi__sub">USB 常供电，断电会告警</div></div>' +
        '<div class="kpi"><div class="kpi__label">今日识别事件</div><div class="kpi__value">1,284</div><div class="kpi__sub">高置信静默入库 71%</div></div>' +
        '<div class="kpi"><div class="kpi__label">待确认队列</div><div class="kpi__value">' + pending + '</div><div class="kpi__sub">中低置信度转入 App 确认</div></div>' +
        '<div class="kpi"><div class="kpi__label">未处理告警</div><div class="kpi__value">' + alerts + '</div><div class="kpi__sub">忘关门、停电、镜头油污</div></div>' +
      '</div>' +
      '<div class="kpis" style="margin-top:14px">' +
        '<div class="kpi"><div class="kpi__label">户均云成本</div><div class="kpi__value">' + avgCost + ' 元</div><div class="kpi__sub">目标 ≤4 元，上限 5 元</div></div>' +
        '<div class="kpi"><div class="kpi__label">有效订阅</div><div class="kpi__value">' + data.subscriptions.filter(function (s) { return s.status === '有效'; }).length + '</div><div class="kpi__sub">第 2 年起 89.9 元/年</div></div>' +
        '<div class="kpi"><div class="kpi__label">本月佣金</div><div class="kpi__value">' + commission + ' 元</div><div class="kpi__sub">跳转下单并核销后归因</div></div>' +
        '<div class="kpi"><div class="kpi__label">待处理工单</div><div class="kpi__value">' + data.tickets.filter(function (t) { return t.status !== '已完成'; }).length + '</div><div class="kpi__sub">安装失败可走全额退</div></div>' +
      '</div>' +
      '<div class="kpis" style="margin-top:14px">' +
        '<div class="kpi"><div class="kpi__label">今日开门会话</div><div class="kpi__value">' + data.sessions.length + '</div><div class="kpi__sub">一次开门到关门记一条会话</div></div>' +
        '<div class="kpi"><div class="kpi__label">异常会话</div><div class="kpi__value">' + data.sessions.filter(function (s) { return /上传超时|失败/.test(s.status); }).length + '</div><div class="kpi__sub">上传超时或处理失败可补偿</div></div>' +
        '<div class="kpi"><div class="kpi__label">今日语音交互</div><div class="kpi__value">' + data.voices.length + '</div><div class="kpi__sub">只保留转写、意图和时延</div></div>' +
        '<div class="kpi"><div class="kpi__label">管道积压</div><div class="kpi__value">' + data.pipeline.queue + '</div><div class="kpi__sub">当前模型 ' + esc(data.pipeline.model) + '</div></div>' +
      '</div>' +
      '<div class="grid-2">' +
        '<div class="card"><h3>近 7 日识别量</h3><div class="bars">' + bars + '</div><div class="legend"><span>周一至周日</span><span>含静默入库与待确认</span></div></div>' +
        '<div class="card"><h3>今日待办</h3>' +
          data.alerts.filter(function (a) { return a.status !== '已关闭'; }).slice(0, 4).map(function (a) {
            return '<div style="display:flex;justify-content:space-between;padding:8px 0;border-bottom:1px solid #eef2f7;font-size:13px"><span>' + esc(a.device + ' · ' + a.type) + '</span>' + statusTag(a.level) + '</div>';
          }).join('') +
        '</div>' +
      '</div>'
    );
  }

  function renderDevices(data) {
    const list = data.devices.filter(function (item) {
      if (!keywordHit([item.id, item.name, item.user, item.city])) return false;
      if (!textHit(item.id, 'id')) return false;
      if (!textHit(item.name, 'name')) return false;
      if (!textHit(item.user, 'user')) return false;
      if (!selectHit(item.city, 'city')) return false;
      if (!selectHit(item.online ? 'online' : 'offline', 'online')) return false;
      if (!selectHit(item.lens, 'lens')) return false;
      if (!selectHit(item.firmware, 'firmware')) return false;
      if (qv('alert', 'all') === 'yes' && !(item.alerts > 0)) return false;
      if (qv('alert', 'all') === 'no' && item.alerts > 0) return false;
      return true;
    });
    const rows = list.map(function (item) {
      const actions = [{ label: '详情', attrs: 'data-open="device:' + esc(item.id) + '"' }];
      if (hasPerm(PERM.DEVICE_UPDATE)) {
        actions.push({ label: '编辑', attrs: 'data-open="device-edit:' + esc(item.deviceId) + '"' });
      }
      if (hasPerm(PERM.DEVICE_DELETE)) {
        actions.push({ label: '删除', attrs: 'data-delete="device" data-id="' + esc(item.deviceId) + '" data-label="' + esc(item.name || item.id) + '"', danger: true });
      }
      const bindTag = item.status === 'unbound' ? statusTag('已解绑') : item.status === 'revoked' ? statusTag('已吊销') : '';
      const alertTag = item.alerts > 0 ? statusTag('告警 ' + item.alerts) : '';
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.name) + '</td><td>' + esc(item.user || '未绑定') + '</td><td>' + esc(item.userId == null ? '—' : item.userId) + '</td><td>' + esc(item.city) + '</td><td>' + statusTag(item.online ? '在线' : '离线') + bindTag + alertTag + '</td><td>' + esc(item.lens) + '</td><td>' + esc(item.firmware) + '</td><td>' + esc(item.lastEvent) + '</td><td>' +
        actionMenu('device:' + item.deviceId, actions) +
        '</td></tr>';
    });
    return '<p class="page-note">设备中心看供电、WiFi、镜头洁净度、门状态和固件，不展示冰箱实时画面。</p>' +
      queryBar([
        { key: 'id', label: '设备号', placeholder: '请输入设备号' },
        { key: 'name', label: '设备名称', placeholder: '请输入设备名称' },
        { key: 'user', label: '绑定用户', placeholder: '请输入用户姓名' },
        { key: 'city', label: '城市', type: 'select', options: [
          { value: 'all', label: '全部城市' },
          { value: '杭州', label: '杭州' },
          { value: '上海', label: '上海' },
          { value: '南京', label: '南京' },
          { value: '苏州', label: '苏州' },
          { value: '宁波', label: '宁波' },
          { value: '合肥', label: '合肥' },
        ] },
        { key: 'online', label: '在线状态', type: 'select', options: [
          { value: 'all', label: '全部状态' },
          { value: 'online', label: '在线' },
          { value: 'offline', label: '离线' },
        ] },
        { key: 'lens', label: '镜头洁净度', type: 'select', options: [
          { value: 'all', label: '全部镜头' },
          { value: '洁净', label: '洁净' },
          { value: '轻微油污', label: '轻微油污' },
          { value: '需清洁', label: '需清洁' },
        ] },
        { key: 'firmware', label: '固件版本', type: 'select', options: [{ value: 'all', label: '全部固件' }].concat((data.ota || []).map(function (v) { return { value: v.version, label: v.version }; })) },
        { key: 'alert', label: '告警情况', type: 'select', options: [
          { value: 'all', label: '全部设备' },
          { value: 'yes', label: '有告警' },
          { value: 'no', label: '无告警' },
        ] },
      ], list.length, '搜索设备号、名称或用户') +
      table(['设备号', '设备名称', '所属账号', '用户 ID', '城市', '状态', '镜头', '固件', '最近事件', '操作'], rows);
  }

  function checkText(ok) {
    return ok ? '通过' : '未通过';
  }

  function renderShadows(data) {
    const list = data.shadows.filter(function (item) {
      if (!keywordHit([item.device, item.user, item.install, item.power])) return false;
      if (!textHit(item.device, 'device')) return false;
      if (!textHit(item.user, 'user')) return false;
      if (!selectHit(item.online ? 'online' : 'offline', 'online')) return false;
      if (!selectHit(item.install, 'install')) return false;
      if (!selectHit(item.power, 'power')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      return '<tr><td>' + esc(item.device) + '</td><td>' + esc(item.user || '未绑定') + '</td><td>' + esc(item.userId == null ? '—' : item.userId) + '</td><td>' + statusTag(item.online ? '在线' : '离线') + '</td><td>' + esc(item.door) + '</td><td>' + statusTag(item.install) + '</td><td>' + esc(item.power) + '</td><td>' + esc(item.heartbeat) + '</td><td><button class="link" data-open="shadow:' + item.device + '">详情</button></td></tr>';
    });
    const checks = data.installChecks.filter(function (item) {
      if (!keywordHit([item.id, item.device, item.user, item.result])) return false;
      if (!textHit(item.device, 'device')) return false;
      if (!textHit(item.user, 'user')) return false;
      if (!selectHit(item.result, 'check')) return false;
      return true;
    });
    const checkRows = checks.map(function (item) {
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.user || '未绑定') + '</td><td>' + esc(item.userId == null ? '—' : item.userId) + '</td><td>' + esc(item.device) + '</td><td>' + statusTag(checkText(item.camera)) + '</td><td>' + statusTag(checkText(item.tof)) + '</td><td>' + statusTag(checkText(item.network)) + '</td><td>' + statusTag(item.result) + '</td><td>' + esc(item.time) + '</td><td><button class="link" data-open="install:' + item.id + '">查看</button></td></tr>';
    });
    return '<p class="page-note">设备影子记录在线、门状态、TOF 读数、安装状态、供电和心跳。首次上电要做安装自检，装错当场发现。</p>' +
      queryBar([
        { key: 'device', label: '设备号', placeholder: '请输入设备号' },
        { key: 'user', label: '所属账号', placeholder: '请输入户主姓名' },
        { key: 'online', label: '在线状态', type: 'select', options: [
          { value: 'all', label: '全部状态' },
          { value: 'online', label: '在线' },
          { value: 'offline', label: '离线' },
        ] },
        { key: 'install', label: '安装状态', type: 'select', options: [
          { value: 'all', label: '全部安装' },
          { value: '已通过', label: '已通过' },
          { value: '需复检', label: '需复检' },
          { value: '未通过', label: '未通过' },
        ] },
        { key: 'power', label: '供电', type: 'select', options: [
          { value: 'all', label: '全部供电' },
          { value: 'USB 常供电', label: 'USB 常供电' },
          { value: '断电', label: '断电' },
        ] },
        { key: 'check', label: '自检结果', type: 'select', options: [
          { value: 'all', label: '全部自检' },
          { value: '通过', label: '通过' },
          { value: '需复检', label: '需复检' },
          { value: '未通过', label: '未通过' },
        ] },
      ], list.length, '搜索设备号或账号') +
      table(['设备号', '所属账号', '用户 ID', '在线', '门状态', '安装', '供电', '最近心跳', '操作'], rows) +
      '<div class="card" style="margin-top:14px"><h3>安装自检记录</h3>' +
      table(['编号', '所属账号', '用户 ID', '设备号', '摄像头', 'TOF', '网络', '结果', '时间', '操作'], checkRows) +
      '</div>';
  }

  function renderSessions(data) {
    const list = data.sessions.filter(function (item) {
      if (!keywordHit([item.id, item.user, item.device, item.status])) return false;
      if (!textHit(item.id, 'id')) return false;
      if (!textHit(item.user, 'user')) return false;
      if (!textHit(item.device, 'device')) return false;
      if (!selectHit(item.status, 'status')) return false;
      if (!selectHit(item.media, 'media')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.user || '未绑定') + '</td><td>' + esc(item.userId == null ? '—' : item.userId) + '</td><td>' + esc(item.device) + '</td><td>' + esc(item.openedAt) + '</td><td>' + esc(item.closedAt) + '</td><td>' + esc(item.duration) + '</td><td>' + statusTag(item.status) + '</td><td>' + item.observations + '</td><td><button class="link" data-open="session:' + item.id + '">详情</button></td></tr>';
    });
    return '<p class="page-note">一次开门到关门是一条会话。状态包括采集中、上传中、处理中、已完成、失败和上传超时。后台只看会话进度，不回放冰箱画面。</p>' +
      queryBar([
        { key: 'id', label: '会话号', placeholder: '请输入会话号' },
        { key: 'user', label: '所属账号', placeholder: '请输入户主姓名' },
        { key: 'device', label: '设备号', placeholder: '请输入设备号' },
        { key: 'status', label: '会话状态', type: 'select', options: [
          { value: 'all', label: '全部状态' },
          { value: '采集中', label: '采集中' },
          { value: '上传中', label: '上传中' },
          { value: '处理中', label: '处理中' },
          { value: '已完成', label: '已完成' },
          { value: '上传超时', label: '上传超时' },
          { value: '失败', label: '失败' },
        ] },
        { key: 'media', label: '媒体状态', type: 'select', options: [
          { value: 'all', label: '全部媒体' },
          { value: '录制中', label: '录制中' },
          { value: '直传对象存储', label: '直传对象存储' },
          { value: '已上传', label: '已上传' },
          { value: '待补传', label: '待补传' },
          { value: '识别后已删除', label: '识别后已删除' },
          { value: '未上传', label: '未上传' },
        ] },
      ], list.length, '搜索会话号、账号或设备号') +
      table(['会话', '所属账号', '用户 ID', '设备号', '开门', '关门', '时长', '状态', '观测', '操作'], rows);
  }

  function renderBeliefs(data) {
    const list = data.beliefs.filter(function (item) {
      if (!keywordHit([item.home, item.user, item.name, item.category, item.zone, item.status, item.source])) return false;
      if (!textHit(item.home, 'home')) return false;
      if (!textHit(item.user, 'user')) return false;
      if (!textHit(item.name, 'name')) return false;
      if (!textHit(item.category, 'category')) return false;
      if (!selectHit(item.zone, 'zone')) return false;
      if (!selectHit(item.status, 'status')) return false;
      if (!selectHit(item.source, 'source')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      return '<tr><td>' + esc(item.home) + '</td><td>' + esc(item.user || '未绑定') + '</td><td>' + esc(item.userId == null ? '—' : item.userId) + '</td><td>' + esc(item.name) + '</td><td>' + esc(item.qty) + '</td><td>' + item.conf + '%</td><td>' + esc(item.expire) + '</td><td>' + esc(item.lastSeen) + '</td><td>' + statusTag(item.status) + '</td><td>' + esc(item.source) + '</td><td><button class="link" data-open="belief:' + item.id + '">详情</button></td></tr>';
    });
    return '<p class="page-note">家庭食材按数量区间、置信度和最后观测时间维护，不是精确库存账本。冷冻区不采集，未覆盖区域允许补录。</p>' +
      queryBar([
        { key: 'home', label: '家庭', placeholder: '请输入家庭名称' },
        { key: 'user', label: '所属账号', placeholder: '请输入户主姓名' },
        { key: 'name', label: '食材', placeholder: '请输入食材名称' },
        { key: 'category', label: '分类', placeholder: '请输入分类' },
        { key: 'zone', label: '区域', type: 'select', options: [
          { value: 'all', label: '全部区域' },
          { value: '冷藏前区', label: '冷藏前区' },
          { value: '冷藏后区', label: '冷藏后区' },
        ] },
        { key: 'status', label: '状态', type: 'select', options: [
          { value: 'all', label: '全部状态' },
          { value: '有效', label: '有效' },
          { value: '待确认', label: '待确认' },
        ] },
        { key: 'source', label: '来源', type: 'select', options: [
          { value: 'all', label: '全部来源' },
          { value: '视觉识别', label: '视觉识别' },
          { value: '语音确认', label: '语音确认' },
          { value: '用户补录', label: '用户补录' },
          { value: '到货核销', label: '到货核销' },
        ] },
      ], list.length, '搜索家庭、账号、食材或分类') +
      table(['家庭', '所属账号', '用户 ID', '食材', '数量区间', '置信度', '预估到期', '最后观测', '状态', '来源', '操作'], rows);
  }

  function renderVoices(data) {
    const list = data.voices.filter(function (item) {
      if (!keywordHit([item.id, item.user, item.device, item.asr, item.intent, item.result])) return false;
      if (!textHit(item.id, 'id')) return false;
      if (!textHit(item.user, 'user')) return false;
      if (!textHit(item.device, 'device')) return false;
      if (!textHit(item.asr, 'asr')) return false;
      if (!selectHit(item.intent, 'intent')) return false;
      if (!selectHit(item.result, 'result')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.user || '未绑定') + '</td><td>' + esc(item.userId == null ? '—' : item.userId) + '</td><td>' + esc(item.device) + '</td><td>' + esc(item.asr) + '</td><td>' + esc(item.intent) + '</td><td>' + item.latency + ' ms</td><td>' + statusTag(item.result) + '</td><td>' + esc(item.time) + '</td><td><button class="link" data-open="voice:' + item.id + '">详情</button></td></tr>';
    });
    return '<p class="page-note">语音记录保留转写文本、意图、工具调用、回复和时延。后台不回放原始音频，用户可关闭语音或删除记录。</p>' +
      queryBar([
        { key: 'id', label: '记录号', placeholder: '请输入记录号' },
        { key: 'user', label: '所属账号', placeholder: '请输入户主姓名' },
        { key: 'device', label: '设备号', placeholder: '请输入设备号' },
        { key: 'asr', label: '转写文本', placeholder: '请输入用户原话' },
        { key: 'intent', label: '意图', type: 'select', options: [
          { value: 'all', label: '全部意图' },
          { value: '澄清确认', label: '澄清确认' },
          { value: '点菜判断', label: '点菜判断' },
          { value: '确认补货', label: '确认补货' },
          { value: '查询食材', label: '查询食材' },
          { value: '今日搭配', label: '今日搭配' },
          { value: '设备控制', label: '设备控制' },
          { value: '删除记录', label: '删除记录' },
        ] },
        { key: 'result', label: '处理结果', type: 'select', options: [
          { value: 'all', label: '全部结果' },
          { value: '已写回食材状态', label: '已写回食材状态' },
          { value: '等待口头确认', label: '等待口头确认' },
          { value: '清单已更新', label: '清单已更新' },
          { value: '已播报', label: '已播报' },
          { value: '配额降级', label: '配额降级' },
          { value: '指令已下发', label: '指令已下发' },
          { value: '未执行删除', label: '未执行删除' },
          { value: '超时兜底', label: '超时兜底' },
        ] },
      ], list.length, '搜索记录号、账号、设备或转写文本') +
      table(['记录', '所属账号', '用户 ID', '设备号', '转写文本', '意图', '时延', '结果', '时间', '操作'], rows);
  }

  function renderPipeline(data) {
    const pipe = data.pipeline;
    const jobs = pipe.jobs.filter(function (item) {
      if (!keywordHit([item.id, item.session, item.user, item.stage, item.status])) return false;
      if (!textHit(item.id, 'id')) return false;
      if (!textHit(item.session, 'session')) return false;
      if (!textHit(item.user, 'user')) return false;
      if (!selectHit(item.status, 'status')) return false;
      return true;
    });
    const jobRows = jobs.map(function (item) {
      const action = /失败|超时/.test(item.status)
        ? (hasPerm(PERM.PIPELINE_UPDATE)
            ? '<button class="link" data-act="retry-job" data-id="' + item.id + '">重试</button>'
            : '<button class="link" data-open="job:' + item.id + '">查看</button>')
        : '<button class="link" data-open="job:' + item.id + '">查看</button>';
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.session) + '</td><td>' + esc(item.user || '未绑定') + '</td><td>' + esc(item.userId == null ? '—' : item.userId) + '</td><td>' + esc(item.stage) + '</td><td>' + statusTag(item.status) + '</td><td>' + esc(item.cost) + '</td><td>' + esc(item.time) + '</td><td>' + action + '</td></tr>';
    });
    const dead = pipe.dead.filter(function (item) {
      return textHit(item.user, 'user');
    });
    const deadRows = dead.map(function (item) {
      const action = hasPerm(PERM.PIPELINE_UPDATE)
        ? '<button class="link" data-act="retry-dlq" data-id="' + item.id + '">重新入队</button>'
        : '<span class="muted">—</span>';
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.session) + '</td><td>' + esc(item.user || '未绑定') + '</td><td>' + esc(item.userId == null ? '—' : item.userId) + '</td><td>' + esc(item.reason) + '</td><td>' + item.retry + '</td><td>' + esc(item.time) + '</td><td>' + action + '</td></tr>';
    });
    return '<p class="page-note">识别管道按会话处理：校验、抽帧、检测、分类识别、跨帧融合，再与上次食材状态对比。失败可重试，超过次数进入死信。</p>' +
      '<div class="kpis">' +
        '<div class="kpi"><div class="kpi__label">排队 / 处理中</div><div class="kpi__value">' + pipe.queue + '</div><div class="kpi__sub">平均处理 ' + esc(pipe.avg) + '</div></div>' +
        '<div class="kpi"><div class="kpi__label">失败待重试</div><div class="kpi__value">' + pipe.retry + '</div><div class="kpi__sub">上传超时 ' + pipe.timeout + ' 条</div></div>' +
        '<div class="kpi"><div class="kpi__label">死信队列</div><div class="kpi__value">' + pipe.dlq + '</div><div class="kpi__sub">重试耗尽后告警</div></div>' +
        '<div class="kpi"><div class="kpi__label">当前模型</div><div class="kpi__value" style="font-size:22px">' + esc(pipe.model) + '</div><div class="kpi__sub">语音模型 ' + esc(pipe.asr) + '</div></div>' +
      '</div>' +
      '<div class="stage-grid">' +
        pipe.stages.map(function (stage) {
          return '<div class="card"><h3>' + esc(stage.name) + '</h3><div class="kpi__value" style="font-size:22px">' + stage.ok + '</div><div class="kpi__sub">失败 ' + stage.fail + ' · ' + esc(stage.note) + '</div></div>';
        }).join('') +
      '</div>' +
      queryBar([
        { key: 'id', label: '任务号', placeholder: '请输入任务号' },
        { key: 'session', label: '会话号', placeholder: '请输入会话号' },
        { key: 'user', label: '所属账号', placeholder: '请输入户主姓名' },
        { key: 'status', label: '任务状态', type: 'select', options: [
          { value: 'all', label: '全部状态' },
          { value: '排队中', label: '排队中' },
          { value: '处理中', label: '处理中' },
          { value: '已完成', label: '已完成' },
          { value: '失败待重试', label: '失败待重试' },
        ] },
      ], jobs.length, '搜索任务号、会话号或账号') +
      table(['任务', '会话', '所属账号', '用户 ID', '当前阶段', '状态', '耗时', '时间', '操作'], jobRows) +
      '<div class="card" style="margin-top:14px"><h3>死信队列</h3>' +
      table(['编号', '会话', '所属账号', '用户 ID', '原因', '已重试', '时间', '操作'], deadRows) +
      '</div>';
  }

  function renderAlerts(data) {
    const list = data.alerts.filter(function (item) {
      if (!keywordHit([item.id, item.user, item.device, item.type, item.detail, item.status])) return false;
      if (!textHit(item.id, 'id')) return false;
      if (!textHit(item.user, 'user')) return false;
      if (!textHit(item.device, 'device')) return false;
      if (!selectHit(item.type, 'type')) return false;
      if (!selectHit(item.level, 'level')) return false;
      if (!selectHit(item.status, 'status')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.user || '未绑定') + '</td><td>' + esc(item.userId == null ? '—' : item.userId) + '</td><td>' + esc(item.device) + '</td><td>' + esc(item.type) + '</td><td>' + statusTag(item.level) + '</td><td>' + esc(item.detail) + '</td><td>' + esc(item.time) + '</td><td>' + statusTag(item.status) + '</td><td><button class="link" data-open="alert:' + item.id + '">' + (hasPerm(PERM.ALERT_UPDATE) ? '处理' : '查看') + '</button></td></tr>';
    });
    return queryBar([
      { key: 'id', label: '告警编号', placeholder: '请输入告警编号' },
      { key: 'user', label: '所属账号', placeholder: '请输入户主姓名' },
      { key: 'device', label: '设备号', placeholder: '请输入设备号' },
      { key: 'type', label: '告警类型', type: 'select', options: [
        { value: 'all', label: '全部类型' },
        { value: '忘关门', label: '忘关门' },
        { value: '停电', label: '停电' },
        { value: '镜头油污', label: '镜头油污' },
        { value: '异常开门', label: '异常开门' },
      ] },
      { key: 'level', label: '级别', type: 'select', options: [
        { value: 'all', label: '全部级别' },
        { value: '高', label: '高' },
        { value: '中', label: '中' },
        { value: '低', label: '低' },
      ] },
      { key: 'status', label: '处理状态', type: 'select', options: [
        { value: 'all', label: '全部状态' },
        { value: '待处理', label: '待处理' },
        { value: '处理中', label: '处理中' },
        { value: '已关闭', label: '已关闭' },
      ] },
    ], list.length, '搜索告警编号、账号或设备号') + table(['编号', '所属账号', '用户 ID', '设备号', '类型', '级别', '说明', '时间', '状态', '操作'], rows);
  }

  function sexText(value) {
    if (value === 1 || value === '1') return '男';
    if (value === 2 || value === '2') return '女';
    return '未设置';
  }

  function renderUsers(data) {
    const list = data.users.filter(function (item) {
      if (!keywordHit([item.id, item.name, item.phone, item.plan])) return false;
      if (!textHit(item.id, 'id')) return false;
      if (!textHit(item.name, 'name')) return false;
      if (!textHit(item.phone, 'phone')) return false;
      if (!selectHit(item.plan, 'plan')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      const actions = [{ label: '详情', attrs: 'data-open="user:' + esc(item.id) + '"' }];
      if (hasPerm(PERM.USER_UPDATE)) {
        actions.push({ label: '编辑', attrs: 'data-open="user-edit:' + esc(item.userId) + '"' });
      }
      if (hasPerm(PERM.USER_DELETE)) {
        actions.push({ label: '删除', attrs: 'data-delete="user" data-id="' + esc(item.userId) + '" data-label="' + esc(item.name || item.phone) + '"', danger: true });
      }
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.name) + '</td><td>' + esc(item.phone) + '</td><td>' + (item.devices == null ? 0 : item.devices) + '</td><td>' + esc(item.plan) + '</td><td>' + statusTag(item.status) + '</td><td>' + esc(item.last) + '</td><td>' +
        actionMenu('user:' + item.userId, actions) +
        '</td></tr>';
    });
    return queryBar([
      { key: 'id', label: '用户 ID', placeholder: '请输入用户 ID' },
      { key: 'name', label: '姓名', placeholder: '请输入姓名' },
      { key: 'phone', label: '手机号', placeholder: '请输入手机号' },
      { key: 'plan', label: '服务方案', type: 'select', options: [
        { value: 'all', label: '全部方案' },
        { value: '首年含云', label: '首年含云' },
        { value: '已订阅', label: '已订阅' },
        { value: '待续费', label: '待续费' },
      ] },
    ], list.length, '搜索用户 ID、姓名或手机号') + table(['用户 ID', '姓名', '手机号', '设备数', '服务', '状态', '最近活跃', '操作'], rows);
  }

  function familyDevicesCell(item) {
    const count = item.deviceCount == null ? (item.device && item.device !== '—' ? 1 : 0) : item.deviceCount;
    if (!count) return '<span class="muted">—</span>';
    const sns = item.device && item.device !== '—' ? item.device.split('、') : [];
    const first = sns[0] || '—';
    const label = count > 1 ? first + ' 等 ' + count + ' 台' : first;
    return '<span title="' + esc(item.device || '') + '">' + esc(label) + '</span>';
  }

  function familyDevicesDetail(item) {
    const devices = Array.isArray(item.devices) ? item.devices : [];
    if (!devices.length) return '<div class="muted">—</div>';
    return '<div>' + devices.map(function (device) {
      return '<div>' + esc(device.id) + (device.name ? '（' + esc(device.name) + '）' : '') + '</div>';
    }).join('') + '</div>';
  }

  function renderFamilies(data) {
    const list = data.families.filter(function (item) {
      if (!keywordHit([item.name, item.owner, item.device, item.city])) return false;
      if (!textHit(item.name, 'name')) return false;
      if (!textHit(item.owner, 'owner')) return false;
      if (!textHit(item.device, 'device')) return false;
      if (!selectHit(item.city, 'city')) return false;
      if (!selectHit(item.care, 'care')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      return '<tr><td>' + esc(item.name) + '</td><td>' + esc(item.owner) + '</td><td>' + item.members + '</td><td>' + esc(item.city) + '</td><td>' + familyDevicesCell(item) + '</td><td>' + esc(item.care) + '</td><td>' + esc(item.updated) + '</td><td><button class="link" data-open="family:' + item.id + '">详情</button></td></tr>';
    });
    return '<p class="page-note">家庭名称为用户自主命名，用于标识设备所属的家庭空间，与设备绑定关系一一对应；亲情守护只提供“有更新 / 长期未更新”，不提供谁拿了什么。</p>' +
      queryBar([
        { key: 'name', label: '家庭', placeholder: '请输入家庭名称' },
        { key: 'owner', label: '户主', placeholder: '请输入户主姓名' },
        { key: 'device', label: '设备号', placeholder: '请输入设备号' },
        { key: 'city', label: '城市', type: 'select', options: [
          { value: 'all', label: '全部城市' },
          { value: '杭州', label: '杭州' },
          { value: '上海', label: '上海' },
          { value: '南京', label: '南京' },
          { value: '苏州', label: '苏州' },
          { value: '宁波', label: '宁波' },
          { value: '合肥', label: '合肥' },
        ] },
        { key: 'care', label: '亲情守护', type: 'select', options: [
          { value: 'all', label: '全部' },
          { value: '已开启', label: '已开启' },
          { value: '未开启', label: '未开启' },
        ] },
      ], list.length, '搜索家庭、户主或设备号') + table(['家庭', '户主', '成员', '城市', '设备', '亲情守护', '最近更新', '操作'], rows);
  }

  function renderEvents(data) {
    const conf = getSettings();
    const high = conf.confidenceHigh;
    const mid = conf.confidenceMid;
    const list = data.events.filter(function (item) {
      if (!keywordHit([item.id, item.user, item.item, item.device, item.tier])) return false;
      if (!textHit(item.id, 'id')) return false;
      if (!textHit(item.user, 'user')) return false;
      if (!textHit(item.item, 'item')) return false;
      if (!textHit(item.device, 'device')) return false;
      const tier = qv('tier', 'all');
      if (tier === 'high' && !(item.conf >= high)) return false;
      if (tier === 'mid' && !(item.conf >= mid && item.conf < high)) return false;
      if (tier === 'low' && !(item.conf < mid)) return false;
      return true;
    });
    const rows = list.map(function (item) {
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.user || '未绑定') + '</td><td>' + esc(item.userId == null ? '—' : item.userId) + '</td><td>' + esc(item.device) + '</td><td>' + esc(item.item) + '</td><td>' + item.conf + '%</td><td>' + esc(item.tier) + '</td><td>' + esc(item.clip) + '</td><td>' + esc(item.time) + '</td></tr>';
    });
    return '<p class="page-note">置信度高于 ' + esc(high) + '% 静默入库，' + esc(mid) + '% 到 ' + esc(high) + '% 开口确认，低于 ' + esc(mid) + '% 进入待确认队列。事件片段按“识别后删除片段”设置处理。</p>' +
      queryBar([
        { key: 'id', label: '事件编号', placeholder: '请输入事件编号' },
        { key: 'user', label: '所属账号', placeholder: '请输入户主姓名' },
        { key: 'device', label: '设备号', placeholder: '请输入设备号' },
        { key: 'item', label: '识别结果', placeholder: '请输入食材名称' },
        { key: 'tier', label: '置信度分层', type: 'select', options: [
          { value: 'all', label: '全部置信度' },
          { value: 'high', label: '高于 ' + high + '%' },
          { value: 'mid', label: mid + '% 到 ' + high + '%' },
          { value: 'low', label: '低于 ' + mid + '%' },
        ] },
      ], list.length, '搜索事件编号、账号、设备或食材') + table(['事件', '所属账号', '用户 ID', '设备号', '识别结果', '置信度', '处理分层', '片段', '时间'], rows);
  }

  function renderPending(data) {
    const list = data.pending.filter(function (item) {
      if (!keywordHit([item.user, item.device, item.guess, item.candidates, item.status])) return false;
      if (!textHit(item.user, 'user')) return false;
      if (!textHit(item.device, 'device')) return false;
      if (!textHit(item.guess + ' ' + item.candidates, 'food')) return false;
      if (!selectHit(item.status, 'status')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      return '<tr><td>' + esc(item.user || '未绑定') + '</td><td>' + esc(item.userId == null ? '—' : item.userId) + '</td><td>' + esc(item.device) + '</td><td>' + esc(item.putAt) + '</td><td>' + esc(item.guess) + '</td><td>' + esc(item.candidates) + '</td><td>' + item.conf + '%</td><td>' + esc(item.wait) + '</td><td>' + statusTag(item.status) + '</td><td><button class="link" data-open="pending:' + item.id + '">查看</button></td></tr>';
    });
    return '<p class="page-note">用户 3 到 5 秒未回应时，事件进入 App 待确认队列。后台可催办，最终由用户确认。</p>' +
      queryBar([
        { key: 'user', label: '所属账号', placeholder: '请输入户主姓名' },
        { key: 'device', label: '设备号', placeholder: '请输入设备号' },
        { key: 'food', label: '食材', placeholder: '请输入当前判断或候选' },
        { key: 'status', label: '确认状态', type: 'select', options: [
          { value: 'all', label: '全部状态' },
          { value: '待用户确认', label: '待用户确认' },
          { value: '已催办', label: '已催办' },
        ] },
      ], list.length, '搜索账号、设备号或食材') + table(['所属账号', '用户 ID', '设备号', '放入时间', '当前判断', '候选', '置信度', '等待', '状态', '操作'], rows);
  }

  function renderCorrections(data) {
    const list = data.corrections.filter(function (item) {
      if (!keywordHit([item.id, item.user, item.from, item.to, item.source, item.used])) return false;
      if (!textHit(item.id, 'id')) return false;
      if (!textHit(item.user, 'user')) return false;
      if (!textHit(item.from, 'from')) return false;
      if (!textHit(item.to, 'to')) return false;
      if (!selectHit(item.source, 'source')) return false;
      if (!selectHit(item.used, 'used')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      const action = hasPerm(PERM.CORRECTION_UPDATE)
        ? '<button class="link" data-act="review-correction" data-id="' + item.id + '">审核回流</button>'
        : '<span class="muted">—</span>';
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.user || '未绑定') + '</td><td>' + esc(item.userId == null ? '—' : item.userId) + '</td><td>' + esc(item.from) + '</td><td>' + esc(item.to) + '</td><td>' + esc(item.source) + '</td><td>' + statusTag(item.used) + '</td><td>' + esc(item.time) + '</td><td>' + action + '</td></tr>';
    });
    return '<p class="page-note">用户改名、点选和语音纠错会回流模型，这是识别越用越准的来源。</p>' +
      queryBar([
        { key: 'id', label: '纠错编号', placeholder: '请输入纠错编号' },
        { key: 'user', label: '所属账号', placeholder: '请输入户主姓名' },
        { key: 'from', label: '原结果', placeholder: '请输入原识别结果' },
        { key: 'to', label: '纠正后', placeholder: '请输入纠正后名称' },
        { key: 'source', label: '纠错来源', type: 'select', options: [
          { value: 'all', label: '全部来源' },
          { value: '用户点选确认', label: '用户点选确认' },
          { value: 'App 改名', label: 'App 改名' },
          { value: '语音短答', label: '语音短答' },
        ] },
        { key: 'used', label: '回流状态', type: 'select', options: [
          { value: 'all', label: '全部状态' },
          { value: '已回流训练集', label: '已回流训练集' },
          { value: '待审核', label: '待审核' },
        ] },
      ], list.length, '搜索纠错编号、账号或识别结果') + table(['编号', '所属账号', '用户 ID', '原结果', '纠正后', '来源', '回流状态', '时间', '操作'], rows);
  }

  function renderQuotas(data) {
    const list = data.quotas.filter(function (item) {
      if (!keywordHit([item.user, item.userId, item.degrade ? '已降级' : '正常'])) return false;
      if (!textHit(item.user, 'user')) return false;
      if (!selectHit(item.degrade ? '已降级' : '正常', 'status')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      const quotaId = (item.homeId == null || item.homeId === '') ? item.userId : item.homeId;
      return '<tr><td>' + esc(item.user || '未绑定') + '</td><td>' + esc(item.userId == null ? '—' : item.userId) + '</td><td>' + item.recog + ' / ' + (item.recogLimit || 60) + '</td><td>' + item.asr + ' / ' + (item.asrLimit || 60) + '</td><td>' + item.recipe + ' / ' + (item.recipeLimit || 25) + '</td><td>' + item.cost.toFixed(1) + ' 元</td><td>' + statusTag(item.degrade ? '已降级' : '正常') + '</td><td><button class="link" data-open="quota:' + esc(quotaId) + '">详情</button></td></tr>';
    });
    return '<p class="page-note">每户每月按配置的配额执行：云端识别、ASR 开放句和菜谱生成。超出后降级为本地模板答案和待确认队列。</p>' +
      queryBar([
        { key: 'user', label: '所属账号', placeholder: '请输入户主姓名' },
        { key: 'status', label: '配额状态', type: 'select', options: [
          { value: 'all', label: '全部状态' },
          { value: '正常', label: '正常' },
          { value: '已降级', label: '已降级' },
        ] },
      ], list.length, '搜索所属账号或用户 ID') + table(['所属账号', '用户 ID', '识别', '开放句', '菜谱', '本月云成本', '状态', '操作'], rows);
  }

  function subscriptionItemsCell(item) {
    const items = Array.isArray(item.items)
      ? item.items.filter(function (line) { return line.enabled !== false; })
      : [];
    if (!items.length) return '<span class="muted">—</span>';
    const first = items[0];
    const label = items.length > 1 ? esc(first.name) + ' 等 ' + items.length + ' 项' : esc(first.name);
    return '<button type="button" class="link order-summary" data-open="subscription:' + esc(item.id) + '" title="' + esc(items.map(function (line) { return line.name; }).join('、')) + '">' + label + '</button>';
  }

  function renderSubscriptions(data) {
    const list = data.subscriptions.filter(function (item) {
      if (!keywordHit([item.id, item.device, item.deviceName, item.starter, item.starterId, item.plan, item.itemSummary, item.status])) return false;
      if (!textHit(item.id, 'id')) return false;
      if (!textHit(item.device + ' ' + item.deviceName, 'device')) return false;
      if (!textHit(item.starter, 'starter')) return false;
      if (!selectHit(item.plan, 'plan')) return false;
      if (!selectHit(item.status, 'status')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      const action = '<button class="link" data-open="subscription:' + item.id + '">详情</button>' +
        (hasPerm(PERM.SUBSCRIPTION_UPDATE)
          ? '<button class="link" data-act="remind-sub" data-id="' + item.id + '">续费提醒</button>'
          : '');
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.device || '—') + '</td><td>' + esc(item.starter || '未绑定') + '</td><td>' + esc(item.starterId == null ? '—' : item.starterId) + '</td><td>' + esc(item.plan) + '</td><td>' + subscriptionItemsCell(item) + '</td><td>' + esc(item.price) + '</td><td>' + esc(item.startTime) + '</td><td>' + esc(item.expire) + '</td><td>' + statusTag(item.status) + '</td><td>' + action + '</td></tr>';
    });
    return '<p class="page-note">订阅按设备归属：同一设备被多个账号添加时，每个账号都能使用该设备的订阅项目；首年云服务含在硬件价内，第 2 年起由 89.9 元/年订阅承接。</p>' +
      queryBar([
        { key: 'id', label: '订阅号', placeholder: '请输入订阅号' },
        { key: 'device', label: '设备', placeholder: '请输入设备号或名称' },
        { key: 'starter', label: '订阅开启者', placeholder: '请输入开启者姓名' },
        { key: 'plan', label: '订阅方案', type: 'select', options: [
          { value: 'all', label: '全部方案' },
          { value: '首年含云', label: '首年含云' },
          { value: '云服务年订', label: '云服务年订' },
        ] },
        { key: 'status', label: '订阅状态', type: 'select', options: [
          { value: 'all', label: '全部状态' },
          { value: '有效', label: '有效' },
          { value: '待续费', label: '待续费' },
        ] },
      ], list.length, '搜索订阅号、设备或开启者') + table(['订阅号', '设备', '订阅开启者', '开启者 ID', '方案', '订阅项目', '价格', '开始时间', '到期日', '状态', '操作'], rows);
  }

  function orderItemsCell(item) {
    const items = Array.isArray(item.items) ? item.items : [];
    if (!items.length) return '<span class="muted">—</span>';
    const first = items[0];
    const skuCount = item.skuCount || items.length;
    const itemCount = item.itemCount || items.reduce(function (sum, line) { return sum + (line.qty || 1); }, 0);
    const label = skuCount > 1
      ? esc(first.name) + ' 等 ' + skuCount + ' 种'
      : esc(first.name) + (first.qty > 1 ? ' ×' + first.qty : '');
    return '<button type="button" class="link order-summary" data-open="order:' + esc(item.id) + '" title="查看订单商品明细">' + label + '</button>' +
      (skuCount > 1 ? '<span class="tag tag--info">共 ' + itemCount + ' 件</span>' : '');
  }

  function renderOrders(data) {
    const list = data.orders.filter(function (item) {
      const itemSummary = item.itemSummary || (Array.isArray(item.items)
        ? item.items.map(function (line) { return line.name; }).join('、')
        : item.items);
      if (!keywordHit([item.id, item.user, item.userId, itemSummary, item.channel, item.verify])) return false;
      if (!textHit(item.id, 'id')) return false;
      if (!textHit(item.user, 'user')) return false;
      if (!textHit(itemSummary, 'items')) return false;
      if (!selectHit(item.channel, 'channel')) return false;
      if (!selectHit(item.verify, 'verify')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      const action = '<button class="link" data-open="order:' + item.id + '">明细</button>' +
        (hasPerm(PERM.ORDER_UPDATE)
          ? '<button class="link" data-act="verify-order" data-id="' + item.id + '">核销</button>'
          : '');
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.user || '未绑定') + '</td><td>' + esc(item.userId == null ? '—' : item.userId) + '</td><td>' + esc(item.channel) + '</td><td>' + orderItemsCell(item) + '</td><td>' + item.amount.toFixed(1) + '</td><td>' + item.commission.toFixed(1) + '</td><td>' + esc(item.jump) + '</td><td>' + statusTag(item.verify) + '</td><td>' + esc(item.time) + '</td><td>' + action + '</td></tr>';
    });
    return '<p class="page-note">补货闭环是清单、比价、跳转下单、到货核销、状态回写。默认不自动下单。</p>' +
      queryBar([
        { key: 'id', label: '订单号', placeholder: '请输入订单号' },
        { key: 'user', label: '所属账号', placeholder: '请输入户主姓名' },
        { key: 'items', label: '商品', placeholder: '请输入商品名称' },
        { key: 'channel', label: '下单渠道', type: 'select', options: [
          { value: 'all', label: '全部渠道' },
          { value: '京东到家', label: '京东到家' },
          { value: '抖音小时达', label: '抖音小时达' },
        ] },
        { key: 'verify', label: '核销状态', type: 'select', options: [
          { value: 'all', label: '全部状态' },
          { value: '已核销', label: '已核销' },
          { value: '待到货', label: '待到货' },
          { value: '未下单', label: '未下单' },
        ] },
      ], list.length, '搜索订单号、账号或商品') + table(['订单', '所属账号', '用户 ID', '渠道', '商品', '金额', '佣金', '跳转', '核销', '时间', '操作'], rows);
  }

  function renderOta(data) {
    const versions = data.ota.filter(function (item) {
      if (!keywordHit([item.version, item.note, item.status])) return false;
      if (!textHit(item.version, 'version')) return false;
      if (!selectHit(item.status, 'otaStatus')) return false;
      return true;
    });
    const rows = versions.map(function (item) {
      const action = hasPerm(PERM.OTA_UPDATE)
        ? '<button class="link" data-act="push-ota" data-id="' + item.version + '">推送</button>'
        : '<span class="muted">—</span>';
      return '<tr><td>' + esc(item.version) + '</td><td>' + esc(item.note) + '</td><td>' + esc(item.coverage) + '</td><td>' + statusTag(item.status) + '</td><td>' + esc(item.time) + '</td><td>' + action + '</td></tr>';
    });
    const versionList = (data.ota || []).map(function (v) { return v.version; }).filter(Boolean);
    const sortedVersions = versionList.slice().sort(function (a, b) {
      const pa = String(a).split('.').map(Number);
      const pb = String(b).split('.').map(Number);
      for (let i = 0; i < Math.max(pa.length, pb.length); i++) {
        const diff = (pb[i] || 0) - (pa[i] || 0);
        if (diff) return diff;
      }
      return 0;
    });
    const latestFirmware = sortedVersions[0] || '';
    const pending = data.devices.filter(function (item) {
      if (latestFirmware && item.firmware === latestFirmware) return false;
      if (!keywordHit([item.id, item.user, item.firmware, item.name])) return false;
      if (!textHit(item.id, 'device')) return false;
      if (!textHit(item.user, 'user')) return false;
      if (!selectHit(item.firmware, 'firmware')) return false;
      return true;
    });
    const devices = pending.map(function (item) {
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.user || '未绑定') + '</td><td>' + esc(item.userId == null ? '—' : item.userId) + '</td><td>' + esc(item.firmware) + '</td><td>' + statusTag(item.online ? '在线' : '离线') + '</td></tr>';
    });
    return queryBar([
      { key: 'version', label: '固件版本', placeholder: '请输入固件版本' },
      { key: 'otaStatus', label: '发布状态', type: 'select', options: [
        { value: 'all', label: '全部状态' },
        { value: '灰度中', label: '灰度中' },
        { value: '已全量', label: '已全量' },
      ] },
      { key: 'device', label: '待升级设备号', placeholder: '请输入设备号' },
      { key: 'user', label: '所属账号', placeholder: '请输入户主姓名' },
      { key: 'firmware', label: '当前固件', type: 'select', options: [{ value: 'all', label: '全部固件' }].concat(versionList.filter(function (v) { return v !== latestFirmware; }).map(function (v) { return { value: v, label: v }; })) },
    ], versions.length + pending.length, '搜索固件版本、设备号或账号') +
      '<div class="stack"><div class="card"><h3>固件版本</h3>' + table(['版本', '说明', '覆盖率', '状态', '发布时间', '操作'], rows) +
      '</div><div class="card"><h3>待升级设备</h3>' + table(['设备号', '所属账号', '用户 ID', '当前固件', '状态'], devices) + '</div></div>';
  }

  function renderTickets(data) {
    const list = data.tickets.filter(function (item) {
      if (!keywordHit([item.id, item.user, item.userId, item.detail, item.type, item.status])) return false;
      if (!textHit(item.id, 'id')) return false;
      if (!textHit(item.user, 'user')) return false;
      if (!textHit(item.detail, 'detail')) return false;
      if (!selectHit(item.type, 'type')) return false;
      if (!selectHit(item.status, 'status')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.user || '未绑定') + '</td><td>' + esc(item.userId == null ? '—' : item.userId) + '</td><td>' + esc(item.type) + '</td><td>' + esc(item.detail) + '</td><td>' + statusTag(item.status) + '</td><td>' + esc(item.time) + '</td><td><button class="link" data-open="ticket:' + item.id + '">处理</button></td></tr>';
    });
    return '<p class="page-note">装不上或安装失败可走全额退款。线材、适配器、镜头盖按耗材处理。</p>' +
      queryBar([
        { key: 'id', label: '工单号', placeholder: '请输入工单号' },
        { key: 'user', label: '所属账号', placeholder: '请输入户主姓名' },
        { key: 'detail', label: '问题说明', placeholder: '请输入关键词' },
        { key: 'type', label: '工单类型', type: 'select', options: [
          { value: 'all', label: '全部类型' },
          { value: '安装失败', label: '安装失败' },
          { value: '耗材更换', label: '耗材更换' },
          { value: '镜头看不清', label: '镜头看不清' },
          { value: '保修咨询', label: '保修咨询' },
        ] },
        { key: 'status', label: '处理状态', type: 'select', options: [
          { value: 'all', label: '全部状态' },
          { value: '待处理', label: '待处理' },
          { value: '处理中', label: '处理中' },
          { value: '已完成', label: '已完成' },
        ] },
      ], list.length, '搜索工单号、账号或问题说明') + table(['工单', '所属账号', '用户 ID', '类型', '说明', '状态', '时间', '操作'], rows);
  }

  function renderPrivacy(data) {
    const list = data.privacy.filter(function (item) {
      if (!keywordHit([item.id, item.action, item.target, item.result])) return false;
      if (!textHit(item.id, 'id')) return false;
      if (!textHit(item.action, 'action')) return false;
      if (!textHit(item.target, 'target')) return false;
      if (!textHit(item.result, 'result')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.action) + '</td><td>' + esc(item.target) + '</td><td>' + esc(item.result) + '</td><td>' + esc(item.time) + '</td></tr>';
    });
    return '<p class="page-note">后台可审计删除、授权和访问结果。不做连续影像直播，也不做人脸识别。</p>' +
      queryBar([
        { key: 'id', label: '审计编号', placeholder: '请输入审计编号' },
        { key: 'action', label: '动作', placeholder: '请输入动作名称' },
        { key: 'target', label: '对象', placeholder: '请输入设备、事件或家庭' },
        { key: 'result', label: '结果', placeholder: '请输入结果关键词' },
      ], list.length, '搜索审计编号、动作、对象或结果') + table(['编号', '动作', '对象', '结果', '时间'], rows);
  }

  function renderStaff(data) {
    const canUpdate = hasPerm(PERM.STAFF_UPDATE);
    const canDelete = hasPerm(PERM.STAFF_DELETE);
    const list = getAccounts().filter(function (item) {
      if (!keywordHit([item.username, item.name, item.phone, item.role])) return false;
      if (!textHit(item.username, 'username')) return false;
      if (!textHit(item.name, 'name')) return false;
      if (!textHit(item.phone, 'phone')) return false;
      if (!selectHit(item.role, 'role')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      const items = [];
      if (canUpdate && !item.superAdmin && item.id != null) {
        items.push({ label: '编辑角色', attrs: 'data-open="staff-edit:' + item.id + '"' });
      }
      if (canDelete && !item.superAdmin && item.id != null) {
        items.push({ label: '删除', attrs: 'data-delete="staff" data-id="' + item.id + '" data-label="' + esc(item.username) + '"', danger: true });
      }
      const ops = items.length ? actionMenu('staff:' + item.id, items) : '<span class="muted">—</span>';
      return '<tr><td>' + esc(item.username) + '</td><td>' + esc(item.name) + '</td><td>' + esc(item.phone) + '</td><td>' + esc(item.email || '—') + '</td><td>' + esc(item.role) + '</td><td>' +
        statusTag(item.statusLabel || (item.status === 0 ? '启用' : '停用')) + '</td><td>' + esc(item.createdAt) + '</td><td>' + ops + '</td></tr>';
    });
    return '<p class="page-note">新同事可通过登录页自助注册，默认开通「客服」角色。超级管理员由系统内置，不在此修改。</p>' +
      queryBar([
        { key: 'username', label: '账号', placeholder: '请输入账号' },
        { key: 'name', label: '姓名', placeholder: '请输入姓名' },
        { key: 'phone', label: '手机号', placeholder: '请输入手机号' },
        { key: 'role', label: '角色', type: 'select', options: [
          { value: 'all', label: '全部角色' },
          { value: '超级管理员', label: '超级管理员' },
          { value: '运营', label: '运营' },
          { value: '客服', label: '客服' },
          { value: '设备运维', label: '设备运维' },
        ] },
      ], list.length, '搜索账号、姓名或手机号') +
      table(['账号', '姓名', '手机号', '邮箱', '角色', '状态', '创建时间', '操作'], rows);
  }

  function renderRoles(data) {
    const roles = data.roles || [];
    const canCreate = hasPerm(PERM.ROLE_CREATE);
    const canUpdate = hasPerm(PERM.ROLE_UPDATE);
    const canDelete = hasPerm(PERM.ROLE_DELETE);
    const rows = roles.map(function (role) {
      const items = [];
      if (canUpdate) {
        items.push({ label: '编辑 / 授权', attrs: 'data-open="role-edit:' + role.id + '"' });
      }
      if (canDelete) {
        items.push({ label: '删除', attrs: 'data-delete="role" data-id="' + role.id + '" data-label="' + esc(role.name) + '"', danger: true });
      }
      const ops = items.length ? actionMenu('role:' + role.id, items) : '<span class="muted">—</span>';
      const count = role.menuIds ? role.menuIds.length : 0;
      return '<tr><td>' + esc(role.name) + '</td><td>' + esc(role.code) + '</td><td>' +
        statusTag(role.statusLabel || (role.status === 0 ? '启用' : '停用')) + '</td><td>' + count + '</td><td>' +
        esc(role.remark || '') + '</td><td>' + ops + '</td></tr>';
    });
    return '<p class="page-note">角色决定运营后台可见的页面和可执行的操作。权限调整后，相关账号刷新页面即可生效。</p>' +
      (canCreate ? '<div style="margin-bottom:12px"><button type="button" class="btn btn--small" data-open="role-new">新建角色</button></div>' : '') +
      table(['角色名称', '角色编码', '状态', '已授权节点', '备注', '操作'], rows);
  }

  function renderLogs(data) {
    const list = data.logs.filter(function (item) {
      if (!keywordHit([item.actor, item.action, item.detail])) return false;
      if (!textHit(item.actor, 'actor')) return false;
      if (!textHit(item.action, 'action')) return false;
      if (!textHit(item.detail, 'detail')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      return '<tr><td>' + esc(item.time) + '</td><td>' + esc(item.actor) + '</td><td>' + esc(item.action) + '</td><td>' + esc(item.detail) + '</td></tr>';
    });
    return queryBar([
      { key: 'actor', label: '操作人', placeholder: '请输入操作人' },
      { key: 'action', label: '动作', placeholder: '请输入动作' },
      { key: 'detail', label: '详情', placeholder: '请输入详情关键词' },
    ], list.length, '搜索操作人、动作或详情') + table(['时间', '操作人', '动作', '详情'], rows);
  }

  function getSettings() {
    const data = getData();
    const conf = Object.assign({}, DEFAULT_SETTINGS, data.settings || {});
    conf.quota = Object.assign({}, DEFAULT_SETTINGS.quota, conf.quota || {});
    return conf;
  }

  function saveSettings(next) {
    const data = getData();
    data.settings = next;
    saveData(data);
  }

  function settingSwitch(key, on) {
    if (!hasPerm(PERM.SETTING_UPDATE)) {
      return '<span class="tag ' + (on ? 'tag--ok' : 'tag--mute') + '">' + (on ? '已开启' : '已关闭') + '</span>';
    }
    return '<button type="button" class="switch' + (on ? ' is-on' : '') + '" data-setting="' + key + '"><i></i></button>';
  }

  function renderSettings() {
    const user = session();
    const conf = getSettings();
    const quota = conf.quota;
    const high = conf.confidenceHigh;
    const mid = conf.confidenceMid;
    return (
      '<div class="settings">' +
        '<p class="page-note">以下开关与策略会实时作用于设备事件告警、语音播报、云端配额与媒体片段处理服务。</p>' +
        '<div class="settings__grid">' +
          '<div class="card">' +
            '<h3>当前账号</h3>' +
            '<div class="kv">' +
              '<span>姓名</span><div>' + esc(user.name) + '</div>' +
              '<span>账号</span><div>' + esc(user.username) + '</div>' +
              '<span>角色</span><div>' + esc(user.role) + '</div>' +
              '<span>手机号</span><div>' + esc(user.phone || '未填写') + '</div>' +
            '</div>' +
          '</div>' +
          '<div class="card">' +
            '<h3>云服务默认配额</h3>' +
            '<div class="kv">' +
              '<span>云端识别</span><div>每户每月 ' + esc(quota.recogLimit) + ' 次</div>' +
              '<span>ASR 开放句</span><div>每户每月 ' + esc(quota.asrLimit) + ' 条</div>' +
              '<span>菜谱生成</span><div>每户每月 ' + esc(quota.recipeLimit) + ' 次</div>' +
              '<span>超限策略</span><div>降级为本地模板答案和待确认队列</div>' +
              '<span>成本目标</span><div>户月 ≤' + esc(quota.costTarget) + ' 元，上限 ' + esc(quota.costLimit) + ' 元</div>' +
            '</div>' +
          '</div>' +
        '</div>' +
        '<div class="settings__grid">' +
          '<div class="card">' +
            '<h3>识别与告警</h3>' +
            '<div class="setting-row"><div><strong>忘关门提醒</strong><span>冷藏门开启 90 秒后告警，关闭后不再产生忘关门告警</span></div>' + settingSwitch('doorAlert', conf.doorAlert) + '</div>' +
            '<div class="setting-row"><div><strong>停电告警</strong><span>设备断电后通知运营和用户，恢复供电自动关闭告警</span></div>' + settingSwitch('powerAlert', conf.powerAlert) + '</div>' +
            '<div class="setting-row"><div><strong>镜头洁净度提醒</strong><span>可用率下降时提示清洁镜头</span></div>' + settingSwitch('lensAlert', conf.lensAlert) + '</div>' +
            '<div class="setting-row"><div><strong>夜间静音</strong><span>22:00 到次日 07:00 降低主动播报频率</span></div>' + settingSwitch('nightQuiet', conf.nightQuiet) + '</div>' +
            '<div class="setting-row"><div><strong>置信度分层</strong><span>高于 ' + esc(high) + '% 静默入库，' + esc(mid) + '% 到 ' + esc(high) + '% 开口确认，低于 ' + esc(mid) + '% 进入待确认队列</span></div></div>' +
          '</div>' +
          '<div class="card">' +
            '<h3>隐私与安全</h3>' +
            '<div class="setting-row"><div><strong>识别后删除片段</strong><span>事件片段抽帧识别后立即删除原片，关闭后保留可回看</span></div>' + settingSwitch('clipDelete', conf.clipDelete) + '</div>' +
            '<div class="setting-row"><div><strong>亲情守护仅结构化信号</strong><span>只返回有更新或长期未更新，不提供谁拿了什么；关闭后返回最近识别摘要</span></div>' + settingSwitch('careSignalOnly', conf.careSignalOnly) + '</div>' +
            '<div class="setting-row"><div><strong>实时画面</strong><span>后台不提供冰箱连续影像直播</span></div><span class="tag tag--mute">已关闭</span></div>' +
            '<div class="setting-row"><div><strong>人脸识别</strong><span>不做身份识别，也不记录取放人</span></div><span class="tag tag--mute">已关闭</span></div>' +
          '</div>' +
        '</div>' +

      '</div>'
    );
  }

  function formField(label, name, value, placeholder, maxlength) {
    return (
      '<div class="field"><label>' + label + '</label>' +
        '<input name="' + name + '" value="' + esc(value == null ? '' : value) + '"' +
          ' placeholder="' + esc(placeholder || '') + '"' +
          (maxlength ? ' maxlength="' + maxlength + '"' : '') + ' />' +
      '</div>'
    );
  }

  function formSelect(label, name, value, options) {
    const list = options.slice();
    if (!list.some(function (item) { return String(item.value) === String(value); })) {
      list.unshift({ value: value == null ? '' : value, label: value == null || value === '' ? '未设置' : String(value) });
    }
    return (
      '<div class="field"><label>' + label + '</label>' +
        '<select name="' + name + '">' +
          list.map(function (item) {
            return '<option value="' + esc(item.value) + '"' + (String(item.value) === String(value) ? ' selected' : '') + '>' + esc(item.label) + '</option>';
          }).join('') +
        '</select>' +
      '</div>'
    );
  }

  function renderConfirmModal() {
    const item = state.confirm;
    if (!item) return '';
    const kinds = { device: '设备', user: '用户', staff: '运营账号', role: '角色' };
    const kind = kinds[item.type] || '记录';
    return (
      '<div class="modal-mask" data-confirm-cancel="1"></div>' +
      '<div class="modal" role="dialog" aria-modal="true">' +
        '<h3>确认删除' + kind + '</h3>' +
        '<p class="muted">删除后将无法恢复，确定要删除' + kind + '「' + esc(item.label || item.id) + '」吗？</p>' +
        '<div class="modal__actions">' +
          '<button type="button" class="btn btn--ghost" data-confirm-cancel="1">取消</button>' +
          '<button type="button" class="btn btn--danger" data-confirm-ok="1" data-type="' + esc(item.type) + '" data-id="' + esc(item.id) + '">确认删除</button>' +
        '</div>' +
      '</div>'
    );
  }

  function renderRoleTree(nodes, selected) {
    const selectedMap = {};
    (selected || []).forEach(function (id) { selectedMap[String(id)] = true; });
    function walk(list) {
      return list.map(function (node) {
        const children = node.children || [];
        return (
          '<div class="perm-node perm-node--' + node.type + '">' +
            '<label class="perm-check">' +
              '<input type="checkbox" name="menus" value="' + node.id + '" data-menu-type="' + node.type + '"' + (selectedMap[String(node.id)] ? ' checked' : '') + ' />' +
              '<span>' + esc(node.name) + '</span>' +
              (node.permission ? '<code class="perm-code">' + esc(node.permission) + '</code>' : '') +
            '</label>' +
            (children.length ? '<div class="perm-children">' + walk(children) + '</div>' : '') +
          '</div>'
        );
      }).join('');
    }
    return '<div class="perm-tree">' + walk(nodes || []) + '</div>';
  }

  function renderDrawer(data) {
    if (!state.drawer) return '';
    const parts = state.drawer.split(':');
    const type = parts[0];
    const id = parts.slice(1).join(':');
    let title = '详情';
    let body = '';
    let actions = '';

    if (type === 'profile') {
      const user = session();
      const profile = state.profile;
      title = '用户设置';
      const loading = profile === null;
      const nickname = loading ? user.name : (profile.nickname || user.name);
      const mobile = loading ? (user.phone || '') : (profile.mobile || '');
      const email = loading ? '' : (profile.email || '');
      body =
        '<div class="profile-card">' +
          userAvatar('user-avatar--lg') +
          '<div><strong>' + esc(user.name) + '</strong><span>' + esc(user.role) + ' · 账号 ' + esc(user.username) + '</span></div>' +
        '</div>' +
        (loading
          ? '<p class="page-note">正在加载账号资料…</p>'
          : '<form id="profile-form">' +
              '<h4 class="drawer__section">基本资料</h4>' +
              formField('昵称', 'nickname', nickname, '请输入昵称', 30) +
              formField('手机号', 'mobile', mobile, '请输入 11 位手机号', 11) +
              formField('邮箱', 'email', email, '选填，用于接收通知', 50) +
            '</form>' +
            '<form id="password-form">' +
              '<h4 class="drawer__section">修改密码</h4>' +
              '<div class="field"><label>旧密码</label><input name="oldPassword" type="password" placeholder="请输入当前密码" autocomplete="current-password" /></div>' +
              '<div class="field"><label>新密码</label><input name="newPassword" type="password" placeholder="6-16 位新密码" autocomplete="new-password" /></div>' +
              '<div class="field"><label>确认新密码</label><input name="confirmPassword" type="password" placeholder="请再次输入新密码" autocomplete="new-password" /></div>' +
            '</form>') +
        (hasPerm(PERM.SETTING_QUERY)
          ? '<div class="card profile-tip">' +
              '<h3>系统设置</h3>' +
              '<p class="page-note">告警提醒、夜间静音、隐私与安全等运营参数可在系统设置中调整。</p>' +
              '<button type="button" class="btn btn--ghost btn--small" data-page="settings">前往系统设置</button>' +
            '</div>'
          : '');
      actions = loading
        ? ''
        : '<button class="btn btn--ghost" type="submit" form="password-form">修改密码</button>' +
          '<button class="btn" type="submit" form="profile-form">保存资料</button>';
    }

    if (type === 'device') {
      const item = data.devices.find(function (d) { return d.id === id; });
      if (!item) return '';
      const shadow = (data.shadows || []).find(function (d) { return d.device === id; });
      title = item.name || item.id;
      body =
        '<div class="device-hero"><img src="./assets/device-ome.png" alt="" /><div><strong>' + esc(item.name || item.id) + '</strong><div class="muted">' + esc(item.room || '') + (item.fridge ? ' · ' + esc(item.fridge) : '') + '</div></div></div>' +
        '<div class="kv" style="margin-top:16px">' +
          '<span>设备名称</span><div>' + esc(item.name) + '</div>' +
          '<span>设备号</span><div>' + esc(item.id) + '</div>' +
          '<span>所属账号</span><div>' + esc(item.user || '未绑定') + '</div><span>用户 ID</span><div>' + esc(item.userId == null ? '—' : item.userId) + '</div>' +
          '<span>绑定状态</span><div>' + (item.status === 'unbound' ? '已解绑' : item.status === 'revoked' ? '已吊销' : '已绑定') + '</div>' +
          '<span>摆放位置</span><div>' + esc(item.room || '未分配') + '</div>' +
          '<span>告警</span><div>' + (item.alerts > 0 ? item.alerts + ' 条' : '无') + '</div>' +
          '<span>在线</span><div>' + (item.online ? '在线' : '离线') + '</div>' +
          '<span>供电</span><div>' + esc(item.power) + '</div>' +
          '<span>WiFi</span><div>' + esc(item.wifi) + '</div>' +
          '<span>镜头</span><div>' + esc(item.lens) + '</div>' +
          '<span>门状态</span><div>' + esc(item.door) + '</div>' +
          '<span>固件</span><div>' + esc(item.firmware) + '</div>' +
          '<span>最近事件</span><div>' + esc(item.lastEvent) + '</div>' +
          (shadow
            ? '<span>安装状态</span><div>' + esc(shadow.install) + '</div>' +
              '<span>TOF</span><div>' + esc(shadow.tof) + '</div>' +
              '<span>最近心跳</span><div>' + esc(shadow.heartbeat) + '</div>' +
              '<span>最近会话</span><div>' + esc(shadow.lastSession) + '</div>'
            : '') +
          (item.settings
            ? '<span>播报</span><div>' + esc(item.settings.broadcast) + '</div>' +
              '<span>夜间静音</span><div>' + (item.settings.nightMute ? '开启' : '关闭') + '</div>' +
              '<span>忘关门提醒</span><div>' + (item.settings.alertDoor ? '开启' : '关闭') + '</div>' +
              '<span>停电提醒</span><div>' + (item.settings.alertPower ? '开启' : '关闭') + '</div>' +
              '<span>异常开门提醒</span><div>' + (item.settings.alertAbnormal ? '开启' : '关闭') + '</div>' +
              '<span>食材识别同意</span><div>' + (item.settings.imageConsent ? '开启' : '关闭') + '</div>' +
              '<span>语音上云同意</span><div>' + (item.settings.voiceConsent ? '开启' : '关闭') + '</div>' +
              '<span>同住人告知</span><div>' + (item.settings.roommateAck ? '已告知' : '未告知') + '</div>'
            : '') +
        '</div>';
      actions = (hasPerm(PERM.DEVICE_DELETE)
          ? '<button class="btn btn--danger-ghost drawer__delete" data-delete="device" data-id="' + item.deviceId + '" data-label="' + esc(item.name || item.id) + '">删除设备</button>'
          : '') +
        (hasPerm(PERM.DEVICE_UPDATE) ? '<button class="btn" data-open="device-edit:' + item.deviceId + '">编辑设备</button>' : '');
    }

    if (type === 'device-edit') {
      const item = data.devices.find(function (d) { return String(d.deviceId) === String(id); });
      if (!item) return '';
      title = '编辑设备';
      body =
        '<form id="device-edit-form" data-id="' + item.deviceId + '">' +
          formField('设备名称', 'name', item.name, '请输入设备名称', 64) +
          formField('设备序列号', 'sn', item.sn, '请输入设备序列号', 64) +
          formSelect('设备类型', 'kind', item.kind, [
            { value: 'ome', label: '冰箱（ome）' },
            { value: 'fridge', label: '冰箱（fridge）' },
            { value: 'camera', label: '摄像头' },
            { value: 'cabinet', label: '储物柜' },
          ]) +
          formField('摆放位置', 'room', item.room, '例如：厨房', 32) +
          formField('固件版本', 'firmware', item.firmware === '—' ? '' : item.firmware, '例如：1.2.4', 32) +
          formSelect('设备状态', 'status', item.status, [
            { value: 'bound', label: '已绑定' },
            { value: 'unbound', label: '已解绑' },
            { value: 'revoked', label: '已吊销' },
          ]) +
        '</form>';
      actions = '<button class="btn btn--ghost" data-close="1">取消</button>' +
        '<button class="btn" type="submit" form="device-edit-form">保存修改</button>';
    }

    if (type === 'shadow') {
      const item = data.shadows.find(function (d) { return d.device === id; });
      if (!item) return '';
      title = item.device + ' 影子';
      body =
        '<div class="kv">' +
          '<span>所属账号</span><div>' + esc(item.user || '未绑定') + '</div><span>用户 ID</span><div>' + esc(item.userId == null ? '—' : item.userId) + '</div>' +
          '<span>在线</span><div>' + (item.online ? '在线' : '离线') + '</div>' +
          '<span>门状态</span><div>' + esc(item.door) + '</div>' +
          '<span>TOF</span><div>' + esc(item.tof) + '</div>' +
          '<span>安装状态</span><div>' + esc(item.install) + '</div>' +
          '<span>供电</span><div>' + esc(item.power) + '</div>' +
          '<span>电量</span><div>' + esc(item.battery) + '</div>' +
          '<span>最近心跳</span><div>' + esc(item.heartbeat) + '</div>' +
          '<span>存储余量</span><div>' + esc(item.storage) + '</div>' +
          '<span>摄像头</span><div>' + esc(item.camera) + '</div>' +
          '<span>麦克风</span><div>' + esc(item.mic) + '</div>' +
          '<span>扬声器</span><div>' + esc(item.speaker) + '</div>' +
          '<span>最近会话</span><div>' + esc(item.lastSession) + '</div>' +
          '<span>影子版本</span><div>' + item.version + '</div>' +
        '</div>';
      actions = hasPerm(PERM.DEVICE_UPDATE)
        ? '<button class="btn" data-act="recheck-install" data-id="' + item.device + '">发起安装自检</button>'
        : '';
    }

    if (type === 'install') {
      const item = data.installChecks.find(function (d) { return d.id === id; });
      if (!item) return '';
      title = '安装自检 ' + item.id;
      body =
        '<div class="kv">' +
          '<span>所属账号</span><div>' + esc(item.user || '未绑定') + '</div><span>用户 ID</span><div>' + esc(item.userId == null ? '—' : item.userId) + '</div>' +
          '<span>设备</span><div>' + esc(item.device) + '</div>' +
          '<span>摄像头</span><div>' + checkText(item.camera) + '</div>' +
          '<span>TOF</span><div>' + checkText(item.tof) + '</div>' +
          '<span>麦克风</span><div>' + checkText(item.mic) + '</div>' +
          '<span>扬声器</span><div>' + checkText(item.speaker) + '</div>' +
          '<span>网络</span><div>' + checkText(item.network) + '</div>' +
          '<span>结果</span><div>' + esc(item.result) + '</div>' +
          '<span>说明</span><div>' + esc(item.note) + '</div>' +
          '<span>时间</span><div>' + esc(item.time) + '</div>' +
        '</div>';
      actions = '';
    }

    if (type === 'session') {
      const item = data.sessions.find(function (d) { return d.id === id; });
      if (!item) return '';
      title = item.id;
      body =
        '<div class="kv">' +
          '<span>所属账号</span><div>' + esc(item.user || '未绑定') + '</div><span>用户 ID</span><div>' + esc(item.userId == null ? '—' : item.userId) + '</div>' +
          '<span>设备</span><div>' + esc(item.device) + '</div>' +
          '<span>区域</span><div>' + esc(item.zone) + '</div>' +
          '<span>开门</span><div>' + esc(item.openedAt) + '</div>' +
          '<span>关门</span><div>' + esc(item.closedAt) + '</div>' +
          '<span>时长</span><div>' + esc(item.duration) + '</div>' +
          '<span>状态</span><div>' + esc(item.status) + '</div>' +
          '<span>媒体</span><div>' + esc(item.media) + '</div>' +
          '<span>观测数</span><div>' + item.observations + '</div>' +
          '<span>模型</span><div>' + esc(item.model) + '</div>' +
          (item.fail ? '<span>失败原因</span><div>' + esc(item.fail) + '</div>' : '') +
        '</div>' +
        sessionTimeline(item);
      actions = /上传超时|失败/.test(item.status) && hasPerm(PERM.SESSION_UPDATE)
        ? '<button class="btn" data-act="retry-session" data-id="' + item.id + '">补偿处理</button>'
        : '';
    }

    if (type === 'belief') {
      const item = data.beliefs.find(function (d) { return d.id === id; });
      if (!item) return '';
      title = item.name;
      body =
        '<div class="kv">' +
          '<span>家庭</span><div>' + esc(item.home) + '</div>' +
          '<span>所属账号</span><div>' + esc(item.user || '未绑定') + '</div><span>用户 ID</span><div>' + esc(item.userId == null ? '—' : item.userId) + '</div>' +
          '<span>分类</span><div>' + esc(item.category) + '</div>' +
          '<span>区域</span><div>' + esc(item.zone) + '</div>' +
          '<span>数量区间</span><div>' + esc(item.qty) + '</div>' +
          '<span>置信度</span><div>' + item.conf + '%</div>' +
          '<span>放入时间</span><div>' + esc(item.added) + '</div>' +
          '<span>预估到期</span><div>' + esc(item.expire) + '</div>' +
          '<span>最后观测</span><div>' + esc(item.lastSeen) + '</div>' +
          '<span>来源会话</span><div>' + esc(item.session) + '</div>' +
          '<span>状态</span><div>' + esc(item.status) + '</div>' +
          '<span>来源</span><div>' + esc(item.source) + '</div>' +
        '</div>';
      actions = '';
    }

    if (type === 'voice') {
      const item = data.voices.find(function (d) { return d.id === id; });
      if (!item) return '';
      title = item.id;
      body =
        '<div class="kv">' +
          '<span>所属账号</span><div>' + esc(item.user || '未绑定') + '</div><span>用户 ID</span><div>' + esc(item.userId == null ? '—' : item.userId) + '</div>' +
          '<span>设备</span><div>' + esc(item.device) + '</div>' +
          '<span>关联会话</span><div>' + esc(item.session) + '</div>' +
          '<span>转写文本</span><div>' + esc(item.asr) + '</div>' +
          '<span>意图</span><div>' + esc(item.intent) + '</div>' +
          '<span>工具调用</span><div>' + esc(item.tools) + '</div>' +
          '<span>回复</span><div>' + esc(item.reply) + '</div>' +
          '<span>时延</span><div>' + item.latency + ' ms</div>' +
          '<span>确认</span><div>' + esc(item.confirm) + '</div>' +
          '<span>结果</span><div>' + esc(item.result) + '</div>' +
          '<span>时间</span><div>' + esc(item.time) + '</div>' +
          '<span>音频</span><div>不留存原始录音</div>' +
        '</div>';
      actions = '';
    }

    if (type === 'job') {
      const item = data.pipeline.jobs.find(function (d) { return d.id === id; });
      if (!item) return '';
      title = item.id;
      body =
        '<div class="kv">' +
          '<span>会话</span><div>' + esc(item.session) + '</div>' +
          '<span>所属账号</span><div>' + esc(item.user || '未绑定') + '</div><span>用户 ID</span><div>' + esc(item.userId == null ? '—' : item.userId) + '</div>' +
          '<span>阶段</span><div>' + esc(item.stage) + '</div>' +
          '<span>状态</span><div>' + esc(item.status) + '</div>' +
          '<span>模型</span><div>' + esc(item.model) + '</div>' +
          '<span>耗时</span><div>' + esc(item.cost) + '</div>' +
          '<span>时间</span><div>' + esc(item.time) + '</div>' +
        '</div>';
      actions = '';
    }

    if (type === 'alert') {
      const item = data.alerts.find(function (d) { return d.id === id; });
      if (!item) return '';
      title = item.type;
      body = '<div class="kv"><span>所属账号</span><div>' + esc(item.user || '未绑定') + '</div><span>用户 ID</span><div>' + esc(item.userId == null ? '—' : item.userId) + '</div><span>设备</span><div>' + esc(item.device) + '</div><span>说明</span><div>' + esc(item.detail) + '</div><span>时间</span><div>' + esc(item.time) + '</div><span>状态</span><div>' + esc(item.status) + '</div></div>';
      actions = hasPerm(PERM.ALERT_UPDATE)
        ? '<button class="btn" data-act="close-alert" data-id="' + item.id + '">标记已处理</button>'
        : '';
    }

    if (type === 'user') {
      const item = data.users.find(function (d) { return d.id === id; });
      if (!item) return '';
      title = item.name;
      body = '<div class="kv"><span>用户 ID</span><div>' + esc(item.id) + '</div><span>手机号</span><div>' + esc(item.phone) + '</div><span>昵称</span><div>' + esc(item.nickname || '—') + '</div><span>邮箱</span><div>' + esc(item.email || '—') + '</div><span>性别</span><div>' + esc(sexText(item.sex)) + '</div><span>生日</span><div>' + esc(item.birthday || '—') + '</div><span>设备数</span><div>' + (item.devices == null ? 0 : item.devices) + '</div><span>服务</span><div>' + esc(item.plan) + '</div><span>最近活跃</span><div>' + esc(item.last) + '</div><span>备注</span><div>' + esc(item.mark || '—') + '</div></div>';
      actions = (hasPerm(PERM.USER_DELETE)
          ? '<button class="btn btn--danger-ghost drawer__delete" data-delete="user" data-id="' + item.userId + '" data-label="' + esc(item.name || item.phone) + '">删除用户</button>'
          : '') +
        (hasPerm(PERM.USER_UPDATE) ? '<button class="btn" data-open="user-edit:' + item.userId + '">编辑用户</button>' : '');
    }

    if (type === 'user-edit') {
      const item = data.users.find(function (d) { return String(d.userId) === String(id); });
      if (!item) return '';
      title = '编辑用户';
      body =
        '<form id="user-edit-form" data-id="' + item.userId + '">' +
          formField('真实姓名', 'name', item.realName, '请输入真实姓名', 30) +
          formField('用户昵称', 'nickname', item.nickname, '请输入用户昵称', 30) +
          formField('手机号', 'mobile', item.mobile || item.phone, '请输入手机号', 11) +
          formField('邮箱', 'email', item.email, '请输入邮箱', 50) +
          formSelect('性别', 'sex', item.sex ? String(item.sex) : '', [
            { value: '', label: '未设置' },
            { value: '1', label: '男' },
            { value: '2', label: '女' },
          ]) +
          '<div class="field"><label>生日</label><input type="date" name="birthday" value="' + esc(item.birthday || '') + '" /></div>' +
          formSelect('状态', 'status', String(item.statusCode == null ? 0 : item.statusCode), [
            { value: '0', label: '正常' },
            { value: '1', label: '停用' },
          ]) +
          '<div class="field"><label>用户备注</label><textarea name="mark" maxlength="255" placeholder="请输入备注">' + esc(item.mark || '') + '</textarea></div>' +
        '</form>';
      actions = '<button class="btn btn--ghost" data-close="1">取消</button>' +
        '<button class="btn" type="submit" form="user-edit-form">保存修改</button>';
    }

    if (type === 'family') {
      const item = data.families.find(function (d) { return d.id === id; });
      if (!item) return '';
      title = item.name;
      body = '<div class="kv"><span>户主</span><div>' + esc(item.owner) + '</div><span>成员</span><div>' + item.members + ' 人</div><span>城市</span><div>' + esc(item.city) + '</div><span>设备数</span><div>' + (item.deviceCount == null ? 0 : item.deviceCount) + ' 台</div><span>设备</span>' + familyDevicesDetail(item) + '<span>亲情守护</span><div>' + esc(item.care) + '</div><span>最近更新</span><div>' + esc(item.updated) + '</div><span>可见信号</span><div>有更新 / 长期未更新</div></div>';
      actions = '';
    }

    if (type === 'pending') {
      const item = data.pending.find(function (d) { return d.id === id; });
      if (!item) return '';
      title = '待确认食材';
      body = '<div class="kv"><span>所属账号</span><div>' + esc(item.user || '未绑定') + '</div><span>用户 ID</span><div>' + esc(item.userId == null ? '—' : item.userId) + '</div><span>设备号</span><div>' + esc(item.device) + '</div><span>放入时间</span><div>' + esc(item.putAt) + '</div><span>当前判断</span><div>' + esc(item.guess) + '</div><span>候选</span><div>' + esc(item.candidates) + '</div><span>置信度</span><div>' + item.conf + '%</div><span>等待</span><div>' + esc(item.wait) + '</div><span>状态</span><div>' + esc(item.status) + '</div></div>';
      actions = hasPerm(PERM.CLARIFICATION_UPDATE)
        ? '<button class="btn" data-act="urge-pending" data-id="' + item.id + '">催办用户确认</button>'
        : '';
    }

    if (type === 'quota') {
      const item = data.quotas.find(function (d) { return String(d.homeId) === String(id) || String(d.userId) === String(id); });
      if (!item) return '';
      title = (item.user || '未绑定') + ' 云配额';
      body =
        '<div class="kv" style="margin-bottom:12px"><span>所属账号</span><div>' + esc(item.user || '未绑定') + '</div><span>用户 ID</span><div>' + esc(item.userId == null ? '—' : item.userId) + '</div></div>' +
        '<div class="quota">' +
          quotaBar('云端识别', item.recog, item.recogLimit || 60) +
          quotaBar('ASR 开放句', item.asr, item.asrLimit || 60) +
          quotaBar('菜谱生成', item.recipe, item.recipeLimit || 25) +
        '</div>' +
        '<p class="page-note" style="margin-top:16px">本月云成本 ' + item.cost.toFixed(1) + ' 元。' + (item.degrade ? '已超限，当前降级为本地模板答案和待确认队列。' : '仍在配额内。') + '</p>';
      actions = '';
    }

    if (type === 'ticket') {
      const item = data.tickets.find(function (d) { return d.id === id; });
      if (!item) return '';
      title = item.type;
      body = '<div class="kv"><span>所属账号</span><div>' + esc(item.user || '未绑定') + '</div><span>用户 ID</span><div>' + esc(item.userId == null ? '—' : item.userId) + '</div><span>类型</span><div>' + esc(item.type) + '</div><span>说明</span><div>' + esc(item.detail) + '</div><span>状态</span><div>' + esc(item.status) + '</div><span>时间</span><div>' + esc(item.time) + '</div></div>';
      actions = hasPerm(PERM.TICKET_UPDATE)
        ? '<button class="btn" data-act="close-ticket" data-id="' + item.id + '">完成工单</button>'
        : '';
    }

    if (type === 'order') {
      const item = data.orders.find(function (d) { return d.id === id; });
      if (!item) return '';
      title = '订单 ' + item.id;
      const lines = Array.isArray(item.items) ? item.items : [];
      const totalQty = lines.reduce(function (sum, line) { return sum + (line.qty || 1); }, 0);
      const goodsTotal = lines.reduce(function (sum, line) { return sum + Number(line.subtotal || 0); }, 0);
      const itemsHtml = lines.length
        ? '<h4 class="drawer__section order-detail__title">商品明细 <span class="muted">' + lines.length + ' 种 · 共 ' + totalQty + ' 件</span></h4>' +
          '<ul class="order-lines">' + lines.map(function (line) {
            const spec = line.spec ? '<span class="order-line__spec">' + esc(line.spec) + '</span>' : '';
            return '<li class="order-line">' +
              '<div class="order-line__main"><strong>' + esc(line.name) + '</strong>' + spec + '</div>' +
              '<div class="order-line__meta"><span class="muted">¥' + Number(line.price || 0).toFixed(2) + ' × ' + (line.qty || 1) + '</span><strong>¥' + Number(line.subtotal || 0).toFixed(2) + '</strong></div>' +
            '</li>';
          }).join('') + '</ul>' +
          '<div class="order-total"><span>商品小计</span><strong>¥' + goodsTotal.toFixed(2) + '</strong></div>'
        : '<p class="page-note" style="margin-top:16px">该订单暂无商品明细。</p>';
      body =
        '<div class="kv">' +
          '<span>订单号</span><div>' + esc(item.id) + '</div>' +
          '<span>所属账号</span><div>' + esc(item.user || '未绑定') + '</div>' +
          '<span>用户 ID</span><div>' + esc(item.userId == null ? '—' : item.userId) + '</div>' +
          '<span>下单渠道</span><div>' + esc(item.channel) + '</div>' +
          '<span>金额</span><div>¥' + Number(item.amount || 0).toFixed(2) + '</div>' +
          '<span>运费</span><div>¥' + Number(item.freight || 0).toFixed(2) + '</div>' +
          '<span>佣金</span><div>¥' + Number(item.commission || 0).toFixed(2) + '</div>' +
          '<span>跳转状态</span><div>' + esc(item.jump) + '</div>' +
          '<span>核销状态</span><div>' + statusTag(item.verify) + '</div>' +
          '<span>下单时间</span><div>' + esc(item.time) + '</div>' +
        '</div>' + itemsHtml;
      actions = hasPerm(PERM.ORDER_UPDATE)
        ? '<button class="btn" data-act="verify-order" data-id="' + item.id + '">核销</button>'
        : '';
    }

    if (type === 'subscription') {
      const item = data.subscriptions.find(function (d) { return d.id === id; });
      if (!item) return '';
      title = '订阅 ' + item.id;
      const lines = Array.isArray(item.items) ? item.items : [];
      const enabledCount = lines.filter(function (line) { return line.enabled !== false; }).length;
      const itemsHtml = lines.length
        ? '<h4 class="drawer__section order-detail__title">订阅项目 <span class="muted">启用 ' + enabledCount + ' / ' + lines.length + ' 项</span></h4>' +
          '<ul class="order-lines">' + lines.map(function (line) {
            return '<li class="order-line">' +
              '<div class="order-line__main"><strong>' + esc(line.name || line.code) + '</strong><span class="order-line__spec">' + esc(line.code || '') + '</span></div>' +
              '<div class="order-line__meta">' + statusTag(line.enabled === false ? '未启用' : '已启用') + '</div>' +
            '</li>';
          }).join('') + '</ul>'
        : '<p class="page-note" style="margin-top:16px">该订阅暂无订阅项目。</p>';
      body =
        '<div class="kv">' +
          '<span>订阅号</span><div>' + esc(item.id) + '</div>' +
          '<span>设备</span><div>' + esc(item.device || '—') + (item.deviceName ? '（' + esc(item.deviceName) + '）' : '') + '</div>' +
          '<span>订阅开启者</span><div>' + esc(item.starter || '未绑定') + '</div>' +
          '<span>开启者 ID</span><div>' + esc(item.starterId == null ? '—' : item.starterId) + '</div>' +
          '<span>方案</span><div>' + esc(item.plan) + '</div>' +
          '<span>价格</span><div>' + esc(item.price) + '</div>' +
          '<span>开始时间</span><div>' + esc(item.startTime) + '</div>' +
          '<span>到期日</span><div>' + esc(item.expire || '—') + '</div>' +
          '<span>续费方式</span><div>' + esc(item.autoRenew || '—') + '</div>' +
          '<span>状态</span><div>' + statusTag(item.status) + '</div>' +
        '</div>' + itemsHtml;
      actions = hasPerm(PERM.SUBSCRIPTION_UPDATE)
        ? '<button class="btn" data-act="remind-sub" data-id="' + item.id + '">续费提醒</button>'
        : '';
    }

    if (type === 'staff-edit') {
      const item = (data.staff || []).find(function (d) { return String(d.id) === String(id); });
      if (!item) return '';
      const roles = data.roles || [];
      const selected = item.roleIds || [];
      title = '编辑运营账号';
      body =
        '<form id="staff-edit-form" data-id="' + item.id + '">' +
          '<div class="field"><label>登录账号</label><input value="' + esc(item.username) + '" disabled /></div>' +
          formField('姓名', 'nickname', item.name, '请输入姓名', 30) +
          formField('手机号', 'mobile', item.phone || '', '请输入 11 位手机号', 11) +
          formSelect('账号状态', 'status', String(item.status == null ? 0 : item.status), [
            { value: '0', label: '启用' },
            { value: '1', label: '停用' },
          ]) +
          '<div class="field"><label>分配角色</label>' +
            (roles.length
              ? '<div class="perm-list">' + roles.map(function (role) {
                  return '<label class="perm-check"><input type="checkbox" name="roleIds" value="' + role.id + '"' +
                    (selected.indexOf(role.id) >= 0 ? ' checked' : '') + ' />' +
                    '<span>' + esc(role.name) + ' <code class="perm-code">' + esc(role.code) + '</code></span></label>';
                }).join('') + '</div>'
              : '<p class="page-note">暂无可分配角色，请先在「角色权限」中创建。</p>') +
          '</div>' +
          '<div class="field"><label>备注</label><textarea name="remark" maxlength="255" placeholder="选填">' + esc(item.remark || '') + '</textarea></div>' +
        '</form>';
      actions = '<button class="btn btn--ghost" data-close="1">取消</button>' +
        '<button class="btn" type="submit" form="staff-edit-form">保存修改</button>';
    }

    if (type === 'role-new' || type === 'role-edit') {
      const role = type === 'role-edit'
        ? (data.roles || []).find(function (d) { return String(d.id) === String(id); })
        : null;
      if (type === 'role-edit' && !role) return '';
      title = type === 'role-new' ? '新建角色' : '编辑角色与权限';
      body =
        '<form id="role-form" data-id="' + (role ? role.id : '') + '">' +
          formField('角色名称', 'name', role ? role.name : '', '例如：运营', 30) +
          formField('角色编码', 'code', role ? role.code : '', '例如：ome_operator', 64) +
          formSelect('角色状态', 'status', String(role && role.status != null ? role.status : 0), [
            { value: '0', label: '启用' },
            { value: '1', label: '停用' },
          ]) +
          formField('排序', 'sort', role && role.sort != null ? role.sort : 10, '数字越小越靠前', 4) +
          formField('备注', 'remark', role ? role.remark : '', '选填', 255) +
          '<div class="field"><label>菜单与操作权限</label>' +
            renderRoleTree(data.permissionTree || [], role ? role.menuIds : []) +
            '<p class="page-note" style="margin-top:8px">勾选页面或按钮权限时会自动包含其上级目录。</p>' +
          '</div>' +
        '</form>';
      actions = '<button class="btn btn--ghost" data-close="1">取消</button>' +
        '<button class="btn" type="submit" form="role-form">保存</button>';
    }

    return '<div class="drawer-mask" data-close="1"></div>' +
      '<aside class="drawer" role="dialog" aria-modal="true">' +
        '<div class="drawer__head"><h3>' + esc(title) + '</h3>' +
          '<button type="button" class="drawer__close" data-close="1" aria-label="关闭">×</button>' +
        '</div>' +
        '<div class="drawer__body">' + body + '</div>' +
        (actions ? '<div class="drawer__actions">' + actions + '</div>' : '') +
      '</aside>';
  }

  function sessionTimeline(item) {
    const steps = [
      { name: '开门采集', done: true },
      { name: '媒体上传', done: /已上传|识别后已删除|直传对象存储/.test(item.media) || item.status === '处理中' || item.status === '已完成' },
      { name: '关门提交', done: item.closedAt !== '—' },
      { name: '识别估计', done: item.status === '已完成' || item.status === '处理中' },
      { name: '状态回写', done: item.status === '已完成' },
    ];
    if (item.status === '采集中') steps[0].now = true;
    if (item.status === '上传中') steps[1].now = true;
    if (item.status === '处理中') steps[3].now = true;
    if (item.status === '上传超时') steps[1].fail = true;
    if (item.status === '失败') steps[1].fail = true;
    return (
      '<div class="timeline">' +
        steps.map(function (step) {
          const kind = step.fail ? 'is-fail' : step.now ? 'is-now' : step.done ? 'is-done' : '';
          const text = step.fail ? '未完成' : step.now ? '进行中' : step.done ? '已完成' : '未开始';
          return '<div class="timeline__item ' + kind + '"><i class="timeline__dot"></i><div><strong>' + step.name + '</strong><span>' + text + '</span></div></div>';
        }).join('') +
      '</div>'
    );
  }

  function quotaBar(label, used, total) {
    const pct = Math.min(100, Math.round((used / total) * 100));
    return '<div class="quota__row"><div class="quota__meta"><span>' + label + '</span><span>' + used + ' / ' + total + '</span></div><div class="progress"><i style="width:' + pct + '%"></i></div></div>';
  }

  function render() {
    const app = $('#app');
    if (!session()) {
      app.innerHTML = renderLogin();
      return;
    }
    if (!cachedData) {
      app.innerHTML = '<div class="login"><section class="login__panel"><div class="login__card"><h2>正在加载运营数据</h2><p>正在从云端同步设备、会话和工单。</p></div></section></div>';
      loadSnapshot().then(render).catch(function (err) {
        localStorage.removeItem(KEYS.session);
        state.authError = err.message || '加载失败，请重新登录';
        render();
      });
      return;
    }
    const side = document.querySelector('.side');
    const sideScroll = side ? side.scrollTop : 0;
    const content = document.querySelector('.content');
    const contentScroll = content ? content.scrollTop : 0;
    app.innerHTML = renderShell(getData());
    const nextSide = document.querySelector('.side');
    if (nextSide) nextSide.scrollTop = sideScroll;
    const nextContent = document.querySelector('.content');
    if (nextContent) nextContent.scrollTop = state.resetContentScroll ? 0 : contentScroll;
    state.resetContentScroll = false;
    window.scrollTo(0, 0);
    document.querySelectorAll('[data-query]').forEach(function (input) {
      input.addEventListener('input', function () {
        const key = input.getAttribute('data-query');
        const pos = input.selectionStart;
        state.query[key] = input.value;
        render();
        const again = document.querySelector('[data-query="' + key + '"]');
        if (again) {
          again.focus();
          again.setSelectionRange(pos, pos);
        }
      });
    });
  }

  function closeSelect() {
    if (!state.selectOpen) return;
    state.selectOpen = null;
    const open = document.querySelector('.select.is-open');
    if (!open) return;
    open.classList.remove('is-open');
    const menu = open.querySelector('.select__menu');
    if (menu) menu.remove();
  }

  function closeActionMenu() {
    if (!state.actionMenu) return;
    state.actionMenu = null;
    const open = document.querySelector('.action-menu.is-open');
    if (!open) return;
    open.classList.remove('is-open');
    const menu = open.querySelector('.action-menu__list');
    if (menu) menu.remove();
  }

  function captureAuthDraft() {
    const loginForm = $('#login-form');
    if (loginForm) {
      state.loginDraft = {
        username: loginForm.username.value,
        password: loginForm.password.value,
      };
    }
    const registerForm = $('#register-form');
    if (registerForm) {
      state.registerDraft = {
        name: registerForm.name.value,
        phone: registerForm.phone.value,
        username: registerForm.username.value,
        role: registerForm.role.value,
        password: registerForm.password.value,
        confirm: registerForm.confirm.value,
      };
    }
  }

  async function applyPermissionInfo(baseSession) {
    const info = await api('/admin-api/system/auth/get-permission-info', { token: baseSession.token });
    const user = (info && info.user) || {};
    const roles = (info && info.roles) || [];
    const permissions = (info && info.permissions) || [];
    const merged = Object.assign({}, baseSession, {
      username: user.username || baseSession.username,
      name: user.nickname || baseSession.username,
      role: roleText(roles, baseSession.role),
      roles: roles,
      permissions: permissions,
    });
    setSession(merged);
    return merged;
  }

  async function login(form) {
    const username = form.username.value.trim();
    const password = form.password.value;
    state.loginDraft = { username: username, password: password };
    try {
      const data = await api('/admin-api/system/auth/login', {
        method: 'POST',
        body: JSON.stringify({ username: username, password: password }),
      });
      await applyPermissionInfo({
        username: username,
        token: data.accessToken,
        userId: data.userId,
      });
      cachedData = null;
      state.authError = '';
      state.page = 'dashboard';
      ensureAllowedPage();
      render();
    } catch (err) {
      state.authError = authErrorText(err, '账号或密码不正确');
      render();
    }
  }

  async function register(form) {
    const name = form.name.value.trim();
    const phone = form.phone.value.trim();
    const username = form.username.value.trim();
    const role = form.role.value;
    const password = form.password.value;
    const confirm = form.confirm.value;
    state.registerDraft = { name: name, phone: phone, username: username, role: role, password: password, confirm: confirm };
    if (!name) return fail('请输入姓名');
    if (!/^1\d{10}$/.test(phone)) return fail('请输入正确的手机号');
    if (!username) return fail('请输入账号');
    if (password.length < 6) return fail('密码至少 6 位');
    if (password !== confirm) return fail('两次输入的密码不一致');
    if (!state.agreed) return fail('请先同意使用规范和隐私说明');
    try {
      const data = await api('/admin-api/ome/admin/register', {
        method: 'POST',
        body: JSON.stringify({ name: name, phone: phone, username: username, role: role, password: password }),
      });
      await applyPermissionInfo({
        username: username,
        phone: phone,
        token: data.accessToken,
        userId: data.userId,
      });
      cachedData = null;
      state.authError = '';
      state.agreed = false;
      state.page = 'dashboard';
      ensureAllowedPage();
      toast('注册成功，默认角色为客服');
      render();
    } catch (err) {
      fail(authErrorText(err, '注册失败'));
    }
  }

  function fail(message) {
    state.authError = message;
    render();
  }

  function formValue(form, key) {
    const el = form.elements[key];
    return el ? String(el.value == null ? '' : el.value).trim() : '';
  }

  async function saveDeviceEdit(form) {
    const deviceId = form.getAttribute('data-id');
    const name = formValue(form, 'name');
    if (!name) {
      toast('请输入设备名称');
      return;
    }
    const payload = {
      name: name,
      sn: formValue(form, 'sn'),
      kind: formValue(form, 'kind'),
      room: formValue(form, 'room'),
      firmware: formValue(form, 'firmware'),
      status: formValue(form, 'status'),
    };
    try {
      await api('/admin-api/ome/admin/devices/' + encodeURIComponent(deviceId), {
        method: 'PUT',
        body: JSON.stringify(payload),
      });
      await loadSnapshot();
      state.drawer = null;
      toast('设备已修改');
      render();
    } catch (err) {
      toast(err.message || '修改设备失败');
    }
  }

  async function saveUserEdit(form) {
    const userId = form.getAttribute('data-id');
    const nickname = formValue(form, 'nickname');
    const mobile = formValue(form, 'mobile');
    if (!nickname) {
      toast('请输入用户昵称');
      return;
    }
    if (!/^1\d{10}$/.test(mobile)) {
      toast('请输入正确的手机号');
      return;
    }
    const payload = {
      name: formValue(form, 'name'),
      nickname: nickname,
      mobile: mobile,
      email: formValue(form, 'email'),
      sex: formValue(form, 'sex') ? Number(formValue(form, 'sex')) : null,
      birthday: formValue(form, 'birthday') || null,
      status: Number(formValue(form, 'status')),
      mark: formValue(form, 'mark'),
    };
    try {
      await api('/admin-api/ome/admin/users/' + encodeURIComponent(userId), {
        method: 'PUT',
        body: JSON.stringify(payload),
      });
      await loadSnapshot();
      state.drawer = null;
      toast('用户已修改');
      render();
    } catch (err) {
      toast(err.message || '修改用户失败');
    }
  }

  async function saveStaffEdit(form) {
    const id = form.getAttribute('data-id');
    const nickname = formValue(form, 'nickname');
    const mobile = formValue(form, 'mobile');
    if (!nickname) {
      toast('请输入姓名');
      return;
    }
    if (mobile && !/^1\d{10}$/.test(mobile)) {
      toast('请输入正确的手机号');
      return;
    }
    const roleInputs = form.querySelectorAll('input[name="roleIds"]');
    const payload = {
      nickname: nickname,
      mobile: mobile,
      status: Number(formValue(form, 'status') || 0),
      remark: formValue(form, 'remark'),
    };
    if (roleInputs.length) {
      payload.roleIds = Array.from(form.querySelectorAll('input[name="roleIds"]:checked')).map(function (el) {
        return Number(el.value);
      });
    }
    const current = session();
    const selfEdit = current && String(current.userId) === String(id);
    try {
      await api('/admin-api/ome/admin/staff/' + encodeURIComponent(id), {
        method: 'PUT',
        body: JSON.stringify(payload),
      });
      if (selfEdit) {
        await applyPermissionInfo(current);
        if (!navItems().length) {
          cachedData = null;
          state.drawer = null;
          localStorage.removeItem(KEYS.session);
          state.authView = 'login';
          state.authError = '当前账号暂无运营后台权限，请联系管理员分配角色';
          render();
          return;
        }
      }
      await loadSnapshot();
      state.drawer = null;
      ensureAllowedPage();
      toast('账号已更新');
      render();
    } catch (err) {
      toast(err.message || '修改账号失败');
    }
  }

  async function saveRole(form) {
    const id = form.getAttribute('data-id');
    const name = formValue(form, 'name');
    const code = formValue(form, 'code');
    if (!name) {
      toast('请输入角色名称');
      return;
    }
    if (!/^[A-Za-z][A-Za-z0-9_:-]{1,63}$/.test(code)) {
      toast('角色编码需以字母开头，仅包含字母、数字、下划线');
      return;
    }
    const checkedMenus = Array.from(form.querySelectorAll('input[name="menus"]:checked'));
    const menuIds = checkedMenus.map(function (el) {
      return Number(el.value);
    });
    if (!menuIds.length) {
      toast('请至少勾选一个权限节点');
      return;
    }
    if (!checkedMenus.some(function (el) { return el.getAttribute('data-menu-type') === '2'; })) {
      toast('请至少勾选一个页面权限');
      return;
    }
    const payload = {
      name: name,
      code: code,
      status: Number(formValue(form, 'status') || 0),
      sort: Number(formValue(form, 'sort') || 10),
      remark: formValue(form, 'remark'),
      menuIds: menuIds,
    };
    try {
      await api(id ? '/admin-api/ome/admin/roles/' + encodeURIComponent(id) : '/admin-api/ome/admin/roles', {
        method: id ? 'PUT' : 'POST',
        body: JSON.stringify(payload),
      });
      const current = session();
      if (current) {
        await applyPermissionInfo(current);
        if (!navItems().length) {
          cachedData = null;
          state.drawer = null;
          localStorage.removeItem(KEYS.session);
          state.authView = 'login';
          state.authError = '当前账号暂无运营后台权限，请联系管理员分配角色';
          render();
          return;
        }
      }
      await loadSnapshot();
      state.drawer = null;
      ensureAllowedPage();
      toast(id ? '角色已更新' : '角色已创建');
      render();
    } catch (err) {
      toast(err.message || '保存角色失败');
    }
  }

  function loadProfile() {
    api('/admin-api/system/user/profile/get').then(function (profile) {
      state.profile = profile || {};
      const user = session();
      if (user) {
        if (state.profile.avatar) user.avatar = state.profile.avatar;
        if (state.profile.mobile) user.phone = state.profile.mobile;
        setSession(user);
      }
      if (state.drawer === 'profile') render();
    }).catch(function (err) {
      state.profile = {};
      if (state.drawer === 'profile') render();
      toast(err.message || '获取个人资料失败');
    });
  }

  async function saveProfile(form) {
    const nickname = formValue(form, 'nickname');
    const mobile = formValue(form, 'mobile');
    const email = formValue(form, 'email');
    if (!nickname) {
      toast('请输入昵称');
      return;
    }
    if (mobile && !/^1\d{10}$/.test(mobile)) {
      toast('请输入正确的手机号');
      return;
    }
    if (email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      toast('邮箱格式不正确');
      return;
    }
    const payload = { nickname: nickname };
    if (mobile) payload.mobile = mobile;
    if (email) payload.email = email;
    try {
      await api('/admin-api/system/user/profile/update', {
        method: 'PUT',
        body: JSON.stringify(payload),
      });
      const user = session();
      if (user) {
        user.name = nickname;
        if (mobile) user.phone = mobile;
        setSession(user);
      }
      if (state.profile) {
        state.profile.nickname = nickname;
        if (mobile) state.profile.mobile = mobile;
      }
      toast('个人资料已保存');
      render();
    } catch (err) {
      toast(err.message || '保存失败');
    }
  }

  async function savePassword(form) {
    const oldPassword = formValue(form, 'oldPassword');
    const newPassword = formValue(form, 'newPassword');
    const confirmPassword = formValue(form, 'confirmPassword');
    if (!oldPassword) {
      toast('请输入旧密码');
      return;
    }
    if (newPassword.length < 6 || newPassword.length > 16) {
      toast('新密码长度需为 6-16 位');
      return;
    }
    if (newPassword !== confirmPassword) {
      toast('两次输入的新密码不一致');
      return;
    }
    try {
      await api('/admin-api/system/user/profile/update-password', {
        method: 'PUT',
        body: JSON.stringify({ oldPassword: oldPassword, newPassword: newPassword }),
      });
      form.reset();
      toast('密码已修改');
    } catch (err) {
      toast(err.message || '修改密码失败');
    }
  }

  async function deleteItem(type, id) {
    const paths = {
      device: '/admin-api/ome/admin/devices/',
      user: '/admin-api/ome/admin/users/',
      staff: '/admin-api/ome/admin/staff/',
      role: '/admin-api/ome/admin/roles/',
    };
    const names = { device: '设备', user: '用户', staff: '运营账号', role: '角色' };
    const path = paths[type];
    if (!path) {
      toast('不支持删除该类型');
      return;
    }
    try {
      await api(path + encodeURIComponent(id), { method: 'DELETE' });
      state.drawer = null;
      await loadSnapshot();
      if (type === 'role') {
        const current = session();
        if (current) await applyPermissionInfo(current);
      }
      toast((names[type] || '记录') + '已删除');
    } catch (err) {
      toast(err.message || '删除失败');
    }
    render();
  }

  document.addEventListener('click', function (event) {
    const userMenuToggle = event.target.closest('[data-user-menu]');
    if (userMenuToggle) {
      state.userMenuOpen = !state.userMenuOpen;
      state.actionMenu = null;
      state.selectOpen = null;
      render();
      return;
    }
    if (state.userMenuOpen && !event.target.closest('.top-user')) {
      state.userMenuOpen = false;
      render();
      return;
    }
    const actionToggle = event.target.closest('[data-action-toggle]');
    if (actionToggle) {
      const key = actionToggle.getAttribute('data-action-toggle');
      if (state.actionMenu && state.actionMenu.key === key) {
        state.actionMenu = null;
      } else {
        const rect = actionToggle.getBoundingClientRect();
        const count = Number(actionToggle.getAttribute('data-action-count')) || 1;
        const menuHeight = count * 36 + 12;
        const openUp = rect.bottom + menuHeight + 8 > window.innerHeight;
        state.actionMenu = {
          key: key,
          right: Math.max(8, window.innerWidth - rect.right),
          top: openUp
            ? Math.max(8, rect.top - menuHeight - 6)
            : Math.min(window.innerHeight - menuHeight - 8, rect.bottom + 6),
        };
        state.selectOpen = null;
      }
      render();
      return;
    }
    if (state.actionMenu) closeActionMenu();
    const toggle = event.target.closest('[data-select-toggle]');
    if (toggle) {
      const id = toggle.getAttribute('data-select-toggle');
      if (id === 'role') captureAuthDraft();
      state.selectOpen = state.selectOpen === id ? null : id;
      render();
      return;
    }
    const option = event.target.closest('[data-select-value]');
    if (option) {
      const id = option.getAttribute('data-select-id');
      const value = option.getAttribute('data-select-value');
      if (id.indexOf('q:') === 0) state.query[id.slice(2)] = value;
      if (id === 'role') {
        captureAuthDraft();
        state.registerDraft.role = value;
      }
      state.selectOpen = null;
      render();
      return;
    }
    if (state.selectOpen && !event.target.closest('.select')) closeSelect();

    const passwordToggle = event.target.closest('[data-password-toggle]');
    if (passwordToggle) {
      captureAuthDraft();
      const field = passwordToggle.getAttribute('data-password-toggle');
      if (state.authView === 'register') {
        if (field === 'confirm') state.registerConfirmVisible = !state.registerConfirmVisible;
        else state.registerPasswordVisible = !state.registerPasswordVisible;
      } else {
        state.passwordVisible = !state.passwordVisible;
      }
      render();
      return;
    }
    const auth = event.target.closest('[data-auth]');
    if (auth) {
      captureAuthDraft();
      state.authView = auth.getAttribute('data-auth');
      state.authError = '';
      render();
      return;
    }
    if (event.target.closest('[data-agree]')) {
      captureAuthDraft();
      state.agreed = !state.agreed;
      render();
      return;
    }
    const setting = event.target.closest('[data-setting]');
    if (setting) {
      const key = setting.getAttribute('data-setting');
      const conf = getSettings();
      const next = !conf[key];
      api('/admin-api/ome/admin/settings', {
        method: 'PUT',
        body: JSON.stringify({ key: key, enabled: next }),
      }).then(function () {
        conf[key] = next;
        saveSettings(conf);
        toast(next ? '已开启' : '已关闭');
        return loadSnapshot();
      }).then(render).catch(function (err) {
        toast(err.message || '设置更新失败');
      });
      return;
    }
    const page = event.target.closest('[data-page]');
    if (page) {
      state.page = page.getAttribute('data-page');
      state.query = {};
      state.advancedQuery = false;
      state.drawer = null;
      state.actionMenu = null;
      state.selectOpen = null;
      state.userMenuOpen = false;
      state.profile = null;
      state.resetContentScroll = true;
      render();
      return;
    }
    if (event.target.closest('[data-logout]')) {
      addLog('退出后台', session().username);
      localStorage.removeItem(KEYS.session);
      state.authView = 'login';
      state.loginDraft = { username: 'admin', password: 'admin123' };
      state.drawer = null;
      state.userMenuOpen = false;
      state.profile = null;
      render();
      return;
    }
    const del = event.target.closest('[data-delete]');
    if (del) {
      state.confirm = {
        type: del.getAttribute('data-delete'),
        id: del.getAttribute('data-id'),
        label: del.getAttribute('data-label') || '',
      };
      state.selectOpen = null;
      render();
      return;
    }
    if (event.target.closest('[data-confirm-cancel]')) {
      state.confirm = null;
      render();
      return;
    }
    const confirmOk = event.target.closest('[data-confirm-ok]');
    if (confirmOk) {
      const type = confirmOk.getAttribute('data-type');
      const id = confirmOk.getAttribute('data-id');
      state.confirm = null;
      render();
      deleteItem(type, id);
      return;
    }
    const open = event.target.closest('[data-open]');
    if (open) {
      const target = open.getAttribute('data-open');
      state.drawer = target;
      state.userMenuOpen = false;
      state.selectOpen = null;
      if (target === 'profile') {
        state.profile = null;
        render();
        loadProfile();
        return;
      }
      render();
      return;
    }
    if (event.target.closest('[data-close]')) {
      state.drawer = null;
      render();
      return;
    }
    const act = event.target.closest('[data-act]');
    if (!act) return;
    handleAct(act.getAttribute('data-act'), act.getAttribute('data-id'));
  });

  document.addEventListener('scroll', function (event) {
    if (!state.actionMenu) return;
    const target = event.target;
    if (target && target.classList &&
        (target.classList.contains('content') || target.classList.contains('table-card'))) {
      closeActionMenu();
    }
  }, true);

  document.addEventListener('submit', function (event) {
    event.preventDefault();
    if (event.target.id === 'login-form') login(event.target);
    if (event.target.id === 'register-form') register(event.target);
    if (event.target.id === 'device-edit-form') saveDeviceEdit(event.target);
    if (event.target.id === 'user-edit-form') saveUserEdit(event.target);
    if (event.target.id === 'staff-edit-form') saveStaffEdit(event.target);
    if (event.target.id === 'role-form') saveRole(event.target);
    if (event.target.id === 'profile-form') saveProfile(event.target);
    if (event.target.id === 'password-form') savePassword(event.target);
  });

  async function runAct(path, okText) {
    await api(path, { method: 'POST' });
    await loadSnapshot();
    toast(okText);
  }

  function handleAct(act, id) {
    const done = function (promise) {
      promise.then(function () {
        render();
      }).catch(function (err) {
        toast(err.message || '操作失败');
        render();
      });
    };
    if (act === 'close-alert') {
      state.drawer = null;
      done(runAct('/admin-api/ome/admin/alerts/' + encodeURIComponent(id) + '/close', '告警已关闭'));
      return;
    }
    if (act === 'urge-pending') {
      state.drawer = null;
      done(runAct('/admin-api/ome/admin/clarifications/' + encodeURIComponent(id) + '/urge', '已催办用户确认'));
      return;
    }
    if (act === 'review-correction') {
      done(runAct('/admin-api/ome/admin/corrections/' + encodeURIComponent(id) + '/review', '已回流训练集'));
      return;
    }
    if (act === 'remind-sub') {
      done(runAct('/admin-api/ome/admin/subscriptions/' + encodeURIComponent(id) + '/remind', '续费提醒已发送'));
      return;
    }
    if (act === 'verify-order') {
      done(runAct('/admin-api/ome/admin/orders/' + encodeURIComponent(id) + '/verify', '订单已核销并回写食材状态'));
      return;
    }
    if (act === 'push-ota') {
      done(runAct('/admin-api/ome/admin/ota/' + encodeURIComponent(id) + '/push', '已向待升级设备推送 ' + id));
      return;
    }
    if (act === 'close-ticket') {
      state.drawer = null;
      done(runAct('/admin-api/ome/admin/tickets/' + encodeURIComponent(id) + '/close', '工单已完成'));
      return;
    }
    if (act === 'retry-session') {
      state.drawer = null;
      done(runAct('/admin-api/ome/admin/sessions/' + encodeURIComponent(id) + '/retry', '已下发补传并重新进入处理'));
      return;
    }
    if (act === 'retry-job') {
      done(runAct('/admin-api/ome/admin/pipeline/jobs/' + encodeURIComponent(id) + '/retry', '任务已重新排队'));
      return;
    }
    if (act === 'retry-dlq') {
      done(runAct('/admin-api/ome/admin/pipeline/dlq/' + encodeURIComponent(id) + '/requeue', '死信任务已重新入队'));
      return;
    }
    if (act === 'recheck-install') {
      done(runAct('/admin-api/ome/admin/devices/' + encodeURIComponent(id) + '/recheck-install', '已向设备下发安装自检'));
      return;
    }

    if (act === 'toggle-advanced-query') {
      state.advancedQuery = !state.advancedQuery;
      state.selectOpen = null;
    }
    if (act === 'apply-query') {
      toast('已按当前条件查询');
    }
    if (act === 'reset-query') {
      state.query = {};
      state.selectOpen = null;
    }
    render();
  }

  render();
})();
