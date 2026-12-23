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
if len(stages)!=40: errors.append(f'expected 40 stages, got {len(stages)}')
if len(skills)!=20: errors.append(f'expected 20 skills, got {len(skills)}')
if errors:
    print('\n'.join(errors)); sys.exit(1)
print('docs check OK')
