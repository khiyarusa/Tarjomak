#!/usr/bin/env python3
import os, re, sys
root=os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
errors=[]
mds=[]
for dp,dn,fn in os.walk(root):
    if '/.git' in dp: continue
    for f in fn:
        if f.endswith('.md'): mds.append(os.path.join(dp,f))
for p in mds:
    text=open(p,encoding='utf-8').read()
    for target in re.findall(r'\]\(([^)#]+)(?:#[^)]*)?\)', text):
        if target.startswith(('http://','https://','mailto:')): continue
        tp=os.path.normpath(os.path.join(os.path.dirname(p),target))
        if not os.path.exists(tp): errors.append(f'{os.path.relpath(p,root)} -> {target}')
stages=[f for f in mds if '/docs/stages/stage-' in f]
skills=[f for f in mds if '/.opencode/skills/' in f]
print(f'markdown files: {len(mds)}, stages: {len(stages)}, skills: {len(skills)}')
if len(stages)!=80: errors.append(f'expected 80 stages, got {len(stages)}')
if len(skills)!=28: errors.append(f'expected 28 skills, got {len(skills)}')
if errors:
    print('\n'.join(errors)); sys.exit(1)
import subprocess
for tool in ('a11y_audit.py', 'bundle_check.py', 'release_readiness_check.py', 'ocr_benchmark.py', 'translation_eval.py', 'perf_gate.py', 'contrast_audit.py', 'static_quality_check.py', 'benchmark_report.py', 'beginner_acceptance.py'):
    result = subprocess.run([sys.executable, str(os.path.join(root, 'tools', tool))], capture_output=True, text=True)
    if result.returncode != 0:
        print(result.stdout)
        print(result.stderr)
        sys.exit(1)
    print(result.stdout.strip())
print('docs check OK')
