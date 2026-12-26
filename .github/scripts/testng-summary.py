"""Prints the totals of the last TestNG run, and every failed or skipped test with its reason.

Usage: python3 -I .github/scripts/testng-summary.py "<label>"
Reads target/surefire-reports/testng-results.xml (each Maven run writes it again), prints to the
log, and appends a table to the GitHub job summary when GITHUB_STEP_SUMMARY is set. CI artifacts
are handy on github.com, but the log and the summary are what everyone can read.
"""
import os
import sys
import xml.etree.ElementTree as ET

label = sys.argv[1] if len(sys.argv) > 1 else "TestNG"
path = os.path.join("target", "surefire-reports", "testng-results.xml")
if not os.path.exists(path):
    print(f"{label}: no testng-results.xml (the run did not start)")
    sys.exit(0)

root = ET.parse(path).getroot()
totals = {k: root.get(k, "0") for k in ("total", "passed", "failed", "skipped")}
rows = []
for cls in root.iter("class"):
    for method in cls.iter("test-method"):
        if method.get("is-config") == "true":
            continue
        status = method.get("status")
        if status in ("FAIL", "SKIP"):
            message = method.find("exception/message")
            reason = (message.text or "").strip().splitlines()[0] if message is not None and message.text else ""
            rows.append((status, f"{cls.get('name')}.{method.get('name')}", reason[:160]))

line = f"{label}: total {totals['total']}, passed {totals['passed']}, failed {totals['failed']}, skipped {totals['skipped']}"
print(line)
for status, name, reason in rows:
    print(f"  {status} {name}: {reason}")

summary = os.environ.get("GITHUB_STEP_SUMMARY")
if summary:
    with open(summary, "a", encoding="utf-8") as out:
        out.write(f"### {label}\n\n| Total | Passed | Failed | Skipped |\n|---|---|---|---|\n")
        out.write(f"| {totals['total']} | {totals['passed']} | {totals['failed']} | {totals['skipped']} |\n\n")
        if rows:
            out.write("| Result | Test | Reason |\n|---|---|---|\n")
            for status, name, reason in rows:
                out.write(f"| {status} | `{name}` | {reason.replace('|', '/')} |\n")
            out.write("\n")
