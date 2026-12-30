// 仅在本机演示。令牌只保存在当前页面的内存中。
const view = id => document.getElementById(id)
const size = 8
let token = '', current = 1, rights = new Set()

function showLogin() {
  token = ''
  rights.clear()
  view('workspace').hidden = view('logout').hidden = true
  view('login').hidden = false
  view('notice').textContent = '选择一个演示账号，体验 SYS 登录和按钮权限。'
  view('tasks').replaceChildren()
  view('add').reset()
}

async function request(path, data) {
  const headers = token ? { 'jwt-auth': 'bearer ' + token } : {}
  let body = data
  if (data && !(data instanceof URLSearchParams)) {
    headers['Content-Type'] = 'application/json'
    body = JSON.stringify(data)
  }
  const response = await fetch(path, { method: data ? 'POST' : 'GET', headers, body })
  if (response.status === 401) {
    showLogin()
    throw Error('请重新登录')
  }
  const result = await response.json()
  if (!response.ok || result.success === false) throw Error(result.msg || '操作失败，请重试')
  return result.data ?? result
}

// 阻止重复提交，服务端仍对每个操作进行鉴权。
async function run(action) {
  const main = document.querySelector('main')
  if (main.inert) return
  main.inert = true
  view('error').textContent = ''
  try {
    await action()
  } catch (error) {
    view('error').textContent = error.message
  } finally {
    main.inert = false
  }
}

async function login(username, password) {
  const auth = await request('/ma-auth/token', new URLSearchParams({ grant_type: 'password', username, password }))
  token = auth.infos.access_token
  try {
    const [permissions, profile] = await Promise.all([request('/ma-system/menu/rights'), request('/demo/me')])
    rights = new Set(permissions)
    view('filter').value = ''
    current = 1
    await refresh()
    view('notice').textContent = [username, profile.name, ...profile.departments].filter(Boolean).join(' · ')
    view('login').hidden = true
    view('workspace').hidden = view('logout').hidden = false
    view('add').hidden = !rights.has('task_add')
  } catch (error) {
    showLogin()
    throw error
  }
}

function renderTask(task) {
  const row = view('task').content.firstElementChild.cloneNode(true)
  const check = row.querySelector('input')
  const edit = row.querySelector('.edit')
  const remove = row.querySelector('.remove')
  row.querySelector('span').textContent = task.title
  check.checked = task.done
  check.disabled = edit.hidden = !rights.has('task_edit')
  remove.hidden = !rights.has('task_delete')
  check.onchange = () => run(async () => {
    try {
      await request('/demo/tasks/update', { ...task, done: check.checked })
    } finally {
      check.checked = task.done
      await refresh()
    }
  })
  edit.onclick = () => {
    const title = prompt('编辑待办', task.title)?.trim()
    if (!title || title === task.title) return
    run(async () => {
      await request('/demo/tasks/update', { ...task, title })
      await refresh()
    })
  }
  remove.onclick = () => {
    if (!confirm('删除「' + task.title + '」？')) return
    run(async () => {
      await request('/demo/tasks/remove?ids=' + encodeURIComponent(task.id), {})
      await refresh()
    })
  }
  return row
}

async function refresh() {
  const params = new URLSearchParams({ current, size })
  if (view('filter').value) params.set('done', view('filter').value)
  const page = await request('/demo/tasks/list?' + params)
  const last = Math.max(1, Math.ceil(page.total / size))
  if (current > last) {
    current = last
    return refresh()
  }
  view('tasks').replaceChildren(...page.records.map(renderTask))
  view('count').textContent = page.total ? '共 ' + page.total + ' 项' : '暂无待办'
  view('page').textContent = current + ' / ' + last
  view('previous').disabled = current <= 1
  view('next').disabled = current >= last
  view('pages').hidden = last === 1
}

view('admin').onclick = () => run(() => login('devadmin', 'DemoOnly!83'))
view('reader').onclick = () => run(() => login('devreader', 'DemoRead!83'))
view('logout').onclick = () => run(async () => {
  try { await request('/ma-auth/logout') } finally { showLogin() }
})
view('filter').onchange = () => run(() => { current = 1; return refresh() })
view('previous').onclick = () => run(() => { current--; return refresh() })
view('next').onclick = () => run(() => { current++; return refresh() })
view('add').onsubmit = event => {
  event.preventDefault()
  const title = view('title').value.trim()
  if (!title) return
  run(async () => {
    await request('/demo/tasks/save', { title })
    current = 1
    view('filter').value = view('title').value = ''
    await refresh()
  })
}
