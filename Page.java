public class Page {
    public static final String HTML = """
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Bank Account Manager</title>
<style>
  body { font-family: Arial, Helvetica, sans-serif; background: #eef2f7; color: #1f2937; margin: 0; }
  .top { background: #0b3d6e; color: #fff; padding: 18px 30px; }
  .top h1 { margin: 0; font-size: 24px; }
  .top p { margin: 4px 0 0 0; font-size: 13px; color: #cfe0f5; }
  .wrap { width: 1040px; margin: 20px auto; }
  .col { float: left; width: 506px; }
  .col.r { float: right; }
  .clear { clear: both; }
  .card { background: #fff; border: 1px solid #d5dde8; border-radius: 8px; padding: 16px 18px; margin-bottom: 16px; }
  .card h2 { margin: 0 0 12px 0; font-size: 16px; color: #0b3d6e; }
  label { display: block; font-size: 12px; color: #6b7280; margin: 8px 0 3px 0; }
  input, select { width: 100%; box-sizing: border-box; padding: 8px; border: 1px solid #c4cfdd; border-radius: 5px; font-size: 14px; background: #fff; }
  button { background: #0b3d6e; color: #fff; border: 0; border-radius: 5px; padding: 9px 14px; font-size: 13px; cursor: pointer; margin: 10px 6px 0 0; }
  button.w { background: #b45309; }
  button.g { background: #15803d; }
  button.x { background: #6b7280; }
  .msg { padding: 9px 12px; border-radius: 5px; font-size: 13px; margin-top: 12px; }
  .ok { background: #dcfce7; color: #166534; }
  .err { background: #fee2e2; color: #991b1b; }
  .none { display: none; }
  table { width: 100%; border-collapse: collapse; font-size: 13px; }
  th { text-align: left; font-size: 11px; color: #6b7280; text-transform: uppercase; padding: 6px 6px; border-bottom: 2px solid #e5e9f0; }
  td { padding: 8px 6px; border-bottom: 1px solid #edf0f5; vertical-align: top; }
  .num { text-align: right; }
  .badge { white-space: nowrap; display: inline-block; padding: 2px 8px; border-radius: 10px; font-size: 11px; font-weight: bold; }
  .Savings { background: #dbeafe; color: #1e40af; }
  .Current { background: #fef3c7; color: #92400e; }
  .FixedDeposit { background: #ede9fe; color: #5b21b6; }
  .neg { color: #b91c1c; font-weight: bold; }
  .log { font-family: Consolas, monospace; font-size: 12px; line-height: 1.7; }
  .log .bad { color: #b91c1c; }
  .log .good { color: #166534; }
</style>
</head>
<body>
<div class="top">
  <h1>Bank Account Manager</h1>
  <p>Savings, Current and Fixed Deposit accounts with their own interest and withdrawal rules</p>
</div>
<div class="wrap">
  <div class="col">
    <div class="card">
      <h2>Open Account</h2>
      <label>Account type</label>
      <select id="type" onchange="typeChanged()">
        <option value="savings">Savings</option>
        <option value="current">Current</option>
        <option value="fd">Fixed Deposit</option>
      </select>
      <label>Holder name</label>
      <input id="holder" placeholder="e.g. Aleem">
      <label>Opening amount (Rs.)</label>
      <input id="amount" type="number" placeholder="e.g. 5000">
      <div id="tenureBox" class="none">
        <label>Tenure (months)</label>
        <input id="tenure" type="number" value="12">
      </div>
      <button onclick="openAccount()">Open account</button>
    </div>
  </div>
  <div class="col r">
    <div class="card">
      <h2>Transactions</h2>
      <label>Account</label>
      <select id="acc"></select>
      <label>Amount (Rs.) - not needed for FD closure or interest</label>
      <input id="opamt" type="number" placeholder="e.g. 1000">
      <button class="g" onclick="op('deposit')">Deposit</button>
      <button class="w" onclick="op('withdraw')">Withdraw</button>
      <button onclick="op('interest')">Credit interest</button>
      <button class="x" onclick="op('advance')">FD: +1 month</button>
    </div>
  </div>
  <div class="clear"></div>
  <div id="msg" class="msg none"></div>

  <div class="card" style="margin-top:16px">
    <h2>All Accounts</h2>
    <table>
      <thead><tr><th>ID</th><th>Holder</th><th>Type</th><th class="num">Balance (Rs.)</th><th class="num">Interest (Rs.)</th><th>Status</th></tr></thead>
      <tbody id="rows"></tbody>
    </table>
  </div>

  <div class="card">
    <h2>Rules by Account Type (overridden methods)</h2>
    <table>
      <thead><tr><th>Type</th><th style="text-transform:none">calculateInterest()</th><th style="text-transform:none">withdraw()</th></tr></thead>
      <tbody id="rules"></tbody>
    </table>
  </div>

  <div class="card">
    <h2>Transaction Log</h2>
    <div id="log" class="log"></div>
  </div>
</div>
<script>
function $(id) { return document.getElementById(id); }
function enc(v) { return encodeURIComponent(v); }
function money(n) { return Number(n).toFixed(2); }
function cls(t) { return t.replace(' ', ''); }

function api(method, url, data, cb) {
  var x = new XMLHttpRequest();
  x.open(method, url, true);
  x.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
  x.onreadystatechange = function () {
    if (x.readyState == 4) {
      var r;
      try { r = JSON.parse(x.responseText); } catch (e) { r = { ok: false, message: 'Server error' }; }
      cb(r);
    }
  };
  x.send(data || null);
}

function typeChanged() {
  $('tenureBox').className = $('type').value == 'fd' ? '' : 'none';
}

function showMsg(r) {
  var m = $('msg');
  m.className = 'msg ' + (r.ok ? 'ok' : 'err');
  m.textContent = (r.ok ? 'Success: ' : 'Rejected: ') + r.message;
}

function done(r) { showMsg(r); refresh(); }

function openAccount() {
  var d = 'type=' + enc($('type').value) + '&holder=' + enc($('holder').value) +
          '&amount=' + enc($('amount').value) + '&tenure=' + enc($('tenure').value);
  api('POST', '/api/create', d, done);
}

function op(kind) {
  var d = 'id=' + enc($('acc').value) + '&amount=' + enc($('opamt').value) + '&months=1';
  api('POST', '/api/' + kind, d, done);
}

function loadAccounts() {
  api('GET', '/api/accounts', null, function (list) {
    var h = '', o = '', i, a, sel = $('acc').value;
    for (i = 0; i < list.length; i++) {
      a = list[i];
      h += '<tr><td>' + a.id + '</td><td>' + a.holder + '</td>' +
           '<td><span class="badge ' + cls(a.type) + '">' + a.type + '</span></td>' +
           '<td class="num' + (a.balance < 0 ? ' neg' : '') + '">' + money(a.balance) + '</td>' +
           '<td class="num">' + money(a.interest) + '</td><td>' + a.status + '</td></tr>';
      o += '<option value="' + a.id + '">#' + a.id + ' - ' + a.holder + ' (' + a.type + ')</option>';
    }
    $('rows').innerHTML = h;
    $('acc').innerHTML = o;
    if (sel) { $('acc').value = sel; }
  });
}

function loadRules() {
  api('GET', '/api/rules', null, function (list) {
    var h = '', i, a;
    for (i = 0; i < list.length; i++) {
      a = list[i];
      h += '<tr><td><span class="badge ' + cls(a.type) + '">' + a.type + '</span></td><td>' +
           a.interest + '</td><td>' + a.withdrawal + '</td></tr>';
    }
    $('rules').innerHTML = h;
  });
}

function loadLog() {
  api('GET', '/api/log', null, function (list) {
    var h = '', i;
    for (i = 0; i < list.length; i++) {
      h += '<div class="' + (list[i].indexOf('REJECTED') > -1 ? 'bad' : 'good') + '">' + list[i] + '</div>';
    }
    $('log').innerHTML = h || 'No transactions yet';
  });
}

function refresh() { loadAccounts(); loadLog(); }
loadRules();
refresh();
</script>
</body>
</html>
""";
}
