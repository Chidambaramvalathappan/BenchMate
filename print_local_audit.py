import json

with open('local_audit_results.json', 'r') as f:
    data = json.load(f)

for k, v in data.items():
    print(f"[{k}]")
    print("  Path:", v['path'])
    print("  Tech:", v['technology'], "| Build:", v['build_tool'])
    print("  Git:", v['has_git'], f"(Branch: {v.get('git_branch')}, Clean: {v.get('git_status_clean')}, Uncommitted: {v.get('uncommitted_count', 0)})")
    print("  Docs:", v['docs'])

