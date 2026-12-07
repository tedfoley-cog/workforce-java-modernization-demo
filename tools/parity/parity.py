#!/usr/bin/env python3
"""Live behavioural-equivalence harness: legacy-app (Java 8) vs modern-app (Java 21).

Replays the same request script against both running apps, compares status codes,
JSON bodies (semantic, key-order-insensitive), the server-rendered dashboard (cards,
roster, header, footer) and the OpenAPI surface, then writes a JSON + self-contained
HTML report. Exits non-zero on any mismatch not listed in expected-divergences.json.

    parity.py compare --legacy http://localhost:8080 --modern http://localhost:8081 --out out/
    parity.py capture --base http://localhost:8080 --out ../../modern-app/src/test/resources/golden/api
"""
import argparse
import datetime as dt
import html
import json
import os
import re
import sys
import urllib.error
import urllib.request
from html.parser import HTMLParser

HERE = os.path.dirname(os.path.abspath(__file__))
EMPLOYEE_IDS = range(1, 7)
VOLATILE_ERROR_KEYS = {"timestamp"}


def cases():
    yield "employees-list", "/api/employees", "json"
    for i in EMPLOYEE_IDS:
        yield f"employee-{i}", f"/api/employees/{i}", "json"
    yield "employees-list-trailing-slash", "/api/employees/", "json"
    yield "employee-unknown", "/api/employees/999", "json"
    yield "employee-bad-id", "/api/employees/abc", "json"
    for i in EMPLOYEE_IDS:
        yield f"payslip-{i}", f"/api/payroll/payslip/{i}", "json"
    yield "payslip-unknown", "/api/payroll/payslip/999", "json"
    yield "pending-leave", "/api/leave/pending", "json"
    yield "dashboard-initial", "/dashboard", "html"
    for i in EMPLOYEE_IDS:
        yield f"leave-balance-{i}", f"/api/leave/balance/{i}", "json"
    yield "leave-balance-unknown-employee", "/api/leave/balance/999", "json"
    yield "dashboard-after-accrual", "/dashboard", "html"
    yield "pending-leave-after-accrual", "/api/leave/pending", "json"
    yield "openapi-surface", "/v3/api-docs", "openapi"


def fetch(base, path):
    req = urllib.request.Request(base.rstrip("/") + path, headers={"Accept": "application/json, text/html"})
    try:
        with urllib.request.urlopen(req, timeout=20) as r:
            return r.status, r.read().decode("utf-8")
    except urllib.error.HTTPError as e:
        return e.code, e.read().decode("utf-8")


class DashboardParser(HTMLParser):
    """Extracts the business content of dashboard.html: company, cards, roster rows, footer."""

    def __init__(self):
        super().__init__()
        self.stack, self.cards, self.rows, self.company, self.footer = [], {}, [], None, None
        self._label, self._row, self._cell = None, None, None

    def handle_starttag(self, tag, attrs):
        cls = dict(attrs).get("class", "") or ""
        self.stack.append((tag, cls))
        if tag == "tr" and any(t == "tbody" for t, _ in self.stack):
            self._row = []
        if tag == "td" and self._row is not None:
            self._cell = ""

    def handle_endtag(self, tag):
        if tag == "td" and self._row is not None and self._cell is not None:
            self._row.append(self._cell.strip())
            self._cell = None
        if tag == "tr" and self._row is not None:
            self.rows.append(self._row)
            self._row = None
        while self.stack:
            t, _ = self.stack.pop()
            if t == tag:
                break

    def handle_data(self, data):
        text = data.strip()
        if not text or not self.stack:
            if self._cell is not None:
                self._cell += data
            return
        tag, cls = self.stack[-1]
        if self._cell is not None:
            self._cell += data
        elif tag == "h1" and any(t == "header" for t, _ in self.stack):
            self.company = text
        elif tag == "footer":
            self.footer = text
        elif "label" in cls.split():
            self._label = text
        elif "value" in cls.split() and self._label:
            self.cards[self._label] = text
            self._label = None


def normalise(kind, status, body):
    if kind == "html":
        p = DashboardParser()
        p.feed(body)
        return {"company": p.company, "cards": p.cards, "roster": p.rows, "footer": p.footer}
    if kind == "openapi":
        doc = json.loads(body)
        return sorted(f"{m.upper()} {path}" for path, ops in doc.get("paths", {}).items() for m in ops)
    if not body.strip():
        return None
    try:
        data = json.loads(body)
    except ValueError:
        # Whitelabel error pages embed the render time; drop it so identical errors compare equal.
        body = re.sub(r"<div id='created'>.*?</div>", "", body, flags=re.S)
        return {"non_json_body": body.strip()[:2000]}
    if status >= 400 and isinstance(data, dict):
        data = {k: v for k, v in data.items() if k not in VOLATILE_ERROR_KEYS and k != "trace"}
    return data


