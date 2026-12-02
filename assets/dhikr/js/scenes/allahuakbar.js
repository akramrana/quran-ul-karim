// Allahu Akbar — Majesty of creation. Compatible with the v2 engine.
scenes.allahuakbar = (() => {
    const rng = random(5701);
    let pulses = [];
    const trees = Array.from({length: 230}, () => [rng(), rng(), rng()]).sort((a,b)=>a[1]-b[1]);
    const clouds = Array.from({length: 8},()=>[rng()*480-40, 20+rng()*100, 28+rng()*48]);
    const peaks = [
        [[-40,192],[15,145],[44,162],[91,87],[119,118],[150,100],[186,158],[225,95],[248,124],[285,67],[315,114],[347,92],[390,154],[440,125]],
        [[-40,220],[12,171],[52,190],[105,105],[132,146],[161,128],[205,217],[248,181],[298,116],[326,157],[363,137],[440,208]],
        [[-40,258],[15,204],[50,224],[82,173],[117,206],[151,255],[194,282],[237,258],[286,191],[319,218],[362,177],[440,235]]
    ];
    function poly(pts,fill){c.beginPath();c.moveTo(...pts[0]);pts.slice(1).forEach(a=>c.lineTo(...a));c.closePath();c.fillStyle=fill;c.fill();}
    function grad(x,y,xx,yy,a,b){const g=c.createLinearGradient(x,y,xx,yy);g.addColorStop(0,a);g.addColorStop(1,b);return g;}
    function glow(x,y,r,alpha){const g=c.createRadialGradient(x,y,0,x,y,r);g.addColorStop(0,`rgba(255,239,180,${alpha})`);g.addColorStop(.25,`rgba(255,216,132,${alpha*.45})`);g.addColorStop(1,'rgba(255,216,132,0)');c.fillStyle=g;c.fillRect(x-r,y-r,r*2,r*2);}
    function hill(points,fill){c.beginPath();c.moveTo(...points[0]);for(let i=1;i<points.length;i+=2)c.quadraticCurveTo(...points[i],...points[i+1]);c.lineTo(440,480);c.lineTo(-40,480);c.closePath();c.fillStyle=fill;c.fill();}
    function pine(x,y,h,lit){line([[x,y],[x,y-h*.8]],'#594b39',Math.max(.5,h*.07));for(let j=0;j<4;j++){let yy=y-h+j*h*.19,w=h*(.13+j*.065);poly([[x,yy],[x-w,yy+h*.43],[x,yy+h*.35],[x+w,yy+h*.43]],lit? '#326b50':'#194b43');poly([[x,yy],[x,yy+h*.35],[x+w,yy+h*.43]],lit?'#51845a':'#286154');}}
    function riverX(y){let u=clamp((y-255)/185);return 201+Math.sin(u*7.3)*34*u+u*12;}
    function riverWidth(y){return 2+Math.pow(clamp((y-255)/185),1.65)*64;}
    return {
        reset(){pulses=[];},
        onTap(){pulses.push(0);if(pulses.length>12)pulses.shift();},
        render(p,t,dt){
            const light=ease(p), green=ease((p-.22)/.55), water=ease((p-.48)/.4);
            gradient(color([19,36,65],[48,125,185],light),color([87,112,143],[222,237,224],light));
            glow(112,100,155,.18+light*.75);
            ellipse(112,100,19,19,color([171,184,203],[255,239,180],light));
            // A modest pullback, with overscan to keep the frame covered.
            c.save();let zoom=1.15-.15*light;c.translate(200,240);c.scale(zoom,zoom);c.translate(-200,-240);
            for(const [x,y,w] of clouds){let xx=((x+t*3+520)%520)-60;c.globalAlpha=.32+.35*light;for(let j=0;j<5;j++){let cx=xx+(j-2)*w*.25,cy=y+Math.sin(j*2)*5;let g=c.createRadialGradient(cx,cy,0,cx,cy,w*.42);g.addColorStop(0,'rgba(255,255,250,.85)');g.addColorStop(1,'rgba(255,255,250,0)');c.save();c.translate(cx,cy);c.scale(1,.38);ellipse(0,0,w*.42,w*.42,g);c.restore();}}c.globalAlpha=1;
            peaks.forEach((pts,k)=>{
                const top=color([57-k*9,79-k*9,110-k*9],[154-k*24,181-k*21,205-k*19],light);
                poly([...pts,[440,480],[-40,480]],grad(0,80,0,360,top,color([38,60,78],[80-k*12,126-k*14,141-k*13],light)));
                for(let i=1;i<pts.length-1;i++){
                    let [x,y]=pts[i];if(y>=pts[i-1][1]||y>=pts[i+1][1])continue;
                    let left=pts[i-1],right=pts[i+1],depth=45+k*10;
                    poly([[x,y],right,[right[0]-8,right[1]+depth],[x-7,y+depth]],color([45,63,89],[105-k*13,137-k*13,161-k*12],light));
                    if(k<2&&y<160){let a=[mix(x,left[0],.66),mix(y,left[1],.66)],b=[mix(x,right[0],.72),mix(y,right[1],.72)];poly([[x,y],b,[x+5,y+31],[x-7,y+22],a],color([142,164,185],[250,249,238],light));poly([[x,y],b,[x+5,y+31]],color([108,137,167],[192,214,229],light));}
                }
                if(k<2){let yy=210+k*35,g=c.createLinearGradient(0,yy-28,0,yy+28);g.addColorStop(0,'rgba(222,239,247,0)');g.addColorStop(.5,`rgba(222,239,247,${.16+light*.22})`);g.addColorStop(1,'rgba(222,239,247,0)');c.fillStyle=g;c.fillRect(-40,yy-28,480,56);}
            });
            hill([[-40,277],[60,214],[128,273],[192,304],[218,272],[330,211],[440,263]],grad(0,240,0,460,color([31,61,68],[101,151,103],green),'#24594e'));
            hill([[-40,323],[50,266],[121,312],[174,340],[205,315],[310,267],[440,302]],grad(0,290,0,460,color([24,53,60],[64,126,79],green),'#164c43'));
            // River widens toward the viewer and follows the valley floor.
            let banks=[];for(let y=255;y<=480;y+=3)banks.push([riverX(y)-riverWidth(y)*water,y]);for(let y=480;y>=255;y-=3)banks.push([riverX(y)+riverWidth(y)*water,y]);
            if(water>.01){c.globalAlpha=water;poly(banks,grad(0,255,0,440,'#c0e9e6','#218eb0'));c.save();c.beginPath();c.moveTo(...banks[0]);banks.slice(1).forEach(a=>c.lineTo(...a));c.closePath();c.clip();for(let i=0;i<65;i++){let y=255+(i*29+t*13)%225,x=riverX(y)+Math.sin(i*19)*riverWidth(y)*water;line([[x,y],[x+3+riverWidth(y)*.18,y]],'rgba(232,255,248,.45)',.7);}c.restore();c.globalAlpha=1;}
            // Stable, perspective-scaled forest on both banks.
            for(const [u,v,a] of trees){let y=277+v*170,x=-20+u*440;if(Math.abs(x-riverX(y))<riverWidth(y)*water+9)continue;if(a>green+.12)continue;let h=(3+v*v*27)*(.65+a*.65);pine(x,y,h,a>.45);}
            // Waterfall on a distant slope, with animated glints.
            if(water>.05){c.globalAlpha=water;line([[296,201],[292,217],[295,232],[286,250]],'#c5e9e9',3);for(let i=0;i<6;i++){let y=204+(i*8+t*23)%44;ellipse(294-(y-204)*.12,y,1,2,'#f1ffff');}c.globalAlpha=1;}
            if(light>.55){c.globalAlpha=ease((light-.55)/.4);for(let i=0;i<7;i++){let x=(i*67+t*(9+i%3)+440)%440-20,y=115+i%3*18+Math.sin(t*.8+i)*5,w=4+Math.sin(t*3+i)*2;line([[x-6,y-w],[x,y],[x+6,y-w]],'#354e60',1.2);}c.globalAlpha=1;}
            c.restore();
            for(let i=0;i<pulses.length;i++){pulses[i]+=dt;glow(112,100,80+pulses[i]*80,Math.max(0,1-pulses[i])*.12);}pulses=pulses.filter(a=>a<1);
        }
    };
})();
