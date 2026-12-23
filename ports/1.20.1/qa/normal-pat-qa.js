const mc=require('minecraft-protocol'), assert=require('node:assert/strict'), fs=require('fs'), path=require('path'), cp=require('child_process');
const wait=ms=>new Promise(r=>setTimeout(r,ms));
const PIN='wildfire_gender:send_gender_info',POUT='wildfire_gender:sync',REQ='patpat_fgm_support:request_v1',OPT='patpat_fgm_support:opt_v1',EFF='patpat_fgm_support:effect_v1',RED='patpat_fgm_support:reduced_v1';
let server, actors=[];
async function until(fn, desc, timeout=10000){let t=Date.now();while(!fn()){if(Date.now()-t>timeout)throw Error('timeout '+desc);await wait(50)}}
async function start(n){
  server=cp.spawn(path.resolve('jdk/bin/java'),['-Xms512M','-Xmx1G','-jar','../paper.jar','nogui'],{cwd:'normal-server',stdio:['pipe','pipe','pipe']});
  let log='', dest=fs.createWriteStream('normal-server-'+n+'.log');
  for(const s of [server.stdout,server.stderr])s.on('data',d=>{log+=d;dest.write(d)});
  await until(()=>log.includes('Done ('),'Paper boot',90000);console.log('PASS Paper boot '+n);
}
async function stop(){if(!server)return;let p=server;server=null;const done=new Promise(r=>p.once('exit',r));p.stdin.write('stop\n');await done;console.log('PASS clean stop')}
function cmd(s){server.stdin.write(s+'\n')}
function client(name,mod=true){
  return new Promise((resolve,reject)=>{
    const c=mc.createClient({host:'127.0.0.1',port:25572,username:name,version:'1.20.1',auth:'offline',disableChatSigning:true});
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
function vint(n){let out=[];do{let b=n&127;n>>>=7;if(n)b|=128;out.push(b)}while(n);return Buffer.from(out)}
async function main(){
  await start(3);const a=await client('QANormalActor'),b=await client('QANormalTarget'),v=await client('QANormalViewer',false);
  const N='patpat:pat_entity_s2c_packet_v2', H='patpat:hello_patpat_player_s2c_packet';
  for(let p of [a,b]){tx(p,'minecraft:register',Buffer.from([N,H,'patpat:pat_entity_s2c_packet'].join('\0')));tx(p,'patpat:hello_patpat_server_c2s_packet',Buffer.from([1,3,1]));}
  await near(a,b); await wait(300);reset();
  tx(a,'patpat:pat_entity_c2s_packet_v2',vint(b.id));
  // Original V2 response is two VarInts, target followed by actor.
  await expect(b,N,Buffer.concat([vint(b.id),vint(a.id)]),'normal PatPat packet reaches recipient with both plugins installed');
  await none(b,EFF,'normal PatPat does not trigger targeted effect');
  await none(v,N,'vanilla receives no normal PatPat packet');
  await Promise.all([a,b,v].map(disconnect));await stop();console.log('ALL CHECKS PASSED');
}
main().catch(async e=>{console.error(e);for(let a of actors)a.c.end();await stop();process.exitCode=1;});
