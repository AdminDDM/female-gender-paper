import sys, pathlib, os, subprocess, threading, time, struct, shutil, traceback, json
from network import *
root=ROOT.parent.parent;kind,V,P=sys.argv[1],sys.argv[2],int(sys.argv[3]);D=root/'servers'/f'{kind}-{V}';MOD=V.startswith('26.');VAR=V in ['1.21.10','1.21.11'];UV=V=='1.21.9';LEG=V.startswith('1.20.') or V in ['1.18.2','1.19.2','1.19.4','1.21.1'];OLD=V in ['1.18.2','1.19.2','1.19.4','1.20.1','1.20.2','1.20.4'];FOLIA=kind=='folia'
J25=pathlib.Path(os.environ.get('JAVA25_HOME','/workspace/shared/java25'))/'bin';J17=pathlib.Path(os.environ.get('JAVA17_HOME','/workspace/shared/java17'))/'bin';J21=pathlib.Path(os.environ.get('JAVA21_HOME','/usr/lib/jvm/java-21-openjdk-amd64'))/'bin';JAVA=(J25 if MOD else J17 if OLD else J21)/'java';PIN='female_gender_mod:serverbound/sync' if MOD else 'wildfire_gender:send_gender_info';POUT='female_gender_mod:clientbound/sync' if MOD else 'wildfire_gender:sync';checkcount=0
server=None;hub=None;clients=[];log=[];condition=threading.Condition()
def check(test,label):
 global checkcount
 assert test,label;checkcount+=1;print('PASS',checkcount,label,flush=True)
def wait(pred,label,secs=30):
 end=time.monotonic()+secs
 while not pred():
  if time.monotonic()>end:raise TimeoutError(label)
  if any('QA_FAIL' in l for l in log):raise AssertionError(next(l for l in log if 'QA_FAIL' in l))
  if server and server.poll() is not None:raise RuntimeError('server exited')
  time.sleep(.05)
def start(n):
 global server,hub,log
 log=[];lf=open(D/f'fgm-server-{n}.log','w');server=subprocess.Popen([str(JAVA),'-Xms256m','-Xmx1500m','-XX:ActiveProcessorCount=4','-Dcom.mojang.eula.agree=true','-jar','server.jar','nogui'],cwd=D,stdin=subprocess.PIPE,stdout=subprocess.PIPE,stderr=subprocess.STDOUT,text=True,bufsize=1)
 def reader():
  for line in server.stdout:lf.write(line);lf.flush();log.append(line)
  lf.close()
 threading.Thread(target=reader,daemon=True).start();wait(lambda:any('Done (' in l for l in log),'boot',120);check(any('FGM protocol' in l and ('Folia region scheduling' if FOLIA else 'Paper main-thread scheduling') in l for l in log),'plugin enabled with expected scheduler');hub=OldHub(V,P) if OLD else ModernHub(V,P,D,str(J25/'javap'))
def stop():
 global server,hub,clients
 for c in clients:
  if not c.dead:c.close()
 clients=[]
 if hub:hub.close();hub=None
 if server and server.poll() is None:server.stdin.write('stop\n');server.stdin.flush();server.wait(45)
 if server:check(server.returncode==0,'clean shutdown');server=None
 def failure(l):return 'Thread failed' in l or 'Cannot access' in l or 'Cannot access entity' in l or 'Cannot access world' in l or ('[Female Gender Paper]' in l and ('Exception' in l or 'Error' in l)) or 'QA_FAIL' in l or 'TickThread.ensureTickThread' in l
 check(not any(failure(l) for l in log),'no Folia thread ownership or plugin exception')
def cmd(text,token):
 old=len(log);server.stdin.write(text+'\n');server.stdin.flush();wait(lambda:any(token in l for l in log[old:]),text,40)
def place(c,x,z):cmd(f'fgmqa place {c.name} {x} {z}',f'QA_PLACED {c.name} {x} {z}');time.sleep(.4)
def join(name,mod=True):
 c=hub.connect(name,mod);clients.append(c);check(c.entity is not None,'joined '+name)
 if MOD and mod:check(c.hello,'configuration HELLO for '+name)
 if VAR and mod:c.custom('wildfire_gender:serverbound/hello',b'\1');c.wait(lambda:c.hello,5);check(c.hello,'play HELLO for '+name)
 return c