def run_compare(args):
    expected = json.load(open(os.path.join(HERE, "expected-divergences.json")))
    results = []
    for name, path, kind in cases():
        ls, lb = fetch(args.legacy, path)
        ms, mb = fetch(args.modern, path)
        ln, mn = normalise(kind, ls, lb), normalise(kind, ms, mb)
        match = ls == ms and ln == mn
        exp = expected.get(name)
        if match:
            verdict = "match"
        elif exp and exp["legacy_status"] == ls and exp["modern_status"] == ms:
            verdict = "expected-divergence"
        else:
            verdict = "MISMATCH"
        results.append({"case": name, "path": path, "kind": kind, "verdict": verdict,
                        "legacy": {"status": ls, "body": ln}, "modern": {"status": ms, "body": mn},
                        "finding": exp and exp.get("finding"), "reason": exp and exp.get("reason")})
        print(f"{verdict:20} {ls:>3} {ms:>3}  {path}")

    summary = {v: sum(1 for r in results if r["verdict"] == v) for v in ("match", "expected-divergence", "MISMATCH")}
    report = {"generated": dt.datetime.now().astimezone().isoformat(timespec="seconds"),
              "legacy": args.legacy, "modern": args.modern, "summary": summary, "results": results}
    os.makedirs(args.out, exist_ok=True)
    json.dump(report, open(os.path.join(args.out, "parity-report.json"), "w"), indent=2)
    open(os.path.join(args.out, "parity-report.html"), "w").write(render_html(report))
    print(f"\n{summary['match']} match, {summary['expected-divergence']} expected divergence, "
          f"{summary['MISMATCH']} mismatch -> {os.path.join(args.out, 'parity-report.html')}")
    return 1 if summary["MISMATCH"] else 0


def run_capture(args):
    os.makedirs(args.out, exist_ok=True)
    wanted = {"employees-list", "pending-leave"} | {f"payslip-{i}" for i in EMPLOYEE_IDS} | {
        f"employee-{i}" for i in EMPLOYEE_IDS}
    for name, path, kind in cases():
        if name in wanted:
            status, body = fetch(args.base, path)
            assert status == 200, (path, status)
            with open(os.path.join(args.out, f"{name}.json"), "w") as f:
                json.dump(json.loads(body), f, indent=2)
                f.write("\n")
            print(f"captured {path} -> {name}.json")
    return 0


def pretty(v):
    return html.escape(json.dumps(v, indent=2, ensure_ascii=False)) if v is not None else "<em>(empty body)</em>"


