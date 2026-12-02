// Cosmic Creation — compatible with the shared 400 x 440 engine.
scenes.alhamdulillah = (() => {
    const rng = random(612);
    const stars = Array.from({length: 1050}, () => [rng()*W,rng()*H,rng(),rng()*TAU]);
    let sparks = [], nebula;
    function glow(ctx,x,y,r,col){
        const g=ctx.createRadialGradient(x,y,0,x,y,r);
        g.addColorStop(0,col);g.addColorStop(1,'transparent');
        ctx.fillStyle=g;ctx.fillRect(x-r,y-r,r*2,r*2);
    }
    // Generate a textured diagonal nebula once, not on every frame.
    function texture(){
        const a=document.createElement('canvas');a.width=800;a.height=880;
        const g=a.getContext('2d');g.scale(2,2);
        const r=random(199);g.globalCompositeOperation='screen';
        for(let i=0;i<950;i++){
            const x=r()*480-40, center=75+x*.57+Math.sin(x*.025)*24;
            const y=center+(r()+r()+r()-1.5)*115;
            const radius=8+r()*48;
            const colors=['rgba(115,30,235,.055)','rgba(244,34,161,.055)','rgba(28,88,255,.06)','rgba(255,125,70,.035)'];
            glow(g,x,y,radius,colors[i%4]);
        }
        for(let i=0;i<360;i++){
            const x=r()*440-20,y=75+x*.57+Math.sin(x*.025)*24+(r()-.5)*25;
            glow(g,x,y,3+r()*17,'rgba(255,125,196,.075)');
        }
        g.globalCompositeOperation='source-over';
        for(let i=0;i<170;i++){
            const x=r()*440-20,y=84+x*.57+Math.sin(x*.025)*24+(r()-.5)*15;
            glow(g,x,y,3+r()*9,'rgba(15,5,45,.10)');
        }
        return a;
    }
    function star(x,y,r,alpha){
        c.globalAlpha=alpha;ellipse(x,y,r,r,'#fff4ff');
        if(r>1.4){glow(c,x,y,r*7,'rgba(255,170,239,.35)');line([[x-r*4,y],[x+r*4,y]],'#ffdaef',.55);line([[x,y-r*4],[x,y+r*4]],'#fff0ff',.55)}
        c.globalAlpha=1;
    }
    function galaxy(x,y,s,t){
        c.save();c.translate(x,y);c.rotate(.4);c.scale(s,s*.48);
        glow(c,0,0,45,'rgba(255,95,204,.5)');
        for(let arm=0;arm<3;arm++)for(let i=0;i<90;i++){
            const r=2+i*.48,a=arm*TAU/3+i*.065+t*.08;
            ellipse(Math.cos(a)*r,Math.sin(a)*r,.7,.7,i%3?'#e88ad0':'#fff2cf');
        }
        glow(c,0,0,13,'#fff5c5');c.restore();
    }
    function rings(x,y,r,front){
        c.save();c.translate(x,y);c.rotate(.34);
        for(let i=0;i<19;i++){
            const k=1.45+i*.065;
            c.beginPath();c.ellipse(0,0,r*k,r*k*.29,0,front?0:Math.PI,front?Math.PI:TAU);
            c.strokeStyle=i%5===0?'rgba(255,191,214,.75)':i%3===0?'rgba(112,83,193,.65)':'rgba(238,101,166,.55)';
            c.lineWidth=r*.047;c.stroke();
        }c.restore();
    }
    function planet(x,y,r,ring){
        if(r<.5)return;
        if(ring)rings(x,y,r,false);
        glow(c,x,y,r*1.24,'rgba(112,147,255,.32)');
        const g=c.createRadialGradient(x-r*.62,y-r*.78,0,x+r*.18,y+r*.2,r*1.22);
        g.addColorStop(0,'#c7d9ff');g.addColorStop(.23,'#6676b1');g.addColorStop(.48,'#252749');g.addColorStop(.76,'#0b1026');g.addColorStop(1,'#030715');
        ellipse(x,y,r,r,g);
        c.save();c.beginPath();c.arc(x,y,r,0,TAU);c.clip();
        const rim=c.createLinearGradient(x-r,y-r,x+r,y+r);rim.addColorStop(0,'#e6e7ff');rim.addColorStop(.4,'#b3a0e9');rim.addColorStop(.75,'transparent');rim.addColorStop(1,'#4e83bc');
        c.strokeStyle=rim;c.lineWidth=2;c.beginPath();c.arc(x,y,r-.7,0,TAU);c.stroke();c.restore();
        if(ring)rings(x,y,r,true);
    }
    return {
        reset(){sparks=[]},
        onTap(){sparks.push({x:40+rng()*320,y:35+rng()*350,age:0});if(sparks.length>24)sparks.shift()},
        render(p,t,dt){
            if(!nebula)nebula=texture();
            gradient('#070b24','#08091c');
            c.save();c.globalAlpha=ease((p-.08)/.62);c.drawImage(nebula,0,0,W,H);c.restore();
            for(const [x,y,k,phase] of stars){
                const a=(.2+.8*ease((p-k*.65)/.3))*(.7+.3*Math.sin(t*1.6+phase));
                star(x,y,.25+k*k*1.15,a);
            }
            c.save();c.globalAlpha=ease((p-.45)/.4);galaxy(340,300,.72,t);galaxy(155,30,.34,t);c.restore();
            c.save();c.globalAlpha=ease((p-.27)/.32);planet(315+Math.sin(t*.14)*3,142,24,false);c.restore();
            c.save();c.globalAlpha=ease((p-.35)/.38);planet(201,252+Math.sin(t*.12)*3,64,true);c.restore();
            for(const s of sparks){s.age+=dt;star(s.x,s.y,2.2+Math.sin(s.age*5),clamp(1-s.age/1.5));}
            sparks=sparks.filter(s=>s.age<1.5);
        }
    };
})();