def full_layouts():return b''.join(vi(5)+b''.join(vi(side)+b''.join(vi(x) for x in [-1,-2,-3,-4]) for side in range(5)) for _ in range(4))
def body(bust=.55,gender=0):
 if MOD:
  if gender==1:return b'\x00'
  return bytes([1,gender])+struct.pack('>5f',0,0,0,bust,.05)+b'\x00'+(full_layouts() if bust>=.68 else b'\x00'*4)+struct.pack('>?f?',True,1.,False)
 if UV:return struct.pack('>Bf?f??2f3f?f',gender,bust,True,1.,True,False,.34,.95,0,0,0,False,.05)+b''.join(vi(i%16-1) for i in range(80))
 if VAR:return struct.pack('>Bf?f??2f3f?f',gender,bust,True,1.,True,False,.34,.95,0,0,0,False,.05)+ (full_layouts() if bust>=.68 else vi(1)+vi(3)+b''.join(vi(x) for x in [1,2,-1,8])+b'\x00'*3)
 if V in ['1.18.2','1.19.2']:return struct.pack('>Bf????5f?f',gender,bust,True,False,True,True,.34,.95,0,0,0,False,.05)
 if LEG:return struct.pack('>Bf???5f?f',gender,bust,True,False,True,.34,.95,0,0,0,False,.05)
 return struct.pack('>Bf?f??5f?f',gender,bust,True,1.,True,False,.34,.95,0,0,0,False,.05)
def wire(c,b):return uid(c.name).bytes+b
def send_profile(c,b):c.custom(PIN,b if MOD else wire(c,b))
def expect(c,ch,d,label):c.expect(ch,d);check(True,label)
def none(c,ch,label):time.sleep(.35);check(c.count(ch)==0,label)
def reset():
 for c in clients:c.clear()
