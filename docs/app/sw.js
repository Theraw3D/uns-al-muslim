// Uns Al Muslim — offline cache. Change VERSION whenever app files change.
const VERSION = 'uns-v1.1.2';
const FILES = [
  './', './index.html', './manifest.webmanifest',
  './apple-touch-icon.png', './icon-192.png', './icon-512.png',
  "./fonts/amiri-arabic-400-normal.woff2",
  "./fonts/amiri-arabic-700-normal.woff2",
  "./fonts/aref-ruqaa-arabic-700-normal.woff2",
  "./fonts/ibm-plex-sans-arabic-arabic-400-normal.woff2",
  "./fonts/ibm-plex-sans-arabic-arabic-500-normal.woff2",
  "./fonts/ibm-plex-sans-arabic-arabic-600-normal.woff2",
  "./fonts/ibm-plex-sans-arabic-arabic-700-normal.woff2",
  "./fonts/ibm-plex-sans-arabic-latin-400-normal.woff2",
  "./fonts/ibm-plex-sans-arabic-latin-500-normal.woff2",
  "./fonts/ibm-plex-sans-arabic-latin-600-normal.woff2",
  "./fonts/ibm-plex-sans-arabic-latin-700-normal.woff2"
];
self.addEventListener('install', e => {
  e.waitUntil(caches.open(VERSION).then(c => c.addAll(FILES)).then(() => self.skipWaiting()));
});
self.addEventListener('activate', e => {
  e.waitUntil(caches.keys().then(keys => Promise.all(keys.filter(k => k !== VERSION).map(k => caches.delete(k)))).then(() => self.clients.claim()));
});
self.addEventListener('fetch', e => {
  if (e.request.method !== 'GET') return;
  e.respondWith(
    caches.match(e.request, { ignoreSearch: true }).then(hit => hit || fetch(e.request).then(res => {
      const copy = res.clone();
      if (res.ok && new URL(e.request.url).origin === location.origin) caches.open(VERSION).then(c => c.put(e.request, copy));
      return res;
    }).catch(() => caches.match('./index.html')))
  );
});
