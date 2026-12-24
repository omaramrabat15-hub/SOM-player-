// Som Player intro: logo animation + music. Tap or press any key to skip.
(()=>{
const END=5.6,LEN=6.5,W=860,H=420;
// audio time -> animation time: the logo hits with the drum at 1.1 s
const warp=a=>a<1.1?a*1.5/1.1:1.5+(a-1.1)*(END-1.5)/(LEN-1.1);
const box=document.createElement('div');box.id='intro';box.style.cssText='position:fixed;inset:0;z-index:99;background:#000';
const cv=document.createElement('canvas');cv.style.cssText='width:100%;height:100%;display:block';box.append(cv);document.body.append(box);
const x=cv.getContext('2d'),img=new Image(),snd=new Audio('intro.mp3');
const cl=v=>Math.max(0,Math.min(1,v)),out=v=>1-Math.pow(1-cl(v),3),io=v=>(v=cl(v),v*v*(3-2*v)),rnd=i=>{const n=Math.sin(i*91.7)*43758.5;return n-Math.floor(n)};
const SPLIT=190,EW=SPLIT,TW=504-SPLIT,LH=174;
const tmp=document.createElement('canvas');tmp.width=504;tmp.height=LH;const tx=tmp.getContext('2d');
function logo(t){tx.clearRect(0,0,504,LH);
 const hit=out((t-.35)/1.15),slide=io((t-1.85)/.6),ex=(252-EW/2)*(1-slide);
 const r=out((t-2.4)/.65);
 if(r>0){tx.save();tx.beginPath();tx.rect(SPLIT,0,TW*r,LH);tx.clip();tx.drawImage(img,SPLIT,0,TW,LH,SPLIT-30*(1-r),0,TW,LH);tx.restore()}
 tx.drawImage(img,0,0,EW,LH,ex,0,EW,LH);
 const sh=(t-2.9)/.75;
 if(sh>0&&sh<1){const a=-150+800*sh,g=tx.createLinearGradient(a,0,a+110,50);g.addColorStop(0,'#fff0');g.addColorStop(.5,'#fffe');g.addColorStop(1,'#fff0');
  tx.globalCompositeOperation='source-atop';tx.fillStyle=g;tx.fillRect(0,0,504,LH);tx.globalCompositeOperation='source-over'}
 return hit}
function draw(t){
 const d=Math.min(devicePixelRatio||1,2),w=innerWidth,h=innerHeight;
 if(cv.width!=Math.round(w*d)||cv.height!=Math.round(h*d)){cv.width=Math.round(w*d);cv.height=Math.round(h*d)}
 x.setTransform(d,0,0,d,0,0);x.fillStyle='#000';x.fillRect(0,0,w,h);
 const rot=h>w,k=Math.min((rot?h:w)/W,(rot?w:h)/H);x.translate(w/2,h/2);if(rot)x.rotate(Math.PI/2);x.scale(k,k);
 const bg=x.createRadialGradient(0,0,0,0,0,520);const glow=io((t-1.3)/.5);
 bg.addColorStop(0,'rgba(18,40,78,'+glow+')');bg.addColorStop(1,'rgba(3,6,14,'+glow+')');x.fillStyle=bg;x.fillRect(-1200,-800,2400,1600);
 x.globalCompositeOperation='lighter';x.lineCap='round';
 // light streaks rushing to the centre
 if(t<1.55)for(let i=0;i<70;i++){const a=rnd(i)*6.283,p=(t*(.6+rnd(i+1))+rnd(i+2))%1,r=620*(1-p)+40,len=30+170*p*cl(t);
  x.strokeStyle=i%3?'rgba(232,35,63,':'rgba(29,227,255,';x.strokeStyle+=(p*cl(t*1.5))+')';x.lineWidth=1+2.5*rnd(i+3);
  x.beginPath();x.moveTo(Math.cos(a)*r,Math.sin(a)*r);x.lineTo(Math.cos(a)*(r+len),Math.sin(a)*(r+len));x.stroke()}
 // impact: shock rings and sparks
 const b=t-1.5;
 if(b>0&&b<1.4){[[0,'232,35,63'],[.12,'29,227,255']].forEach(([o,c])=>{const p=cl((b-o)/1.1);if(p>0){x.strokeStyle='rgba('+c+','+(1-p)+')';x.lineWidth=14*(1-p)+1;x.beginPath();x.arc(0,-25,40+520*out(p),0,6.283);x.stroke()}});
  for(let i=0;i<90;i++){const a=rnd(i+9)*6.283,r=60+out(b/1.3)*(120+360*rnd(i+11));x.fillStyle='rgba('+(i%3?'255,90,105':'120,235,255')+','+cl(1-b/1.3)+')';x.beginPath();x.arc(Math.cos(a)*r,Math.sin(a)*r-25,1+2.4*rnd(i+13),0,6.283);x.fill()}}
 // red beam under the logo
 const u=out((t-2.35)/.7);
 if(u>0){const g=x.createLinearGradient(-260,0,260,0);g.addColorStop(0,'#e8233f00');g.addColorStop(.5,'#ff3551');g.addColorStop(1,'#e8233f00');x.fillStyle=g;x.fillRect(-260*u,65,520*u,3)}
 x.globalCompositeOperation='source-over';
 if(t>.35){const hit=logo(t),beat=t>3.55?.06*Math.exp(-(t-3.55)*5):0;
  const s=(t<1.5?.15+1.05*Math.pow(cl((t-.35)/1.15),3):1.2-.14*out(b/.45))+beat+.012*cl((t-2)/3);
  x.save();x.translate(0,-25);x.scale(s,s);x.globalAlpha=cl((t-.35)/.5);
  x.shadowColor=t<1.9?'#e8233f':'#8fdcff';x.shadowBlur=(18+50*Math.exp(-Math.abs(b)*4))*hit*k*d;x.drawImage(tmp,-252,-87);x.restore()}
 // flash
 const fl=Math.max(b>=0?.7*Math.exp(-b*11)*.6:0,t>3.55?.35*Math.exp(-(t-3.55)*8):0);
 if(fl>.01){x.fillStyle='rgba(255,235,240,'+fl+')';x.fillRect(-1200,-800,2400,1600)}
 box.style.opacity=1-cl((t-(END-.45))/.45);
}
if(window.INTRO_PREVIEW){img.onload=()=>window.introDraw=a=>draw(warp(a));img.src=MARK;return}
let done=false,t0=null,raf=0;
function end(){if(done)return;done=true;cancelAnimationFrame(raf);snd.pause();box.remove();removeEventListener('keydown',key,true);document.removeEventListener('visibilitychange',hide)}
const key=e=>{e.preventDefault();e.stopImmediatePropagation();end()},hide=()=>{if(document.hidden)end()};
addEventListener('keydown',key,true);document.addEventListener('visibilitychange',hide);
box.onclick=end;window.endIntro=()=>done?false:(end(),true);
function loop(now){if(done)return;const t=(now-t0)/1000;if(t>=LEN)return end();draw(warp(t));raf=requestAnimationFrame(loop)}
function go(){if(done||t0!==null)return;t0=performance.now();raf=requestAnimationFrame(loop)}
img.onerror=end;
img.onload=()=>{snd.addEventListener('playing',go,{once:true});const p=snd.play();if(p)p.catch(go);setTimeout(go,600)};
img.src=MARK;
})();
