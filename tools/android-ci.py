#!/usr/bin/env python3
"""Conservative SDK discovery and APK validation for Mimir Android CI."""
import argparse
from pathlib import Path
import re
import sys
import zipfile


def sdk(root, requested):
    if requested != 'auto':
        if not re.fullmatch(r'[1-9][0-9]{0,2}', requested):
            raise ValueError('compile_sdk must be auto or a numeric Android API level')
        return requested
    levels = set()
    for name in ('app/build.gradle', 'app/build.gradle.kts', 'build.gradle', 'build.gradle.kts', 'gradle/libs.versions.toml', 'gradle.properties'):
        f = root / name
        if f.is_file():
            for line in f.read_text(encoding='utf-8').splitlines():
                if line.lstrip().startswith(('//', '#')):
                    continue
                m = re.search(r'\b(?:compileSdk(?:Version)?|compile[-_.]sdk)\s*(?:=\s*|\(\s*|\s+)[\"\']?([1-9][0-9]{0,2})\b', line, re.I)
                if m:
                    levels.add(m.group(1))
    if len(levels) != 1:
        raise ValueError(f'Cannot determine unique numeric compileSdk: {sorted(levels)}. Set compile_sdk manually in Run workflow.')
    return levels.pop()


def inspect(root, requested):
    print('compileSdk:', sdk(root, requested))
    for p in ('gradlew', 'gradle/wrapper/gradle-wrapper.properties', 'app/build.gradle', 'app/build.gradle.kts', '.gitmodules'):
        print(p, 'present' if (root / p).is_file() else 'absent')
    for pattern in ('*.so', '*.aar', 'mimir.kt', 'Cargo.toml'):
        matches = sorted(p.relative_to(root) for p in root.rglob(pattern) if '.git' not in p.parts and 'build' not in p.relative_to(root).parts)
        print(f'{pattern}: {len(matches)}')
        for p in matches[:80]:
            print(' ', p)


def verify(root):
    apks = sorted((root / 'app/build/outputs/apk/debug').rglob('*.apk'))
    if not apks:
        raise ValueError('No debug APK found')
    supported = set()
    for apk in apks:
        with zipfile.ZipFile(apk) as z:
            if z.testzip() is not None:
                raise ValueError(f'Corrupt APK: {apk}')
            names = set(z.namelist())
            if 'AndroidManifest.xml' not in names or 'classes.dex' not in names:
                raise ValueError(f'Not a complete application APK: {apk}')
            abis = {n.split('/')[1] for n in names if re.fullmatch(r'lib/[^/]+/libmimir\.so', n) and z.getinfo(n).file_size > 0}
            if not abis:
                raise ValueError(f'Mimir Rust library missing in {apk}; inspect upstream native build instructions')
            supported.update(abis)
            print(f'{apk.name}: libmimir.so for {", ".join(sorted(abis))}')
    required = {'arm64-v8a', 'armeabi-v7a', 'x86', 'x86_64'}
    if not required.issubset(supported):
        raise ValueError(f'Missing native ABIs: {sorted(required - supported)}')
    print('APK structure check passed; runtime behavior not tested.')


def main():
    p = argparse.ArgumentParser()
    p.add_argument('command', choices=['sdk', 'inspect', 'verify'])
    p.add_argument('--root', type=Path, default=Path('.'))
    p.add_argument('--sdk', default='auto')
    a = p.parse_args()
    try:
        if a.command == 'sdk':
            print(sdk(a.root, a.sdk))
        elif a.command == 'inspect':
            inspect(a.root, a.sdk)
        else:
            verify(a.root)
    except (ValueError, OSError, zipfile.BadZipFile) as e:
        print(f'ERROR: {e}', file=sys.stderr)
        return 1
    return 0


if __name__ == '__main__':
    sys.exit(main())
