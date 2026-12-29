"""Checks the Allure results of suites/allure.xml (the Allure lesson, docs/allure-reports.md).

Usage: python3 -I .github/scripts/allure-check.py target/allure-results
Fails when the listener wrote no results, when a test did not pass, or when the parts the lesson
teaches are missing: Epic/Feature/Story labels, @Step steps (these need the AspectJ agent),
attachments, the environment file and the categories file.
"""
import glob
import json
import os
import sys

folder = sys.argv[1]
# Every suite writes Allure results; this check looks at the lesson's own tests only.
results = [json.load(open(path, encoding="utf-8")) for path in glob.glob(os.path.join(folder, "*-result.json"))]
results = [r for r in results if ".reporting.AllureReportTest." in r.get("fullName", "")]
problems = []
if len(results) < 6:
    problems.append(f"expected at least 6 test results, found {len(results)}")


def all_steps(node):
    for step in node.get("steps", []):
        yield step
        yield from all_steps(step)


for result in results:
    name, labels = result.get("name"), {label["name"] for label in result.get("labels", [])}
    if result.get("status") != "passed":
        problems.append(f"{name}: status {result.get('status')}")
    for wanted in ("epic", "feature", "story", "severity"):
        if wanted not in labels:
            problems.append(f"{name}: no {wanted} label")
    if not list(all_steps(result)):
        problems.append(f"{name}: no steps (is the AspectJ agent in pom.xml?)")

fee_runs = [r for r in results if r.get("name") == "feeDependsOnCardType"]
if not any(r.get("attachments") or any(s.get("attachments") for s in all_steps(r)) for r in fee_runs):
    problems.append("feeDependsOnCardType: no @Attachment receipt")
for wanted in ("environment.properties", "categories.json"):
    if not os.path.exists(os.path.join(folder, wanted)):
        problems.append(f"no {wanted}")

print(f"Allure results: {len(results)} tests, {sum(r.get('status') == 'passed' for r in results)} passed")
for problem in problems:
    print("  problem:", problem)
sys.exit(1 if problems else 0)
