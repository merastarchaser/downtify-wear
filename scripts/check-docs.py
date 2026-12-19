#!/usr/bin/env python3
"""Check published relative links/images and required distribution notices offline."""
from pathlib import Path
import re
import sys
from urllib.parse import unquote, urlsplit

ROOT = Path(__file__).resolve().parent.parent
files = [ROOT / name for name in ('README.md', 'NOTICE.md', 'CONTRIBUTING.md', 'SECURITY.md')]
files += sorted((ROOT / 'docs').glob('*.md'))
errors = []
count = 0
for path in files:
    text = re.sub(r'```.*?```', '', path.read_text(), flags=re.S)
    links = re.findall(r'\]\(([^)]+)\)', text)
    links += re.findall(r'(?:src|href)=["\']([^"\']+)["\']', text)
    for ref in links:
        url = urlsplit(ref.strip().split(' "', 1)[0].strip('<>'))
        if url.scheme or url.netloc or not url.path:
            continue
        target = (path.parent / unquote(url.path)).resolve()
        count += 1
        if not target.is_relative_to(ROOT) or not target.exists():
            errors.append(f'{path.relative_to(ROOT)}: missing/nonportable link: {ref}')

for name in ('LICENSE', 'NOTICE.md', '.github/CODEOWNERS'):
    if not (ROOT / name).is_file():
        errors.append(f'Missing {name}')
if '* @merastarchaser' not in (ROOT / '.github/CODEOWNERS').read_text():
    errors.append('CODEOWNERS must identify the fork owner')
if 'https://github.com/henriquesebastiao/downtify-android' not in (ROOT / 'NOTICE.md').read_text():
    errors.append('Upstream attribution is missing')
if 'GNU GENERAL PUBLIC LICENSE' not in (ROOT / 'LICENSE').read_text():
    errors.append('GPL license text is missing')
if errors:
    print('\n'.join(errors), file=sys.stderr)
    sys.exit(1)
print(f'Checked {len(files)} documents, {count} local references and distribution notices.')
