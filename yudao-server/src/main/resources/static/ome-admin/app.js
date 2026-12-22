(function () {
  const KEYS = {
    session: 'ome_admin_session_v2',
  };
  const API_BASE = '';
  let cachedData = null;
  let loadingSnapshot = false;

  const DEFAULT_SETTINGS = {
    doorAlert: true,
    powerAlert: true,
    lensAlert: true,
    nightQuiet: true,
    clipDelete: true,
    careSignalOnly: true,
  };

  const NAV = [
    { group: '总览', items: [{ id: 'dashboard', label: '工作台' }] },
    {
      group: '运营',
      items: [
        {
          id: 'devices',
          label: '设备管理',
          badge: 'alerts',
          tabs: [
            { id: 'devices', label: '设备中心' },
            { id: 'shadows', label: '设备影子' },
            { id: 'alerts', label: '设备告警', badge: 'alerts' },
            { id: 'ota', label: '固件 OTA' },
          ],
        },
        {
          id: 'users',
          label: '用户家庭',
          tabs: [
            { id: 'users', label: '用户账号' },
            { id: 'families', label: '家庭空间' },
          ],
        },
        {
          id: 'sessions',
          label: '识别运营',
          badge: 'pending',
          tabs: [
            { id: 'sessions', label: '开门会话', badge: 'sessions' },
            { id: 'events', label: '识别事件' },
            { id: 'pending', label: '待确认队列', badge: 'pending' },
            { id: 'beliefs', label: '家庭食材' },
            { id: 'voices', label: '语音记录' },
            { id: 'corrections', label: '纠错回流' },
          ],
        },
        {
          id: 'quotas',
          label: '云服务',
          badge: 'pipeline',
          tabs: [
            { id: 'quotas', label: '云配额' },
            { id: 'pipeline', label: '管道健康', badge: 'pipeline' },
          ],
        },
        {
          id: 'subscriptions',
          label: '商业服务',
          badge: 'tickets',
          tabs: [
            { id: 'subscriptions', label: '订阅管理' },
            { id: 'orders', label: '补货订单' },
            { id: 'tickets', label: '售后工单', badge: 'tickets' },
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
            { id: 'privacy', label: '隐私审计' },
            { id: 'staff', label: '运营账号' },
            { id: 'logs', label: '操作日志' },
            { id: 'settings', label: '系统设置' },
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
    logs: '操作日志',
    settings: '系统设置',
  };

  const state = {
    authView: 'login',
    authError: '',
    agreed: false,
    loginDraft: { username: '', password: '' },
    registerDraft: { name: '', phone: '', username: '', role: '运营', password: '', confirm: '' },
    page: 'dashboard',
    query: {},
    drawer: null,
    selectOpen: null,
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
    const resp = await fetch(API_BASE + path, Object.assign({ headers: authHeaders() }, options || {}));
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
    return cachedData || emptyData();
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

  function selectHit(value, key) {
    const selected = qv(key, 'all');
    return selected === 'all' || String(value) === String(selected);
  }

  function queryBar(fields, count) {
    return (
      '<div class="query">' +
        '<div class="query__grid">' +
          fields.map(function (field) {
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
          }).join('') +
        '</div>' +
        '<div class="query__actions">' +
          '<button type="button" class="btn" data-act="apply-query">查询</button>' +
          '<button type="button" class="btn btn--ghost" data-act="reset-query">重置</button>' +
          '<span class="query__count">共 ' + count + ' 条</span>' +
        '</div>' +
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
          '<p>管理开门会话、设备影子、食材状态、语音交互、云配额和补货闭环。后台只看结构化状态，不提供冰箱实时画面。</p>' +
          '<ul class="login__points">' +
            '<li>开门会话从采集、上传到识别回写</li>' +
            '<li>家庭食材按数量区间和置信度维护</li>' +
            '<li>每户每月识别 60 次、开放句 60 条、菜谱 25 次</li>' +
          '</ul>' +
        '</section>' +
        '<section class="login__panel"><div class="login__card">' +
          '<div class="auth-tabs">' +
            '<button type="button" data-auth="login" class="' + (!isRegister ? 'is-on' : '') + '">登录</button>' +
            '<button type="button" data-auth="register" class="' + (isRegister ? 'is-on' : '') + '">注册</button>' +
          '</div>' +
          (isRegister ? renderRegisterForm() : renderLoginForm()) +
        '</div></section>' +
      '</div>'
    );
  }

  function renderLoginForm() {
    return (
      '<h2>欢迎回来</h2>' +
      '<p>使用运营账号进入元点 Ome 后台</p>' +
      '<form id="login-form">' +
        '<div class="field"><label>账号或手机号</label><input name="username" autocomplete="username" placeholder="请输入账号或手机号" value="' + esc(state.loginDraft.username) + '" /></div>' +
        '<div class="field"><label>密码</label><input name="password" type="password" autocomplete="current-password" placeholder="请输入密码" value="' + esc(state.loginDraft.password) + '" /></div>' +
        '<div class="auth-error">' + esc(state.authError) + '</div>' +
        '<button class="btn btn--block" type="submit">登录</button>' +
      '</form>' +
      '<div class="login__hint">运营账号 admin / admin123</div>' +
      '<div class="auth-switch">还没有账号？<button type="button" data-auth="register">去注册</button></div>'
    );
  }

  function renderRegisterForm() {
    return (
      '<h2>创建运营账号</h2>' +
      '<p>注册后可进入后台查看设备、识别和售后数据</p>' +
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
        '<div class="field"><label>密码</label><input name="password" type="password" placeholder="至少 6 位" value="' + esc(state.registerDraft.password) + '" /></div>' +
        '<div class="field"><label>确认密码</label><input name="confirm" type="password" placeholder="请再次输入密码" value="' + esc(state.registerDraft.confirm) + '" /></div>' +
        '<button type="button" class="auth-agree" data-agree="1"><span class="auth-agree__box ' + (state.agreed ? 'is-on' : '') + '"></span><span>我已阅读并同意《运营后台使用规范》和《隐私与数据访问说明》</span></button>' +
        '<div class="auth-error">' + esc(state.authError) + '</div>' +
        '<button class="btn btn--block" type="submit">注册并进入</button>' +
      '</form>' +
      '<div class="auth-switch">已有账号？<button type="button" data-auth="login">去登录</button></div>'
    );
  }

  function renderShell(data) {
    const user = session();
    const count = badges(data);
    const currentNav = findNav(state.page);
    const nav = NAV.map(function (group) {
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
            '<div class="top__meta"><span>' + esc(user.name) + ' · ' + esc(user.role) + '</span><button type="button" class="btn btn--ghost btn--small" data-logout="1">退出</button></div>' +
          '</header>' +
          '<div class="content">' + renderPage(data) + '</div>' +
        '</section>' +
      '</div>' +
      renderDrawer(data)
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

  function navItems() {
    const list = [];
    NAV.forEach(function (group) {
      group.items.forEach(function (item) { list.push(item); });
    });
    return list;
  }

  function findNav(page) {
    return navItems().find(function (item) {
      if (item.id === page) return true;
      return item.tabs && item.tabs.some(function (tab) { return tab.id === page; });
    });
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
        item.tabs.map(function (tab) {
          const badge = tab.badge && count[tab.badge] ? '<span class="page-tabs__badge">' + count[tab.badge] + '</span>' : '';
          return '<button type="button" class="page-tabs__item' + (state.page === tab.id ? ' is-on' : '') + '" data-page="' + tab.id + '"><span>' + tab.label + '</span>' + badge + '</button>';
        }).join('') +
      '</div>'
    );
  }

  function renderPage(data) {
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
    if (state.page === 'staff') return renderStaff();
    if (state.page === 'logs') return renderLogs(data);
    return renderSettings();
  }

  function renderDashboard(data) {
    const online = data.devices.filter(function (d) { return d.online; }).length;
    const pending = data.pending.filter(function (d) { return d.status !== '已确认'; }).length;
    const alerts = data.alerts.filter(function (d) { return d.status !== '已关闭'; }).length;
    const avgCost = (data.quotas.reduce(function (sum, item) { return sum + item.cost; }, 0) / data.quotas.length).toFixed(1);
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
            return '<div style="display:flex;justify-content:space-between;padding:8px 0;border-bottom:1px solid #eef2f7;font-size:13px"><span>' + esc(a.home + ' · ' + a.type) + '</span>' + statusTag(a.level) + '</div>';
          }).join('') +
        '</div>' +
      '</div>'
    );
  }

  function renderDevices(data) {
    const list = data.devices.filter(function (item) {
      if (!textHit(item.id, 'id')) return false;
      if (!textHit(item.home, 'home')) return false;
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
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.home) + '</td><td>' + esc(item.city) + '</td><td>' + statusTag(item.online ? '在线' : '离线') + '</td><td>' + esc(item.lens) + '</td><td>' + esc(item.firmware) + '</td><td>' + esc(item.lastEvent) + '</td><td><button class="link" data-open="device:' + item.id + '">详情</button></td></tr>';
    });
    return '<p class="page-note">设备中心看供电、WiFi、镜头洁净度、门状态和固件，不展示冰箱实时画面。</p>' +
      queryBar([
        { key: 'id', label: '设备号', placeholder: '请输入设备号' },
        { key: 'home', label: '家庭', placeholder: '请输入家庭名称' },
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
        { key: 'firmware', label: '固件版本', type: 'select', options: [
          { value: 'all', label: '全部固件' },
          { value: '1.2.4', label: '1.2.4' },
          { value: '1.2.3', label: '1.2.3' },
          { value: '1.2.2', label: '1.2.2' },
        ] },
        { key: 'alert', label: '告警情况', type: 'select', options: [
          { value: 'all', label: '全部设备' },
          { value: 'yes', label: '有告警' },
          { value: 'no', label: '无告警' },
        ] },
      ], list.length) +
      table(['设备号', '家庭', '城市', '状态', '镜头', '固件', '最近事件', '操作'], rows);
  }

  function checkText(ok) {
    return ok ? '通过' : '未通过';
  }

  function renderShadows(data) {
    const list = data.shadows.filter(function (item) {
      if (!textHit(item.device, 'device')) return false;
      if (!textHit(item.home, 'home')) return false;
      if (!selectHit(item.online ? 'online' : 'offline', 'online')) return false;
      if (!selectHit(item.install, 'install')) return false;
      if (!selectHit(item.power, 'power')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      return '<tr><td>' + esc(item.device) + '</td><td>' + esc(item.home) + '</td><td>' + statusTag(item.online ? '在线' : '离线') + '</td><td>' + esc(item.door) + '</td><td>' + statusTag(item.install) + '</td><td>' + esc(item.power) + '</td><td>' + esc(item.heartbeat) + '</td><td><button class="link" data-open="shadow:' + item.device + '">详情</button></td></tr>';
    });
    const checks = data.installChecks.filter(function (item) {
      if (!textHit(item.device, 'device')) return false;
      if (!textHit(item.home, 'home')) return false;
      if (!selectHit(item.result, 'check')) return false;
      return true;
    });
    const checkRows = checks.map(function (item) {
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.home) + '</td><td>' + esc(item.device) + '</td><td>' + statusTag(checkText(item.camera)) + '</td><td>' + statusTag(checkText(item.tof)) + '</td><td>' + statusTag(checkText(item.network)) + '</td><td>' + statusTag(item.result) + '</td><td>' + esc(item.time) + '</td><td><button class="link" data-open="install:' + item.id + '">查看</button></td></tr>';
    });
    return '<p class="page-note">设备影子记录在线、门状态、TOF 读数、安装状态、供电和心跳。首次上电要做安装自检，装错当场发现。</p>' +
      queryBar([
        { key: 'device', label: '设备号', placeholder: '请输入设备号' },
        { key: 'home', label: '家庭', placeholder: '请输入家庭名称' },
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
      ], list.length) +
      table(['设备号', '家庭', '在线', '门状态', '安装', '供电', '最近心跳', '操作'], rows) +
      '<div class="card" style="margin-top:14px"><h3>安装自检记录</h3>' +
      table(['编号', '家庭', '设备号', '摄像头', 'TOF', '网络', '结果', '时间', '操作'], checkRows) +
      '</div>';
  }

  function renderSessions(data) {
    const list = data.sessions.filter(function (item) {
      if (!textHit(item.id, 'id')) return false;
      if (!textHit(item.home, 'home')) return false;
      if (!textHit(item.device, 'device')) return false;
      if (!selectHit(item.status, 'status')) return false;
      if (!selectHit(item.media, 'media')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.home) + '</td><td>' + esc(item.openedAt) + '</td><td>' + esc(item.closedAt) + '</td><td>' + statusTag(item.status) + '</td><td>' + item.observations + '</td><td><button class="link" data-open="session:' + item.id + '">详情</button></td></tr>';
    });
    return '<p class="page-note">一次开门到关门是一条会话。状态包括采集中、上传中、处理中、已完成、失败和上传超时。后台只看会话进度，不回放冰箱画面。</p>' +
      queryBar([
        { key: 'id', label: '会话号', placeholder: '请输入会话号' },
        { key: 'home', label: '家庭', placeholder: '请输入家庭名称' },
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
      ], list.length) +
      table(['会话', '家庭', '开门', '关门', '状态', '观测', '操作'], rows);
  }

  function renderBeliefs(data) {
    const list = data.beliefs.filter(function (item) {
      if (!textHit(item.home, 'home')) return false;
      if (!textHit(item.name, 'name')) return false;
      if (!textHit(item.category, 'category')) return false;
      if (!selectHit(item.zone, 'zone')) return false;
      if (!selectHit(item.status, 'status')) return false;
      if (!selectHit(item.source, 'source')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      return '<tr><td>' + esc(item.home) + '</td><td>' + esc(item.name) + '</td><td>' + esc(item.qty) + '</td><td>' + item.conf + '%</td><td>' + esc(item.expire) + '</td><td>' + esc(item.lastSeen) + '</td><td>' + statusTag(item.status) + '</td><td>' + esc(item.source) + '</td><td><button class="link" data-open="belief:' + item.id + '">详情</button></td></tr>';
    });
    return '<p class="page-note">家庭食材按数量区间、置信度和最后观测时间维护，不是精确库存账本。冷冻区不采集，未覆盖区域允许补录。</p>' +
      queryBar([
        { key: 'home', label: '家庭', placeholder: '请输入家庭名称' },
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
      ], list.length) +
      table(['家庭', '食材', '数量区间', '置信度', '预估到期', '最后观测', '状态', '来源', '操作'], rows);
  }

  function renderVoices(data) {
    const list = data.voices.filter(function (item) {
      if (!textHit(item.id, 'id')) return false;
      if (!textHit(item.home, 'home')) return false;
      if (!textHit(item.asr, 'asr')) return false;
      if (!selectHit(item.intent, 'intent')) return false;
      if (!selectHit(item.result, 'result')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.home) + '</td><td>' + esc(item.asr) + '</td><td>' + esc(item.intent) + '</td><td>' + item.latency + ' ms</td><td>' + statusTag(item.result) + '</td><td><button class="link" data-open="voice:' + item.id + '">详情</button></td></tr>';
    });
    return '<p class="page-note">语音记录保留转写文本、意图、工具调用、回复和时延。后台不回放原始音频，用户可关闭语音或删除记录。</p>' +
      queryBar([
        { key: 'id', label: '记录号', placeholder: '请输入记录号' },
        { key: 'home', label: '家庭', placeholder: '请输入家庭名称' },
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
      ], list.length) +
      table(['记录', '家庭', '转写文本', '意图', '时延', '结果', '操作'], rows);
  }

  function renderPipeline(data) {
    const pipe = data.pipeline;
    const jobs = pipe.jobs.filter(function (item) {
      if (!textHit(item.id, 'id')) return false;
      if (!textHit(item.session, 'session')) return false;
      if (!textHit(item.home, 'home')) return false;
      if (!selectHit(item.status, 'status')) return false;
      return true;
    });
    const jobRows = jobs.map(function (item) {
      const action = /失败|超时/.test(item.status)
        ? '<button class="link" data-act="retry-job" data-id="' + item.id + '">重试</button>'
        : '<button class="link" data-open="job:' + item.id + '">查看</button>';
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.session) + '</td><td>' + esc(item.home) + '</td><td>' + esc(item.stage) + '</td><td>' + statusTag(item.status) + '</td><td>' + esc(item.cost) + '</td><td>' + action + '</td></tr>';
    });
    const deadRows = pipe.dead.map(function (item) {
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.session) + '</td><td>' + esc(item.home) + '</td><td>' + esc(item.reason) + '</td><td>' + item.retry + '</td><td>' + esc(item.time) + '</td><td><button class="link" data-act="retry-dlq" data-id="' + item.id + '">重新入队</button></td></tr>';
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
        { key: 'home', label: '家庭', placeholder: '请输入家庭名称' },
        { key: 'status', label: '任务状态', type: 'select', options: [
          { value: 'all', label: '全部状态' },
          { value: '排队中', label: '排队中' },
          { value: '处理中', label: '处理中' },
          { value: '已完成', label: '已完成' },
          { value: '失败待重试', label: '失败待重试' },
        ] },
      ], jobs.length) +
      table(['任务', '会话', '家庭', '当前阶段', '状态', '耗时', '操作'], jobRows) +
      '<div class="card" style="margin-top:14px"><h3>死信队列</h3>' +
      table(['编号', '会话', '家庭', '原因', '已重试', '时间', '操作'], deadRows) +
      '</div>';
  }

  function renderAlerts(data) {
    const list = data.alerts.filter(function (item) {
      if (!textHit(item.id, 'id')) return false;
      if (!textHit(item.home, 'home')) return false;
      if (!textHit(item.device, 'device')) return false;
      if (!selectHit(item.type, 'type')) return false;
      if (!selectHit(item.level, 'level')) return false;
      if (!selectHit(item.status, 'status')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.home) + '</td><td>' + esc(item.type) + '</td><td>' + statusTag(item.level) + '</td><td>' + esc(item.detail) + '</td><td>' + esc(item.time) + '</td><td>' + statusTag(item.status) + '</td><td><button class="link" data-open="alert:' + item.id + '">处理</button></td></tr>';
    });
    return queryBar([
      { key: 'id', label: '告警编号', placeholder: '请输入告警编号' },
      { key: 'home', label: '家庭', placeholder: '请输入家庭名称' },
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
    ], list.length) + table(['编号', '家庭', '类型', '级别', '说明', '时间', '状态', '操作'], rows);
  }

  function renderUsers(data) {
    const list = data.users.filter(function (item) {
      if (!textHit(item.id, 'id')) return false;
      if (!textHit(item.name, 'name')) return false;
      if (!textHit(item.phone, 'phone')) return false;
      if (!textHit(item.home, 'home')) return false;
      if (!selectHit(item.plan, 'plan')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.name) + '</td><td>' + esc(item.phone) + '</td><td>' + esc(item.home) + '</td><td>' + esc(item.plan) + '</td><td>' + statusTag(item.status) + '</td><td>' + esc(item.last) + '</td><td><button class="link" data-open="user:' + item.id + '">详情</button></td></tr>';
    });
    return queryBar([
      { key: 'id', label: '用户 ID', placeholder: '请输入用户 ID' },
      { key: 'name', label: '姓名', placeholder: '请输入姓名' },
      { key: 'phone', label: '手机号', placeholder: '请输入手机号' },
      { key: 'home', label: '家庭', placeholder: '请输入家庭名称' },
      { key: 'plan', label: '服务方案', type: 'select', options: [
        { value: 'all', label: '全部方案' },
        { value: '首年含云', label: '首年含云' },
        { value: '已订阅', label: '已订阅' },
        { value: '待续费', label: '待续费' },
      ] },
    ], list.length) + table(['用户 ID', '姓名', '手机号', '家庭', '服务', '状态', '最近活跃', '操作'], rows);
  }

  function renderFamilies(data) {
    const list = data.families.filter(function (item) {
      if (!textHit(item.name, 'name')) return false;
      if (!textHit(item.owner, 'owner')) return false;
      if (!textHit(item.device, 'device')) return false;
      if (!selectHit(item.city, 'city')) return false;
      if (!selectHit(item.care, 'care')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      return '<tr><td>' + esc(item.name) + '</td><td>' + esc(item.owner) + '</td><td>' + item.members + '</td><td>' + esc(item.city) + '</td><td>' + esc(item.device) + '</td><td>' + esc(item.care) + '</td><td>' + esc(item.updated) + '</td><td><button class="link" data-open="family:' + item.id + '">详情</button></td></tr>';
    });
    return '<p class="page-note">亲情守护只提供“有更新 / 长期未更新”，不提供谁拿了什么。</p>' +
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
      ], list.length) + table(['家庭', '户主', '成员', '城市', '设备', '亲情守护', '最近更新', '操作'], rows);
  }

  function renderEvents(data) {
    const list = data.events.filter(function (item) {
      if (!textHit(item.id, 'id')) return false;
      if (!textHit(item.home, 'home')) return false;
      if (!textHit(item.item, 'item')) return false;
      if (!textHit(item.device, 'device')) return false;
      const tier = qv('tier', 'all');
      if (tier === 'high' && !(item.conf > 90)) return false;
      if (tier === 'mid' && !(item.conf >= 60 && item.conf <= 90)) return false;
      if (tier === 'low' && !(item.conf < 60)) return false;
      return true;
    });
    const rows = list.map(function (item) {
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.home) + '</td><td>' + esc(item.item) + '</td><td>' + item.conf + '%</td><td>' + esc(item.tier) + '</td><td>' + esc(item.clip) + '</td><td>' + esc(item.time) + '</td></tr>';
    });
    return '<p class="page-note">置信度高于 90% 静默入库，60% 到 90% 开口确认，低于 60% 进入待确认队列。事件片段识别后即删。</p>' +
      queryBar([
        { key: 'id', label: '事件编号', placeholder: '请输入事件编号' },
        { key: 'home', label: '家庭', placeholder: '请输入家庭名称' },
        { key: 'device', label: '设备号', placeholder: '请输入设备号' },
        { key: 'item', label: '识别结果', placeholder: '请输入食材名称' },
        { key: 'tier', label: '置信度分层', type: 'select', options: [
          { value: 'all', label: '全部置信度' },
          { value: 'high', label: '高于 90%' },
          { value: 'mid', label: '60% 到 90%' },
          { value: 'low', label: '低于 60%' },
        ] },
      ], list.length) + table(['事件', '家庭', '识别结果', '置信度', '处理分层', '片段', '时间'], rows);
  }

  function renderPending(data) {
    const list = data.pending.filter(function (item) {
      if (!textHit(item.home, 'home')) return false;
      if (!textHit(item.device, 'device')) return false;
      if (!textHit(item.guess + ' ' + item.candidates, 'food')) return false;
      if (!selectHit(item.status, 'status')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      return '<tr><td>' + esc(item.home) + '</td><td>' + esc(item.putAt) + '</td><td>' + esc(item.guess) + '</td><td>' + esc(item.candidates) + '</td><td>' + item.conf + '%</td><td>' + esc(item.wait) + '</td><td>' + statusTag(item.status) + '</td><td><button class="link" data-open="pending:' + item.id + '">查看</button></td></tr>';
    });
    return '<p class="page-note">用户 3 到 5 秒未回应时，事件进入 App 待确认队列。后台可催办，最终由用户确认。</p>' +
      queryBar([
        { key: 'home', label: '家庭', placeholder: '请输入家庭名称' },
        { key: 'device', label: '设备号', placeholder: '请输入设备号' },
        { key: 'food', label: '食材', placeholder: '请输入当前判断或候选' },
        { key: 'status', label: '确认状态', type: 'select', options: [
          { value: 'all', label: '全部状态' },
          { value: '待用户确认', label: '待用户确认' },
          { value: '已催办', label: '已催办' },
        ] },
      ], list.length) + table(['家庭', '放入时间', '当前判断', '候选', '置信度', '等待', '状态', '操作'], rows);
  }

  function renderCorrections(data) {
    const list = data.corrections.filter(function (item) {
      if (!textHit(item.id, 'id')) return false;
      if (!textHit(item.home, 'home')) return false;
      if (!textHit(item.from, 'from')) return false;
      if (!textHit(item.to, 'to')) return false;
      if (!selectHit(item.source, 'source')) return false;
      if (!selectHit(item.used, 'used')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.home) + '</td><td>' + esc(item.from) + '</td><td>' + esc(item.to) + '</td><td>' + esc(item.source) + '</td><td>' + statusTag(item.used) + '</td><td>' + esc(item.time) + '</td><td><button class="link" data-act="review-correction" data-id="' + item.id + '">审核回流</button></td></tr>';
    });
    return '<p class="page-note">用户改名、点选和语音纠错会回流模型，这是识别越用越准的来源。</p>' +
      queryBar([
        { key: 'id', label: '纠错编号', placeholder: '请输入纠错编号' },
        { key: 'home', label: '家庭', placeholder: '请输入家庭名称' },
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
      ], list.length) + table(['编号', '家庭', '原结果', '纠正后', '来源', '回流状态', '时间', '操作'], rows);
  }

  function renderQuotas(data) {
    const list = data.quotas.filter(function (item) {
      if (!textHit(item.home, 'home')) return false;
      if (!selectHit(item.degrade ? '已降级' : '正常', 'status')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      return '<tr><td>' + esc(item.home) + '</td><td>' + item.recog + ' / 60</td><td>' + item.asr + ' / 60</td><td>' + item.recipe + ' / 25</td><td>' + item.cost.toFixed(1) + ' 元</td><td>' + statusTag(item.degrade ? '已降级' : '正常') + '</td><td><button class="link" data-open="quota:' + item.home + '">详情</button></td></tr>';
    });
    return '<p class="page-note">每户每月云端识别 60 次、ASR 开放句 60 条、菜谱生成 25 次。超出后降级为本地模板答案和待确认队列。</p>' +
      queryBar([
        { key: 'home', label: '家庭', placeholder: '请输入家庭名称' },
        { key: 'status', label: '配额状态', type: 'select', options: [
          { value: 'all', label: '全部状态' },
          { value: '正常', label: '正常' },
          { value: '已降级', label: '已降级' },
        ] },
      ], list.length) + table(['家庭', '识别', '开放句', '菜谱', '本月云成本', '状态', '操作'], rows);
  }

  function renderSubscriptions(data) {
    const list = data.subscriptions.filter(function (item) {
      if (!textHit(item.id, 'id')) return false;
      if (!textHit(item.home, 'home')) return false;
      if (!textHit(item.user, 'user')) return false;
      if (!selectHit(item.plan, 'plan')) return false;
      if (!selectHit(item.status, 'status')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.home) + '</td><td>' + esc(item.user) + '</td><td>' + esc(item.plan) + '</td><td>' + esc(item.price) + '</td><td>' + esc(item.expire) + '</td><td>' + statusTag(item.status) + '</td><td><button class="link" data-act="remind-sub" data-id="' + item.id + '">续费提醒</button></td></tr>';
    });
    return '<p class="page-note">首年云服务含在硬件价内，第 2 年起由 89.9 元/年订阅承接。</p>' +
      queryBar([
        { key: 'id', label: '订阅号', placeholder: '请输入订阅号' },
        { key: 'home', label: '家庭', placeholder: '请输入家庭名称' },
        { key: 'user', label: '用户', placeholder: '请输入用户姓名' },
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
      ], list.length) + table(['订阅号', '家庭', '用户', '方案', '价格', '到期日', '状态', '操作'], rows);
  }

  function renderOrders(data) {
    const list = data.orders.filter(function (item) {
      if (!textHit(item.id, 'id')) return false;
      if (!textHit(item.home, 'home')) return false;
      if (!textHit(item.items, 'items')) return false;
      if (!selectHit(item.channel, 'channel')) return false;
      if (!selectHit(item.verify, 'verify')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.home) + '</td><td>' + esc(item.channel) + '</td><td>' + esc(item.items) + '</td><td>' + item.amount.toFixed(1) + '</td><td>' + item.commission.toFixed(1) + '</td><td>' + esc(item.jump) + '</td><td>' + statusTag(item.verify) + '</td><td>' + esc(item.time) + '</td><td><button class="link" data-act="verify-order" data-id="' + item.id + '">核销</button></td></tr>';
    });
    return '<p class="page-note">补货闭环是清单、比价、跳转下单、到货核销、状态回写。默认不自动下单。</p>' +
      queryBar([
        { key: 'id', label: '订单号', placeholder: '请输入订单号' },
        { key: 'home', label: '家庭', placeholder: '请输入家庭名称' },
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
      ], list.length) + table(['订单', '家庭', '渠道', '商品', '金额', '佣金', '跳转', '核销', '时间', '操作'], rows);
  }

  function renderOta(data) {
    const versions = data.ota.filter(function (item) {
      if (!textHit(item.version, 'version')) return false;
      if (!selectHit(item.status, 'otaStatus')) return false;
      return true;
    });
    const rows = versions.map(function (item) {
      return '<tr><td>' + esc(item.version) + '</td><td>' + esc(item.note) + '</td><td>' + esc(item.coverage) + '</td><td>' + statusTag(item.status) + '</td><td>' + esc(item.time) + '</td><td><button class="link" data-act="push-ota" data-id="' + item.version + '">推送</button></td></tr>';
    });
    const pending = data.devices.filter(function (item) {
      if (item.firmware === '1.2.4') return false;
      if (!textHit(item.id, 'device')) return false;
      if (!textHit(item.home, 'home')) return false;
      if (!selectHit(item.firmware, 'firmware')) return false;
      return true;
    });
    const devices = pending.map(function (item) {
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.home) + '</td><td>' + esc(item.firmware) + '</td><td>' + statusTag(item.online ? '在线' : '离线') + '</td></tr>';
    });
    return queryBar([
      { key: 'version', label: '固件版本', placeholder: '请输入固件版本' },
      { key: 'otaStatus', label: '发布状态', type: 'select', options: [
        { value: 'all', label: '全部状态' },
        { value: '灰度中', label: '灰度中' },
        { value: '已全量', label: '已全量' },
      ] },
      { key: 'device', label: '待升级设备号', placeholder: '请输入设备号' },
      { key: 'home', label: '家庭', placeholder: '请输入家庭名称' },
      { key: 'firmware', label: '当前固件', type: 'select', options: [
        { value: 'all', label: '全部固件' },
        { value: '1.2.3', label: '1.2.3' },
        { value: '1.2.2', label: '1.2.2' },
      ] },
    ], versions.length + pending.length) +
      '<div class="stack"><div class="card"><h3>固件版本</h3>' + table(['版本', '说明', '覆盖率', '状态', '发布时间', '操作'], rows) +
      '</div><div class="card"><h3>待升级设备</h3>' + table(['设备号', '家庭', '当前固件', '状态'], devices) + '</div></div>';
  }

  function renderTickets(data) {
    const list = data.tickets.filter(function (item) {
      if (!textHit(item.id, 'id')) return false;
      if (!textHit(item.home, 'home')) return false;
      if (!textHit(item.detail, 'detail')) return false;
      if (!selectHit(item.type, 'type')) return false;
      if (!selectHit(item.status, 'status')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      return '<tr><td>' + esc(item.id) + '</td><td>' + esc(item.home) + '</td><td>' + esc(item.type) + '</td><td>' + esc(item.detail) + '</td><td>' + statusTag(item.status) + '</td><td>' + esc(item.time) + '</td><td><button class="link" data-open="ticket:' + item.id + '">处理</button></td></tr>';
    });
    return '<p class="page-note">装不上或安装失败可走全额退款。线材、适配器、镜头盖按耗材处理。</p>' +
      queryBar([
        { key: 'id', label: '工单号', placeholder: '请输入工单号' },
        { key: 'home', label: '家庭', placeholder: '请输入家庭名称' },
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
      ], list.length) + table(['工单', '家庭', '类型', '说明', '状态', '时间', '操作'], rows);
  }

  function renderPrivacy(data) {
    const list = data.privacy.filter(function (item) {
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
      ], list.length) + table(['编号', '动作', '对象', '结果', '时间'], rows);
  }

  function renderStaff() {
    const list = getAccounts().filter(function (item) {
      if (!textHit(item.username, 'username')) return false;
      if (!textHit(item.name, 'name')) return false;
      if (!textHit(item.phone, 'phone')) return false;
      if (!selectHit(item.role, 'role')) return false;
      return true;
    });
    const rows = list.map(function (item) {
      return '<tr><td>' + esc(item.username) + '</td><td>' + esc(item.name) + '</td><td>' + esc(item.phone) + '</td><td>' + esc(item.role) + '</td><td>' + esc(item.createdAt) + '</td></tr>';
    });
    return '<p class="page-note">这里展示已注册的运营账号。新同事可通过登录页自行注册。</p>' +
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
      ], list.length) +
      table(['账号', '姓名', '手机号', '角色', '创建时间'], rows);
  }

  function renderLogs(data) {
    const list = data.logs.filter(function (item) {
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
    ], list.length) + table(['时间', '操作人', '动作', '详情'], rows);
  }

  function getSettings() {
    const data = getData();
    return Object.assign({}, DEFAULT_SETTINGS, data.settings || {});
  }

  function saveSettings(next) {
    const data = getData();
    data.settings = next;
    saveData(data);
  }

  function settingSwitch(key, on) {
    return '<button type="button" class="switch' + (on ? ' is-on' : '') + '" data-setting="' + key + '"><i></i></button>';
  }

  function renderSettings() {
    const user = session();
    const conf = getSettings();
    return (
      '<div class="settings">' +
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
              '<span>云端识别</span><div>每户每月 60 次</div>' +
              '<span>ASR 开放句</span><div>每户每月 60 条</div>' +
              '<span>菜谱生成</span><div>每户每月 25 次</div>' +
              '<span>超限策略</span><div>降级为本地模板答案和待确认队列</div>' +
              '<span>成本目标</span><div>户月 ≤4 元，上限 5 元</div>' +
            '</div>' +
          '</div>' +
        '</div>' +
        '<div class="settings__grid">' +
          '<div class="card">' +
            '<h3>识别与告警</h3>' +
            '<div class="setting-row"><div><strong>忘关门提醒</strong><span>冷藏门开启 60 到 90 秒后告警</span></div>' + settingSwitch('doorAlert', conf.doorAlert) + '</div>' +
            '<div class="setting-row"><div><strong>停电告警</strong><span>设备断电后通知运营和用户</span></div>' + settingSwitch('powerAlert', conf.powerAlert) + '</div>' +
            '<div class="setting-row"><div><strong>镜头洁净度提醒</strong><span>可用率下降时提示清洁镜头</span></div>' + settingSwitch('lensAlert', conf.lensAlert) + '</div>' +
            '<div class="setting-row"><div><strong>夜间静音</strong><span>夜间降低主动播报频率</span></div>' + settingSwitch('nightQuiet', conf.nightQuiet) + '</div>' +
            '<div class="setting-row"><div><strong>置信度分层</strong><span>高于 90% 静默入库，60% 到 90% 开口确认，低于 60% 进入待确认队列</span></div></div>' +
          '</div>' +
          '<div class="card">' +
            '<h3>隐私与安全</h3>' +
            '<div class="setting-row"><div><strong>识别后删除片段</strong><span>事件片段抽帧识别后立即删除原片</span></div>' + settingSwitch('clipDelete', conf.clipDelete) + '</div>' +
            '<div class="setting-row"><div><strong>亲情守护仅结构化信号</strong><span>只返回有更新或长期未更新，不提供谁拿了什么</span></div>' + settingSwitch('careSignalOnly', conf.careSignalOnly) + '</div>' +
            '<div class="setting-row"><div><strong>实时画面</strong><span>后台不提供冰箱连续影像直播</span></div><span class="tag tag--mute">已关闭</span></div>' +
            '<div class="setting-row"><div><strong>人脸识别</strong><span>不做身份识别，也不记录取放人</span></div><span class="tag tag--mute">已关闭</span></div>' +
          '</div>' +
        '</div>' +

      '</div>'
    );
  }

  function renderDrawer(data) {
    if (!state.drawer) return '';
    const parts = state.drawer.split(':');
    const type = parts[0];
    const id = parts.slice(1).join(':');
    let title = '详情';
    let body = '';
    let actions = '';

    if (type === 'device') {
      const item = data.devices.find(function (d) { return d.id === id; });
      if (!item) return '';
      const shadow = (data.shadows || []).find(function (d) { return d.device === id; });
      title = item.id;
      body =
        '<div class="device-hero"><img src="./assets/device-ome.png" alt="" /><div><strong>' + esc(item.home) + '</strong><div class="muted">' + esc(item.fridge) + '</div></div></div>' +
        '<div class="kv" style="margin-top:16px">' +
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
        '</div>';
      actions = '<button class="btn btn--ghost" data-close="1">关闭</button>';
    }

    if (type === 'shadow') {
      const item = data.shadows.find(function (d) { return d.device === id; });
      if (!item) return '';
      title = item.device + ' 影子';
      body =
        '<div class="kv">' +
          '<span>家庭</span><div>' + esc(item.home) + '</div>' +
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
      actions = '<button class="btn" data-act="recheck-install" data-id="' + item.device + '">发起安装自检</button><button class="btn btn--ghost" data-close="1">关闭</button>';
    }

    if (type === 'install') {
      const item = data.installChecks.find(function (d) { return d.id === id; });
      if (!item) return '';
      title = '安装自检 ' + item.id;
      body =
        '<div class="kv">' +
          '<span>家庭</span><div>' + esc(item.home) + '</div>' +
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
      actions = '<button class="btn btn--ghost" data-close="1">关闭</button>';
    }

    if (type === 'session') {
      const item = data.sessions.find(function (d) { return d.id === id; });
      if (!item) return '';
      title = item.id;
      body =
        '<div class="kv">' +
          '<span>家庭</span><div>' + esc(item.home) + '</div>' +
          '<span>设备</span><div>' + esc(item.device) + '</div>' +
          '<span>区域</span><div>' + esc(item.zone) + '</div>' +
          '<span>开门</span><div>' + esc(item.openedAt) + '</div>' +
          '<span>关门</span><div>' + esc(item.closedAt) + '</div>' +
          '<span>状态</span><div>' + esc(item.status) + '</div>' +
          '<span>媒体</span><div>' + esc(item.media) + '</div>' +
          '<span>观测数</span><div>' + item.observations + '</div>' +
          '<span>模型</span><div>' + esc(item.model) + '</div>' +
          (item.fail ? '<span>失败原因</span><div>' + esc(item.fail) + '</div>' : '') +
        '</div>' +
        sessionTimeline(item);
      actions = /上传超时|失败/.test(item.status)
        ? '<button class="btn" data-act="retry-session" data-id="' + item.id + '">补偿处理</button><button class="btn btn--ghost" data-close="1">关闭</button>'
        : '<button class="btn btn--ghost" data-close="1">关闭</button>';
    }

    if (type === 'belief') {
      const item = data.beliefs.find(function (d) { return d.id === id; });
      if (!item) return '';
      title = item.name;
      body =
        '<div class="kv">' +
          '<span>家庭</span><div>' + esc(item.home) + '</div>' +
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
      actions = '<button class="btn btn--ghost" data-close="1">关闭</button>';
    }

    if (type === 'voice') {
      const item = data.voices.find(function (d) { return d.id === id; });
      if (!item) return '';
      title = item.id;
      body =
        '<div class="kv">' +
          '<span>家庭</span><div>' + esc(item.home) + '</div>' +
          '<span>设备</span><div>' + esc(item.device) + '</div>' +
          '<span>关联会话</span><div>' + esc(item.session) + '</div>' +
          '<span>转写文本</span><div>' + esc(item.asr) + '</div>' +
          '<span>意图</span><div>' + esc(item.intent) + '</div>' +
          '<span>工具调用</span><div>' + esc(item.tools) + '</div>' +
          '<span>回复</span><div>' + esc(item.reply) + '</div>' +
          '<span>时延</span><div>' + item.latency + ' ms</div>' +
          '<span>确认</span><div>' + esc(item.confirm) + '</div>' +
          '<span>结果</span><div>' + esc(item.result) + '</div>' +
          '<span>音频</span><div>不留存原始录音</div>' +
        '</div>';
      actions = '<button class="btn btn--ghost" data-close="1">关闭</button>';
    }

    if (type === 'job') {
      const item = data.pipeline.jobs.find(function (d) { return d.id === id; });
      if (!item) return '';
      title = item.id;
      body =
        '<div class="kv">' +
          '<span>会话</span><div>' + esc(item.session) + '</div>' +
          '<span>家庭</span><div>' + esc(item.home) + '</div>' +
          '<span>阶段</span><div>' + esc(item.stage) + '</div>' +
          '<span>状态</span><div>' + esc(item.status) + '</div>' +
          '<span>模型</span><div>' + esc(item.model) + '</div>' +
          '<span>耗时</span><div>' + esc(item.cost) + '</div>' +
        '</div>';
      actions = '<button class="btn btn--ghost" data-close="1">关闭</button>';
    }

    if (type === 'alert') {
      const item = data.alerts.find(function (d) { return d.id === id; });
      if (!item) return '';
      title = item.type;
      body = '<div class="kv"><span>家庭</span><div>' + esc(item.home) + '</div><span>设备</span><div>' + esc(item.device) + '</div><span>说明</span><div>' + esc(item.detail) + '</div><span>状态</span><div>' + esc(item.status) + '</div></div>';
      actions = '<button class="btn" data-act="close-alert" data-id="' + item.id + '">标记已处理</button><button class="btn btn--ghost" data-close="1">关闭</button>';
    }

    if (type === 'user') {
      const item = data.users.find(function (d) { return d.id === id; });
      if (!item) return '';
      title = item.name;
      body = '<div class="kv"><span>手机号</span><div>' + esc(item.phone) + '</div><span>家庭</span><div>' + esc(item.home) + '</div><span>服务</span><div>' + esc(item.plan) + '</div><span>最近活跃</span><div>' + esc(item.last) + '</div></div>';
      actions = '<button class="btn btn--ghost" data-close="1">关闭</button>';
    }

    if (type === 'family') {
      const item = data.families.find(function (d) { return d.id === id; });
      if (!item) return '';
      title = item.name;
      body = '<div class="kv"><span>户主</span><div>' + esc(item.owner) + '</div><span>成员</span><div>' + item.members + ' 人</div><span>设备</span><div>' + esc(item.device) + '</div><span>亲情守护</span><div>' + esc(item.care) + '</div><span>可见信号</span><div>有更新 / 长期未更新</div></div>';
      actions = '<button class="btn btn--ghost" data-close="1">关闭</button>';
    }

    if (type === 'pending') {
      const item = data.pending.find(function (d) { return d.id === id; });
      if (!item) return '';
      title = '待确认食材';
      body = '<div class="kv"><span>家庭</span><div>' + esc(item.home) + '</div><span>放入时间</span><div>' + esc(item.putAt) + '</div><span>候选</span><div>' + esc(item.candidates) + '</div><span>置信度</span><div>' + item.conf + '%</div><span>状态</span><div>' + esc(item.status) + '</div></div>';
      actions = '<button class="btn" data-act="urge-pending" data-id="' + item.id + '">催办用户确认</button><button class="btn btn--ghost" data-close="1">关闭</button>';
    }

    if (type === 'quota') {
      const item = data.quotas.find(function (d) { return d.home === id; });
      if (!item) return '';
      title = item.home + ' 云配额';
      body =
        '<div class="quota">' +
          quotaBar('云端识别', item.recog, 60) +
          quotaBar('ASR 开放句', item.asr, 60) +
          quotaBar('菜谱生成', item.recipe, 25) +
        '</div>' +
        '<p class="page-note" style="margin-top:16px">本月云成本 ' + item.cost.toFixed(1) + ' 元。' + (item.degrade ? '已超限，当前降级为本地模板答案和待确认队列。' : '仍在配额内。') + '</p>';
      actions = '<button class="btn btn--ghost" data-close="1">关闭</button>';
    }

    if (type === 'ticket') {
      const item = data.tickets.find(function (d) { return d.id === id; });
      if (!item) return '';
      title = item.type;
      body = '<div class="kv"><span>家庭</span><div>' + esc(item.home) + '</div><span>说明</span><div>' + esc(item.detail) + '</div><span>状态</span><div>' + esc(item.status) + '</div></div>';
      actions = '<button class="btn" data-act="close-ticket" data-id="' + item.id + '">完成工单</button><button class="btn btn--ghost" data-close="1">关闭</button>';
    }

    return '<div class="drawer-mask" data-close="1"></div><aside class="drawer"><h3>' + esc(title) + '</h3>' + body + '<div class="drawer__actions">' + actions + '</div></aside>';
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

  async function login(form) {
    const username = form.username.value.trim();
    const password = form.password.value;
    state.loginDraft = { username: username, password: password };
    try {
      const data = await api('/admin-api/system/auth/login', {
        method: 'POST',
        body: JSON.stringify({ username: username, password: password }),
      });
      setSession({
        username: username,
        name: username === 'admin' ? '系统管理员' : username,
        role: username === 'admin' ? '超级管理员' : '运营',
        phone: '',
        token: data.accessToken,
        userId: data.userId,
      });
      cachedData = null;
      state.authError = '';
      state.page = 'dashboard';
      render();
    } catch (err) {
      state.authError = err.message || '账号或密码不正确';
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
      setSession({
        username: username,
        name: name,
        role: role,
        phone: phone,
        token: data.accessToken,
        userId: data.userId,
      });
      cachedData = null;
      state.authError = '';
      state.agreed = false;
      state.page = 'dashboard';
      toast('注册成功');
      render();
    } catch (err) {
      fail(err.message || '注册失败');
    }
  }

  function fail(message) {
    state.authError = message;
    render();
  }

  document.addEventListener('click', function (event) {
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
      state.drawer = null;
      state.selectOpen = null;
      state.resetContentScroll = true;
      render();
      return;
    }
    if (event.target.closest('[data-logout]')) {
      addLog('退出后台', session().username);
      localStorage.removeItem(KEYS.session);
      state.authView = 'login';
      render();
      return;
    }
    const open = event.target.closest('[data-open]');
    if (open) {
      state.drawer = open.getAttribute('data-open');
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

  document.addEventListener('submit', function (event) {
    event.preventDefault();
    if (event.target.id === 'login-form') login(event.target);
    if (event.target.id === 'register-form') register(event.target);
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
