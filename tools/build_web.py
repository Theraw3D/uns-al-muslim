"""Builds the iPhone/web app (docs/app) from the Android app's page (app/src/main/assets/www).
Run from the repository root:  python3 tools/build_web.py  <version>"""
import os, re, shutil, sys
ver = sys.argv[1] if len(sys.argv) > 1 else '1.1.0'
src = 'app/src/main/assets/www'; dst = 'docs/app'
os.makedirs(dst + '/fonts', exist_ok=True)
for f in os.listdir(src + '/fonts'):
    shutil.copy(f'{src}/fonts/{f}', f'{dst}/fonts/{f}')
s = open(f'{src}/index.html', encoding='utf-8').read()
s = s.replace('<title>أنس المسلم</title>', '''<title>أنس المسلم</title>
<link rel="manifest" href="manifest.webmanifest">
<link rel="apple-touch-icon" href="apple-touch-icon.png">
<link rel="icon" href="icon-192.png">
<meta name="theme-color" content="#171612">
<meta name="apple-mobile-web-app-capable" content="yes">
<meta name="mobile-web-app-capable" content="yes">
<meta name="apple-mobile-web-app-status-bar-style" content="black-translucent">
<meta name="apple-mobile-web-app-title" content="أنس المسلم">''', 1)
s = s.replace('</body>', '<script>if("serviceWorker" in navigator)addEventListener("load",()=>navigator.serviceWorker.register("sw.js").catch(()=>{}));</script>\n</body>', 1)
open(f'{dst}/index.html', 'w', encoding='utf-8').write(s)
fonts = ',\n'.join(f'  "./fonts/{f}"' for f in sorted(os.listdir(dst + '/fonts')))
sw = open(f'{dst}/sw.js', encoding='utf-8').read()
sw = re.sub(r"const VERSION = '[^']*';", f"const VERSION = 'uns-v{ver}';", sw)
sw = re.sub(r"const FILES = \[.*?\];", "const FILES = [\n  './', './index.html', './manifest.webmanifest',\n  './apple-touch-icon.png', './icon-192.png', './icon-512.png',\n" + fonts + "\n];", sw, flags=re.S)
open(f'{dst}/sw.js', 'w', encoding='utf-8').write(sw)
print('built', dst, 'cache', ver)
