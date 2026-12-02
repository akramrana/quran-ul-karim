'use strict';
const $=id=>document.getElementById(id), canvas=$('scene'), c=canvas.getContext('2d');
const W=400,H=440,TAU=Math.PI*2;
const clamp=x=>Math.max(0,Math.min(1,x)), ease=x=>{x=clamp(x);return x*x*(3-2*x)}, mix=(a,b,t)=>a+(b-a)*t;
const color=(a,b,t)=>`rgb(${a.map((v,i)=>Math.round(mix(v,b[i],clamp(t)))).join(',')})`;
function resize(){let r=canvas.getBoundingClientRect(),d=Math.min(2,devicePixelRatio||1);canvas.width=Math.round(r.width*d);canvas.height=Math.round(r.height*d);c.setTransform(canvas.width/W,0,0,canvas.height/H,0,0)}window.addEventListener('resize',resize);resize();
function ellipse(x,y,rx,ry,fill){c.fillStyle=fill;c.beginPath();c.ellipse(x,y,Math.max(.01,rx),Math.max(.01,ry),0,0,TAU);c.fill()}
function line(points,stroke,w=1){c.strokeStyle=stroke;c.lineWidth=w;c.lineCap='round';c.beginPath();c.moveTo(...points[0]);points.slice(1).forEach(a=>c.lineTo(...a));c.stroke()}

const scenes={};
function random(seed){return ()=>{seed=(seed*1664525+1013904223)>>>0;return seed/4294967296;};}
function gradient(a,b){const g=c.createLinearGradient(0,0,0,H);g.addColorStop(0,a);g.addColorStop(1,b);c.fillStyle=g;c.fillRect(0,0,W,H);}
