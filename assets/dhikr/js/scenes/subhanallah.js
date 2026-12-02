scenes.subhanallah=(()=>{
const r=random(123), stars=Array.from({length:240},()=>[r()*W,r()*H,r(),r()*TAU]), dust=Array.from({length:900},()=>[r(),r(),r(),r()]);let flashes=[];
return {onTap(){flashes.push({x:40+r()*320,y:30+r()*380,age:0});if(flashes.length>25)flashes.shift()},reset(){flashes=[]},render(p,t,dt){
gradient('#080d24',color([20,19,48],[55,28,83],p));
for(let i=0;i<stars.length;i++){const [x,y,s,a]=stars[i];c.globalAlpha=ease((p-i/320+.08)*8)*(.65+.3*Math.sin(t*1.8+a));ellipse(x,y,.4+s*1.4,.4+s*1.4,'#e9e8ff')}c.globalAlpha=1;
let glow=c.createRadialGradient(200,205,0,200,205,170);glow.addColorStop(0,'#e5baff88');glow.addColorStop(.3,'#7857bd55');glow.addColorStop(1,'#7857bd00');c.globalAlpha=ease((p-.15)/.5);c.fillStyle=glow;c.fillRect(0,0,W,H);c.globalAlpha=1;
// Diffuse nebula clouds and luminous spiral arms.
for(let i=0;i<18;i++){let a=i*2.399+t*.012,x=200+Math.cos(a)*110,y=205+Math.sin(a)*95;let g=c.createRadialGradient(x,y,0,x,y,65);g.addColorStop(0,i%2?'#bb66d52b':'#438bdc30');g.addColorStop(1,'#55449900');c.globalAlpha=ease((p-.1)/.6);c.fillStyle=g;c.fillRect(x-65,y-65,130,130)}c.globalAlpha=1;
c.save();c.translate(200,205);c.rotate(-.35);
for(let arm=0;arm<3;arm++){for(let j=0;j<55;j++){let u=j/55,rad=8+u*158,a=u*7+arm*TAU/3+t*.075,x=Math.cos(a)*rad,y=Math.sin(a)*rad*.53,rr=7+u*10;let g=c.createRadialGradient(x,y,0,x,y,rr);g.addColorStop(0,'#c9a5ff25');g.addColorStop(1,'#7766ff00');c.globalAlpha=ease((p-.25-u*.55)/.18);c.fillStyle=g;c.fillRect(x-rr,y-rr,rr*2,rr*2)}}c.globalAlpha=1;for(let i=0;i<dust.length;i++){let [u,v,w,z]=dust[i],rad=8+u*158,a=u*7+Math.floor(v*3)*TAU/3+t*.075+(w-.5)*.8; c.globalAlpha=ease((p-.25-u*.55)/.18)*(.2+z*.65);ellipse(Math.cos(a)*rad,Math.sin(a)*rad*.53,.5+z*1.6,.5+z*1.6,z>.6?'#f5d8ff':'#91b6ff')}c.restore();c.globalAlpha=1;
if(p>.7){c.globalAlpha=ease((p-.7)/.3);let g=c.createRadialGradient(310,69,2,320,80,27);g.addColorStop(0,'#f5dfef');g.addColorStop(.55,'#9d83bf');g.addColorStop(1,'#30294f');ellipse(320,80,24,24,g);c.save();c.translate(320,80);c.rotate(-.35);c.strokeStyle='#d4bde8';c.lineWidth=3;c.beginPath();c.ellipse(0,0,39,9,0,0,TAU);c.stroke();c.restore();c.globalAlpha=1;}
if(p>.45){let q=(t%13)/1.3;if(q<1){let x=30+q*220,y=25+q*90;c.globalAlpha=Math.sin(q*Math.PI)*.8;let g=c.createLinearGradient(x-55,y-23,x,y);g.addColorStop(0,'#ffffff00');g.addColorStop(1,'#e6efff');line([[x-55,y-23],[x,y]],g,1.4);c.globalAlpha=1}}
for(const f of flashes){f.age+=dt;c.globalAlpha=clamp(1-f.age);ellipse(f.x,f.y,2+f.age*8,2+f.age*8,'#fff4d0')}c.globalAlpha=1;flashes=flashes.filter(f=>f.age<1);
}}})();