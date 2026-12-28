"""Checks the totals of the last TestNG run against the expected numbers.

Usage: python3 -I .github/scripts/expect-results.py "<label>" <passed> <failed>
For suites that fail ON PURPOSE (learning-failures.xml, always-run-enabled.xml): Maven runs them with
-Dmaven.test.failure.ignore=true, and this script makes the CI step fail only when the result is not
the one the lesson expects, for example when a test that should fail passes, or the suite did not run.
"""
import os
import sys
import xml.etree.ElementTree as ET

label, expected_passed, expected_failed = sys.argv[1], sys.argv[2], sys.argv[3]
path = os.path.join("target", "surefire-reports", "testng-results.xml")
if not os.path.exists(path):
    print(f"{label}: no testng-results.xml, so the suite did not run")
    sys.exit(1)

root = ET.parse(path).getroot()
passed, failed = root.get("passed", "0"), root.get("failed", "0")
print(f"{label}: passed {passed} (expected {expected_passed}), failed {failed} (expected {expected_failed})")
if (passed, failed) != (expected_passed, expected_failed):
    print(f"{label}: the result is not the one this lesson expects")
    sys.exit(1)
