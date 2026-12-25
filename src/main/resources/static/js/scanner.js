const csrf=document.querySelector('meta[name=_csrf]').content,hdr=document.querySelector('meta[name=_csrf_header]').content;
let busy=false,count=0,last='',lastT=0,timer=null,scanner=null;
const $=id=>document.getElementById(id);
async function post(u,b){const r=await fetch(u,{method:'POST',headers:{'Content-Type':'application/json',[hdr]:csrf},body:JSON.stringify(b)});return r.json();}
function fermer(){clearTimeout(timer);$('res').hidden=true;busy=false;}
function afficher(v){
  $('res').className='resultat '+(v.accepte?'ok':'ko');$('ic').textContent=v.accepte?'✓':'✕';
  $('lib').textContent=v.accepte?'Accès autorisé':'Accès refusé';
  $('l1').textContent=v.accepte?v.prenom:v.motif;$('l2').textContent=v.accepte?v.creneau:'';
  $('res').hidden=false;if(v.accepte){count++;$('cpt').textContent=count;}
  timer=setTimeout(fermer,v.accepte?2000:4000);   // vert 2 s, rouge 4 s (EF-13)
}
$('suiv').onclick=fermer;
function onScan(txt){const n=Date.now();
  if(txt===last&&n-lastT<3000){lastT=n;return;}  // même code encore visible : ignoré
  if(busy)return;last=txt;lastT=n;busy=true;
  post('/api/controle/scan',{contenu:txt}).then(afficher).catch(()=>{busy=false;});}
function demarrer(){scanner=new Html5Qrcode('lecteur');
  scanner.start({facingMode:'environment'},{fps:10,qrbox:240},onScan).catch(()=>{$('cam').hidden=false;});}
function onglet(n){$('p1').hidden=n!==1;$('p2').hidden=n!==2;$('t1').classList.toggle('on',n===1);$('t2').classList.toggle('on',n===2);}
$('t1').onclick=()=>onglet(1);$('t2').onclick=()=>onglet(2);
$('chercher').onclick=async()=>{const r=await fetch('/api/controle/recherche?matricule='+encodeURIComponent($('mat').value));
  if(!r.ok){$('fiche').hidden=false;$('fp').textContent='Aucune réservation aujourd’hui';$('fc').textContent='';$('fs').textContent='';$('valider').hidden=true;return;}
  const f=await r.json();$('fp').textContent=f.prenom;$('fc').textContent=f.creneau;$('fs').textContent=f.statut;$('valider').hidden=false;$('fiche').hidden=false;};
$('valider').onclick=()=>{busy=true;post('/api/controle/matricule',{matricule:$('mat').value}).then(afficher);};
demarrer();
