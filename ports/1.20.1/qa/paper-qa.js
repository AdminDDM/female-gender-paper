const mc=require('minecraft-protocol'), assert=require('node:assert/strict'), fs=require('fs'), path=require('path'), cp=require('child_process');
const wait=ms=>new Promise(r=>setTimeout(r,ms));
const PIN='wildfire_gender:send_gender_info',POUT='wildfire_gender:sync',REQ='patpat_fgm_support:request_v1',OPT='patpat_fgm_support:opt_v1',EFF='patpat_fgm_support:effect_v1',RED='patpat_fgm_support:reduced_v1';
let server, actors=[];
async function until(fn, desc, timeout=10000){let t=Date.now();while(!fn()){if(Date.now()-t>timeout)throw Error('timeout '+desc);await wait(50)}}
async function start(n){
  server=cp.spawn(path.resolve('jdk/bin/java'),['-Xms512M','-Xmx1G','-jar','../paper.jar','nogui'],{cwd:'qa-server',stdio:['pipe','pipe','pipe']});
  let log='', dest=fs.createWriteStream('qa-server-'+n+'.log');
  for(const s of [server.stdout,server.stderr])s.on('data',d=>{log+=d;dest.write(d)});
  await until(()=>log.includes('Done ('),'Paper boot',90000);console.log('PASS Paper boot '+n);
}
async function stop(){if(!server)return;let p=server;server=null;const done=new Promise(r=>p.once('exit',r));p.stdin.write('stop\n');await done;console.log('PASS clean stop')}
function cmd(s){server.stdin.write(s+'\n')}
function client(name,mod=true){
  return new Promise((resolve,reject)=>{
    const c=mc.createClient({host:'127.0.0.1',port:25570,username:name,version:'1.20.1',auth:'offline',disableChatSigning:true});
    const a={c,name,packets:[],id:null,pos:null};actors.push(a);
    c.on('error',e=>{console.error(name,e.message);reject(e)});
    c.on('kick_disconnect',p=>console.error(name,'kick',p));
    c.on('custom_payload',p=>{a.packets.push(p); if(p.channel==='minecraft:register')console.log(name,'register',p.data.toString())});
    c.on('login',p=>{a.id=p.entityId;c.write('settings',{locale:'en_us',viewDistance:3,chatFlags:0,chatColors:true,skinParts:127,mainHand:1,enableTextFiltering:false,enableServerListing:true});});
    c.on('position',p=>{a.pos=p;c.write('teleport_confirm',{teleportId:p.teleportId});c.write('position_look',{x:p.x,y:p.y,z:p.z,yaw:p.yaw,pitch:p.pitch,onGround:true})});
    (async()=>{await until(()=>a.pos&&a.id!==null,name+' login',12000);if(mod)c.write('custom_payload',{channel:'minecraft:register',data:Buffer.from([POUT,EFF,RED].join('\0'))});await wait(600);resolve(a)})().catch(reject)
  });
}
function tx(a,channel,data){a.c.write('custom_payload',{channel,data})}
function profile(a,gender=0,bust=.6,uuid=a.c.uuid){
  let b=Buffer.alloc(49);Buffer.from(uuid.replaceAll('-',''),'hex').copy(b);b.writeUInt8(gender,16);b.writeFloatBE(bust,17);b[21]=1;b[22]=0;b[23]=1;b.writeFloatBE(.34,24);b.writeFloatBE(.95,28);b.writeFloatBE(0,32);b.writeFloatBE(0,36);b.writeFloatBE(0,40);b[44]=1;b.writeFloatBE(.05,45);return b;
}
function req(id,side){let b=Buffer.alloc(5);b.writeInt32BE(id);b[4]=side;return b;}
function get(a,ch){return a.packets.filter(p=>p.channel===ch)}
function reset(){for(let a of actors)a.packets=[];}
async function expect(a,ch,b,what){await until(()=>get(a,ch).some(x=>Buffer.from(x.data).equals(b)),what,4000);console.log('PASS '+what)}
async function none(a,ch,what){await wait(500);assert.equal(get(a,ch).length,0,what);console.log('PASS '+what)}
async function near(a,b){cmd('tp '+a.name+' 0 -60 0');cmd('tp '+b.name+' 0 -60 2');await wait(800)}
async function disconnect(a){a.c.end('QA');await wait(500)}
async function main(){
  await start(1);const a=await client('QAActor'),b=await client('QATarget'),v=await client('QAVanilla',false);
  assert(get(a,'minecraft:register').some(p=>p.data.includes(PIN)&&p.data.includes(REQ)));console.log('PASS Paper advertises FGM and PatPatFGM channels');
  await near(a,b);reset();
  let body=profile(b);tx(b,PIN,body);await expect(a,POUT,body,'FGM exact 49-byte profile sync');await none(v,POUT,'vanilla receives no FGM profile');
  reset();tx(a,PIN,profile(a,0,.7,b.c.uuid));await none(b,POUT,'spoofed UUID rejected');
  reset();let bad=profile(b);bad.writeFloatBE(NaN,17);tx(b,PIN,bad);tx(b,PIN,Buffer.alloc(48));await none(a,POUT,'malformed profiles rejected');
  for(let side of [0,1]){reset();tx(a,REQ,req(b.id,side));await expect(a,EFF,req(b.id,side),'actor side '+side);await expect(b,EFF,req(b.id,side),'recipient side '+side);await none(v,EFF,'vanilla receives no effect');}
  reset();tx(b,OPT,Buffer.from([0]));await wait(200);tx(a,REQ,req(b.id,1));await expect(a,RED,req(b.id,1).subarray(0,4),'opt-out returns reduced');await none(b,EFF,'blocked recipient receives no targeted effect');
  await disconnect(b);let b2=await client('QATarget');await near(a,b2);reset();tx(a,REQ,req(b2.id,0));await expect(a,RED,req(b2.id,0).subarray(0,4),'opt-out survives reconnect');
  tx(b2,OPT,Buffer.from([1]));await wait(300);reset();tx(a,REQ,req(b2.id,1));await expect(b2,EFF,req(b2.id,1),'reenable without reconnect');await wait(300);
  reset();tx(b2,PIN,profile(b2,1));await expect(a,POUT,profile(b2,1),'male profile sync');reset();tx(a,REQ,req(b2.id,1));await none(a,EFF,'male target rejected');
  reset();tx(b2,PIN,profile(b2,2));await expect(a,POUT,profile(b2,2),'other profile sync');reset();tx(a,REQ,req(b2.id,1));await expect(b2,EFF,req(b2.id,1),'other target supported');
  reset();tx(b2,PIN,profile(b2,0));await expect(a,POUT,profile(b2,0),'female profile restored');reset();tx(a,REQ,req(b2.id,2));await none(a,EFF,'invalid side rejected');
  reset();tx(v,REQ,req(b2.id,0));await none(b2,EFF,'unregistered sender rejected');
  cmd('tp QATarget 0 -60 15');await wait(700);reset();tx(a,REQ,req(b2.id,0));await none(a,EFF,'range exceeded rejected');
  await near(a,b2);cmd('setblock 0 -59 1 minecraft:stone');cmd('setblock 0 -58 1 minecraft:stone');await wait(500);reset();tx(a,REQ,req(b2.id,0));await none(a,EFF,'blocked line of sight rejected');cmd('setblock 0 -59 1 minecraft:air');cmd('setblock 0 -58 1 minecraft:air');
  tx(b2,OPT,Buffer.from([0]));await wait(300);
  const saved=path.join('qa-server/plugins/FemaleGenderPaper/profiles',b2.c.uuid+'.bin');await until(()=>fs.existsSync(saved),'profile file');assert.deepEqual(fs.readFileSync(saved),profile(b2).subarray(16));console.log('PASS profile saved byte-for-byte');
  tx(b2,PIN,profile(b2,0,.7));tx(b2,PIN,profile(b2,0,.8));await wait(80);
  await disconnect(b2);await until(()=>fs.readFileSync(saved).equals(profile(b2,0,.8).subarray(16)),'final rapid profile persisted');console.log('PASS final rapid profile persisted on quit');
  await Promise.all([a,v].map(disconnect));await stop();actors=[];
  await start(2);let a3=await client('QAActor'),b3=await client('QATarget');await expect(a3,POUT,profile(b3,0,.8),'profile restored after restart');await near(a3,b3);reset();tx(a3,REQ,req(b3.id,0));await expect(a3,RED,req(b3.id,0).subarray(0,4),'opt-out persists after restart');await Promise.all([a3,b3].map(disconnect));await stop();console.log('ALL CHECKS PASSED');
}
main().catch(async e=>{console.error(e);for(let a of actors)a.c.end();await stop();process.exitCode=1;});
