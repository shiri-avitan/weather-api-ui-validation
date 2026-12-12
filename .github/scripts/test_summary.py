"""Turns TestNG's testng-results.xml into a Markdown table for the GitHub Actions run summary."""
import sys
import xml.etree.ElementTree as ET

ICONS = {"PASS": "✅", "FAIL": "❌", "SKIP": "⏭️"}

try:
    root = ET.parse(sys.argv[1]).getroot()
except (OSError, ET.ParseError) as error:
    print(f"### Test results\n\nNo TestNG results found ({error}).")
    sys.exit(0)

print("### Test results\n")
print(f"**{root.get('passed')} passed, {root.get('failed')} failed, {root.get('skipped')} skipped** "
      f"(total {root.get('total')})\n")
print("| | Test | Data | Time |")
print("|---|---|---|---|")
for method in root.iter("test-method"):
    if method.get("is-config") == "true":
        continue
    params = [p.findtext("value", "").strip() for p in method.iter("param")]
    seconds = int(method.get("duration-ms", "0")) / 1000
    print(f"| {ICONS.get(method.get('status'), '?')} | {method.get('name')} | {', '.join(params)} | {seconds:.1f}s |")
