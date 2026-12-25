// Ticket hors ligne (EF-10) : réseau d'abord, repli sur la dernière page /ticket mise en cache.
const C='smartfile-v1';
self.addEventListener('fetch',e=>{
  const u=new URL(e.request.url);
  if(e.request.method!=='GET'||!['/ticket','/css/app.css'].includes(u.pathname))return;
  e.respondWith(fetch(e.request).then(r=>{const c=r.clone();caches.open(C).then(x=>x.put(e.request,c));return r;}).catch(()=>caches.match(e.request)));
});