def pat(a,b,side=1):msg=struct.pack('>iB',b.entity,side);a.custom(REQ,msg);return msg
def run():
 start(1);a=join('QAActor');b=join('QATarget');r=join('QARemote');q=join('QASecond');v=join('QAVanilla',False)
 for c,x,z in [(a,2016,2016),(b,2016,2018),(r,12016,12016),(q,12016,12018),(v,2018,2016)]:place(c,x,z)
 cmd('fgmqa check QAActor QATarget QARemote','QA_REGIONS QAActor');cmd('fgmqa check QARemote QASecond QAActor','QA_REGIONS QARemote');check(True,'server confirms both region ownership contexts');time.sleep(.7);reset()
 p1,p2=body(.55),body(.6);send_profile(b,p1);send_profile(q,p2);expect(a,POUT,wire(b,p1),'local FGM sync');expect(r,POUT,wire(q,p2),'simultaneous independent region sync');none(v,POUT,'vanilla receives no appearance packet')
 if FOLIA:check(a.count(POUT,wire(q,p2))==0 and r.count(POUT,wire(b,p1))==0,'distant region visibility deferred safely')
 reset();msg=pat(a,b);msg2=pat(r,q,0);expect(a,EFF,msg,'local actor effect');expect(b,EFF,msg,'local target effect');expect(r,EFF,msg2,'remote actor effect');expect(q,EFF,msg2,'remote target effect');none(v,EFF,'vanilla receives no targeted effect');check(a.count(EFF,msg2)==0 and r.count(EFF,msg)==0,'effects do not leak across regions')
 reset();time.sleep(.25);pat(a,q);none(a,EFF,'foreign-region target rejected');reset();b.custom(OPT,b'\0');time.sleep(.3);msg=pat(a,b);expect(a,RED,msg[:4],'opt-out produces reduced request');none(b,EFF,'opt-out prevents recipient effect')
 b.close();time.sleep(.7);b=join('QATarget');place(b,2016,2018);time.sleep(.6);reset();msg=pat(a,b);expect(a,RED,msg[:4],'opt-out persists on reconnect');b.custom(OPT,b'\1');time.sleep(.3);reset();msg=pat(a,b);expect(b,EFF,msg,'reenable works without reconnect')
 reset();cmd('fgmqa hide QAActor QATarget','QA_HIDE QAActor QATarget');reset();send_profile(b,body(.62));none(a,POUT,'hidden player profile not exposed');cmd('fgmqa show QAActor QATarget','QA_SHOW QAActor QATarget');expect(a,POUT,wire(b,body(.62)),'show restores latest profile') if FOLIA else None
 reset();send_profile(b,body(.64));expect(a,POUT,wire(b,body(.64)),'profile update');reset();b.custom(PIN,b'\xff');none(a,POUT,'invalid payload rejected');
 if V=='1.19.2':
  reset();wrong=body(.65);send_profile(b,wrong[:7]+wrong[8:]);none(a,POUT,'33-byte 1.19.3 profile rejected on 1.19.2')
 if not MOD:reset();b.custom(PIN,wire(a,body(.65)));none(a,POUT,'spoofed UUID rejected')
 reset();send_profile(b,body(.66,1));expect(a,POUT,wire(b,body(.66,1)),'male profile sync');reset();pat(a,b);none(a,EFF,'ineligible target rejected');reset();send_profile(b,body(.67));expect(a,POUT,wire(b,body(.67)),'female profile restored')
 reset();pat(a,b,2);none(a,EFF,'malformed pat rejected');reset();pat(v,b);none(b,EFF,'unregistered sender rejected')
 cmd('fgmqa wall QAActor on','QA_WALL on');reset();pat(a,b);none(a,EFF,'wall blocks target gesture');cmd('fgmqa wall QAActor off','QA_WALL off')
 reset();place(q,2018,2018);expect(a,POUT,wire(q,p2),'profile replayed when player approaches from another region') if FOLIA else None
 b.custom(OPT,b'\0');time.sleep(.3);reset();send_profile(b,body(.68));a.expect(POUT,wire(b,body(.68)));send_profile(b,body(.69));time.sleep(.09);b.close();time.sleep(.7);path=D/'plugins/FemaleGenderPaper/profiles'/f'{uid(b.name)}.bin';wait(lambda:path.exists() and path.read_bytes()==body(.69),'final profile disk write');check(True,'last rapid update persisted at disconnect')
 if MOD or VAR:check(256<len(body(.69))<=496,'large legal UV profile exercises expanded storage bound')
 stop();start(2);a=join('QAActor');b=join('QATarget');place(a,2016,2016);place(b,2016,2018);expect(a,POUT,wire(b,body(.69)),'saved profile replayed after full server restart');reset();msg=pat(a,b);expect(a,RED,msg[:4],'opt-out persists after full restart');stop();print('QA_DONE',kind,V,checkcount,flush=True)
if __name__=='__main__':
 try:
  [shutil.rmtree(D/x,ignore_errors=True) for x in ['world','world_nether','world_the_end','plugins/FemaleGenderPaper']];(D/'plugins').mkdir(exist_ok=True);shutil.copyfile(ROOT/'FgmQA.jar',D/'plugins/FgmQA.jar');shutil.copyfile(ROOT.parent/'dist'/('female-gender-paper-0.1.5-folia-26.x.jar' if MOD else 'female-gender-paper-0.1.5-folia-1.19-1.21.jar'),D/'plugins/FemaleGenderPaper.jar');(D/'eula.txt').write_text('eula=true\n');(D/'server.properties').write_text(f'server-port={P}\nserver-ip=127.0.0.1\nonline-mode=false\nwhite-list=false\nenforce-whitelist=false\nenforce-secure-profile=false\nlevel-type=minecraft:flat\ngenerate-structures=false\nspawn-protection=0\nview-distance=3\nsimulation-distance=3\nallow-flight=true\nallow-nether=false\nnetwork-compression-threshold=-1\nmax-players=6\n');
  if FOLIA:
   (D/'config').mkdir(exist_ok=True);(D/'config/paper-global.yml').write_text('threaded-regions:\n  threads: 2\n')
  run()
 except BaseException:
  traceback.print_exc();print('SERVER TAIL',''.join(log[-30:]),flush=True)
  try:stop()
  except BaseException:traceback.print_exc()
  sys.exit(1)
