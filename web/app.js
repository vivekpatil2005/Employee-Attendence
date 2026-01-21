async function api(path, opts) {
  const res = await fetch(path, opts);
  const txt = await res.text();
  try { return JSON.parse(txt); } catch (e) { return txt; }
}

async function loadEmployees() {
  const list = await api('/api/employees');
  const ul = document.getElementById('employees'); ul.innerHTML = '';
  list.forEach(e => {
    const li = document.createElement('li');
    li.textContent = `${e.id}: ${e.name} (${e.department})`;
    ul.appendChild(li);
  });
}

document.getElementById('add').addEventListener('click', async () => {
  const name = document.getElementById('name').value;
  const dept = document.getElementById('dept').value;
  await api('/api/employees', {method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify({name, department:dept})});
  await loadEmployees();
});

document.getElementById('checkin').addEventListener('click', async () => {
  const id = parseInt(document.getElementById('empId').value);
  await api('/api/checkin', {method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify({employeeId: id})});
});

document.getElementById('checkout').addEventListener('click', async () => {
  const id = parseInt(document.getElementById('empId').value);
  await api('/api/checkout', {method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify({employeeId: id})});
});

document.getElementById('report').addEventListener('click', async () => {
  const start = document.getElementById('start').value;
  const end = document.getElementById('end').value;
  const r = await api(`/api/report?start=${start}&end=${end}`);
  const ul = document.getElementById('reportList'); ul.innerHTML = '';
  r.forEach(e => {
    const li = document.createElement('li');
    li.textContent = `${e.id}: ${e.name} (${e.department}) - Days: ${e.daysPresent}`;
    ul.appendChild(li);
  });
});

document.getElementById('exportCsv').addEventListener('click', async () => {
  const start = document.getElementById('start').value;
  const end = document.getElementById('end').value;
  const url = `/api/report/csv?start=${start}&end=${end}`;
  const res = await fetch(url);
  if (!res.ok) { alert('Export failed'); return; }
  const blob = await res.blob();
  const link = document.createElement('a');
  link.href = URL.createObjectURL(blob);
  link.download = 'attendance_report.csv';
  document.body.appendChild(link);
  link.click();
  link.remove();
});

loadEmployees();