def render_html(report):
    s = report["summary"]
    total = sum(s.values())
    ok = s["MISMATCH"] == 0
    rows = []
    for r in report["results"]:
        badge = {"match": "ok", "expected-divergence": "warn", "MISMATCH": "bad"}[r["verdict"]]
        note = ""
        if r["verdict"] == "expected-divergence":
            note = f"<div class='note'><b>{html.escape(r['finding'])}</b> — {html.escape(r['reason'])}</div>"
        same = r["legacy"]["body"] == r["modern"]["body"]
        body_cells = (f"<td colspan='2'><details><summary>identical body</summary><pre>{pretty(r['legacy']['body'])}</pre>"
                      f"</details></td>") if same else (
            f"<td><pre>{pretty(r['legacy']['body'])}</pre></td><td><pre>{pretty(r['modern']['body'])}</pre></td>")
        rows.append(f"<tr class='{badge}'><td><span class='b {badge}'>{r['verdict']}</span></td>"
                    f"<td><code>{html.escape(r['path'])}</code><div class='case'>{r['case']}</div>{note}</td>"
                    f"<td class='st'>{r['legacy']['status']}</td><td class='st'>{r['modern']['status']}</td>{body_cells}</tr>")
    return f"""<!DOCTYPE html><html lang="en"><head><meta charset="utf-8"><title>Workforce parity report</title>
<style>
body{{font-family:'Segoe UI',system-ui,sans-serif;background:#f0f2f5;color:#1e293b;margin:0}}
header{{background:linear-gradient(135deg,#1e3a5f,#0f172a);color:#fff;padding:1.5rem 2rem}}
header h1{{margin:0;font-size:1.5rem}} header p{{margin:.3rem 0 0;color:#94a3b8;font-size:.85rem}}
.wrap{{max-width:1400px;margin:1.5rem auto;padding:0 1rem}}
.cards{{display:grid;grid-template-columns:repeat(4,1fr);gap:1rem;margin-bottom:1.5rem}}
.card{{background:#fff;border-radius:10px;padding:1.2rem;box-shadow:0 1px 4px rgba(0,0,0,.08);border-left:4px solid #3b82f6}}
.card.ok{{border-left-color:#10b981}} .card.warn{{border-left-color:#f59e0b}} .card.bad{{border-left-color:#ef4444}}
.card .l{{font-size:.75rem;color:#64748b;text-transform:uppercase;letter-spacing:.05em}} .card .v{{font-size:2rem;font-weight:700}}
.verdict{{padding:1rem 1.2rem;border-radius:10px;margin-bottom:1.5rem;font-weight:600;
 background:{'#d1fae5' if ok else '#fee2e2'};color:{'#065f46' if ok else '#991b1b'}}}
table{{width:100%;border-collapse:collapse;background:#fff;border-radius:10px;overflow:hidden;box-shadow:0 1px 4px rgba(0,0,0,.08)}}
th{{background:#f8fafc;text-align:left;padding:.6rem .8rem;font-size:.75rem;color:#64748b;text-transform:uppercase;border-bottom:2px solid #e2e8f0}}
td{{padding:.6rem .8rem;border-bottom:1px solid #f1f5f9;vertical-align:top;font-size:.85rem}}
td.st{{font-weight:700;text-align:center}} .case{{color:#94a3b8;font-size:.75rem}}
pre{{margin:0;max-height:260px;overflow:auto;font-size:.72rem;background:#f8fafc;padding:.5rem;border-radius:6px}}
.b{{display:inline-block;padding:.15rem .55rem;border-radius:999px;font-size:.7rem;font-weight:700;text-transform:uppercase}}
.b.ok{{background:#d1fae5;color:#065f46}} .b.warn{{background:#fef3c7;color:#92400e}} .b.bad{{background:#fee2e2;color:#991b1b}}
.note{{margin-top:.4rem;font-size:.78rem;color:#92400e;background:#fffbeb;border-left:3px solid #f59e0b;padding:.4rem .6rem}}
summary{{cursor:pointer;color:#64748b;font-size:.8rem}}
</style></head><body>
<header><h1>Behavioural-equivalence report — Globex Workforce</h1>
<p>Legacy Java 8 · Spring Boot 2.7 ({html.escape(report['legacy'])}) vs modern Java 21 · Spring Boot 3 ({html.escape(report['modern'])}) — generated {report['generated']}</p></header>
<div class="wrap">
<div class="verdict">{'PASS' if ok else 'FAIL'} — {s['match']} of {total} requests identical, {s['expected-divergence']} documented divergence, {s['MISMATCH']} unexpected mismatch</div>
<div class="cards">
<div class="card"><div class="l">Requests replayed</div><div class="v">{total}</div></div>
<div class="card ok"><div class="l">Identical</div><div class="v">{s['match']}</div></div>
<div class="card warn"><div class="l">Documented divergence</div><div class="v">{s['expected-divergence']}</div></div>
<div class="card {'ok' if ok else 'bad'}"><div class="l">Unexpected mismatch</div><div class="v">{s['MISMATCH']}</div></div>
</div>
<table><thead><tr><th>Verdict</th><th>Request</th><th>Legacy</th><th>Modern</th><th>Legacy body</th><th>Modern body</th></tr></thead>
<tbody>{''.join(rows)}</tbody></table></div></body></html>"""


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    sub = ap.add_subparsers(dest="cmd", required=True)
    c = sub.add_parser("compare")
    c.add_argument("--legacy", default="http://localhost:8080")
    c.add_argument("--modern", default="http://localhost:8081")
    c.add_argument("--out", default=os.path.join(HERE, "out"))
    k = sub.add_parser("capture")
    k.add_argument("--base", default="http://localhost:8080")
    k.add_argument("--out", required=True)
    args = ap.parse_args()
    return run_compare(args) if args.cmd == "compare" else run_capture(args)


if __name__ == "__main__":
    sys.exit(main())
