import socket,struct,threading,time,uuid,hashlib,subprocess,pathlib,sys,collections,traceback,zlib
ROOT=pathlib.Path(__file__).parent.resolve()
V=sys.argv[1]; P=25574 if V=='26.4' else 25575; PROTOCOL=778 if V=='26.4' else 779; D=ROOT/('paper-'+V)
HELLO_IN='female_gender_mod:serverbound/hello'; HELLO_OUT='female_gender_mod:clientbound/hello'; IN='female_gender_mod:serverbound/sync'; OUT='female_gender_mod:clientbound/sync'; REQ='patpat_fgm_support:request_v1'; EFFECT='patpat_fgm_support:effect_v1'; OPT='patpat_fgm_support:opt_v1'; REDUCED='patpat_fgm_support:reduced_v1'
CHANNELS=[HELLO_OUT,OUT,EFFECT,REDUCED]
T={}; N={}
for state,f in [('login','login.LoginProtocols'),('config','configuration.ConfigurationProtocols'),('game','game.GameProtocols')]:
 for direction in ('CLIENTBOUND','SERVERBOUND'):
  names=[x.split('.')[-1][len(direction)+1:] for x in (D/(f+'.types')).read_text().splitlines() if '.'+direction+'_' in x]; T[state,direction]={n:i for i,n in enumerate(names)}; N[state,direction]=names

def vi(n):
 n=n&0xffffffff; a=bytearray()
 while n>127:a.append((n&127)|128); n>>=7
 a.append(n);return bytes(a)
def rv(b,i=0):
 n=0
 for j in range(5):
  x=b[i+j]; n|=(x&127)<<(7*j)
  if x<128:return n,i+j+1
 raise ValueError('varint too long')
def st(s):b=s.encode();return vi(len(b))+b
def rs(b):n,i=rv(b);return b[i:i+n].decode(),b[i+n:]
def uid(name):return uuid.UUID(bytes=hashlib.md5(('OfflinePlayer:'+name).encode()).digest(),version=3)
class Client:
 def __init__(self,name,mod=True):
  self.name=name;self.mod=mod;self.state='login';self.s=socket.create_connection(('127.0.0.1',P),timeout=10);self.s.settimeout(None);self.lock=threading.Lock();self.cv=threading.Condition();self.events=[];self.joined=False;self.dead=False;self.compression=None;self.entity=None;self.error=None;self.channels=set();self.hello=False
  self.raw(0,vi(PROTOCOL)+st('127.0.0.1')+struct.pack('>H',P)+vi(2)); self.send('HELLO',st(name)+uid(name).bytes);self.thread=threading.Thread(target=self.read,daemon=True);self.thread.start();self.wait(lambda:self.joined,20);print('JOIN',V,name,'entity',self.entity,'hello',self.hello,flush=True)
 def raw(self,id,payload):
  b=vi(id)+payload
  if self.compression is not None:b=vi(0)+b if len(b)<self.compression else vi(len(b))+zlib.compress(b)
  with self.lock:self.s.sendall(vi(len(b))+b)
 def send(self,name,b=b''):self.raw(T[self.state,'SERVERBOUND'][name],b)
 def custom(self,ch,b=b''):self.send('CUSTOM_PAYLOAD',st(ch)+b)
 def readN(self,n):
  b=bytearray()
  while len(b)<n:
   x=self.s.recv(n-len(b))
   if not x:raise EOFError()
   b.extend(x)
  return bytes(b)
 def read(self):
  try:
   while not self.dead:
    l=0
    for j in range(5):
     x=self.readN(1)[0];l|=(x&127)<<(7*j)
     if x<128:break
    b=self.readN(l)
    if self.compression is not None:
     size,i=rv(b);b=zlib.decompress(b[i:]) if size else b[i:]
    id,i=rv(b);p=b[i:];n=N[self.state,'CLIENTBOUND'][id]
    if n=='SETUP_COMPRESSION':self.compression=rv(p)[0]
    elif n=='APPLY_OPTIONS':self.send('OPTIONS_APPLIED')
    elif n=='LOGIN_FINISHED':
     self.send('LOGIN_ACKNOWLEDGED');self.state='config'
     self.send('CLIENT_INFORMATION',st('en_us')+bytes([2,0,1,127,1,0,1,0]));self.custom('minecraft:brand',st('fabric' if self.mod else 'vanilla'))
    elif n=='SELECT_KNOWN_PACKS':self.send('SELECT_KNOWN_PACKS',b'\x00')
    elif n=='FINISH_CONFIGURATION':
     self.send('FINISH_CONFIGURATION');self.state='game'
    elif n=='KEEP_ALIVE':self.send('KEEP_ALIVE',p)
    elif n=='PING':self.send('PONG',p)
    elif n=='CUSTOM_PAYLOAD':
     ch,data=rs(p)
     if ch=='minecraft:register':
      self.channels.update(data.decode().split('\0'))
      if self.mod:
       if self.state=='config' and HELLO_IN in self.channels:self.custom('minecraft:register',HELLO_OUT.encode())
       if self.state=='game':self.custom('minecraft:register','\0'.join(CHANNELS[1:]).encode())
     elif ch==HELLO_OUT:
      assert data==b'\x01\x02',data;self.hello=True;self.custom(HELLO_IN,b'\x02')
     with self.cv:self.events.append((ch,data));self.cv.notify_all()
    elif n=='LOGIN':
     self.entity=struct.unpack('>i',p[:4])[0]
     if self.mod:self.custom('minecraft:register','\0'.join(CHANNELS[1:]).encode())
    elif n=='PLAYER_POSITION':
     tid,i=rv(p); x,y,z,dx,dy,dz,yaw,pitch=struct.unpack('>6d2f',p[i:i+56]); self.send('ACCEPT_TELEPORTATION',vi(tid)+struct.pack('>3d2f',x,y,z,yaw,pitch))
     if not self.joined:
      if 'PLAYER_LOADED' in T['game','SERVERBOUND']:self.send('PLAYER_LOADED')
      with self.cv:self.joined=True;self.cv.notify_all()
    elif n=='CHUNK_BATCH_FINISHED':self.send('CHUNK_BATCH_RECEIVED',struct.pack('>f',20))
    elif 'DISCONNECT' in n:raise RuntimeError('disconnect '+repr(p[:500]))
  except Exception as e:
   if not self.dead:
    self.error=e;print('CLIENT ERROR',self.name,self.state,repr(e),flush=True)
   with self.cv:self.cv.notify_all()
 def wait(self,pred,timeout=5):
  end=time.monotonic()+timeout
  with self.cv:
   while not pred():
    if self.error:raise self.error
    rem=end-time.monotonic()
    if rem<=0:raise TimeoutError(self.name)
    self.cv.wait(rem)
 def count(self,ch,data=None):return sum(c==ch and (data is None or d==data) for c,d in self.events)
 def expect(self,ch,data,count=1):self.wait(lambda:self.count(ch,data)>=count)
 def close(self):self.dead=True;self.s.shutdown(socket.SHUT_RDWR);self.s.close();self.thread.join(1)

def check(x,label):assert x,label;print('PASS',V,label,flush=True)

def start():
 log=open(D/'qa-server.log','a');p=subprocess.Popen([str(ROOT/'jdk25/bin/java'),'-Xms256M','-Xmx1500M','-XX:ActiveProcessorCount=4','-Dcom.mojang.eula.agree=true','-jar',str(next(ROOT.glob('paper-'+V+'-*.jar'))),'--nogui'],cwd=D,stdin=subprocess.PIPE,stdout=log,stderr=subprocess.STDOUT,text=True); end=time.monotonic()+100
 while time.monotonic()<end:
  if p.poll() is not None:raise RuntimeError('server exited')
  try:
   with socket.create_connection(('127.0.0.1',P),timeout=1):pass
   time.sleep(2);return p
  except OSError:time.sleep(1)
 raise TimeoutError('server')
def cmd(p,s):p.stdin.write(s+'\n');p.stdin.flush();time.sleep(.5)
def stop(p):
 if p.poll() is None:cmd(p,'stop');p.wait(timeout=45)

profile=bytes.fromhex("01000000000000000000000000003f19999a0000000001013eaa7efa3f400000050018151b1a011015141a0214111815031419181b041415181a05001c15201a011515181a0218111c150318191c1b0418151c1a050000000000011125142a0214221825031429182c041425182a05001c251f2a01000000000218221c250318291c2c0418251c2a013f80000001")
wire=uid('QATarget2').bytes+profile
p=start();clients=[]
try:
 a=Client('QAActor2');clients.append(a);b=Client('QATarget2');clients.append(b);v=Client('QAVanilla2',False);clients.append(v)
 check(a.hello and b.hello and not v.hello,'configuration handshake and vanilla join')
 b.custom(IN,profile);a.expect(OUT,wire);check(a.count(OUT,wire)>0 and v.count(OUT)==0,'profile broadcast only to registered clients')
 time.sleep(.25);b.custom(IN,b'\x01\x00\xff');time.sleep(.3);check(a.count(OUT,wire)==1,'malformed profile rejected')
 cmd(p,'gamemode creative @a');cmd(p,'tp QAActor2 0.5 5 0.5');cmd(p,'tp QATarget2 1.5 5 0.5');cmd(p,'tp QAVanilla2 2.5 5 0.5')
 req=struct.pack('>iB',b.entity,0);a.custom(REQ,req);a.expect(EFFECT,req);b.expect(EFFECT,req);check(v.count(EFFECT)==0,'targeted pat relay actor and recipient')
 right=struct.pack('>iB',b.entity,1);time.sleep(.25);a.custom(REQ,right);a.expect(EFFECT,right);b.expect(EFFECT,right);check(True,'right-side gesture')
 time.sleep(.25);a.custom(REQ,struct.pack('>iB',b.entity,2));time.sleep(.25);check(a.count(EFFECT)==2,'invalid gesture rejected')
 time.sleep(.25);v.custom(REQ,req);time.sleep(.25);check(a.count(EFFECT)==2,'unregistered sender rejected')
 cmd(p,'tp QATarget2 70.5 5 0.5');a.custom(REQ,req);time.sleep(.3);check(a.count(EFFECT)==2,'out-of-reach target rejected');cmd(p,'tp QATarget2 1.5 5 0.5')
 male=b'\x00';b.custom(IN,male);a.expect(OUT,uid('QATarget2').bytes+male);time.sleep(.25);a.custom(REQ,req);time.sleep(.25);check(a.count(EFFECT)==2,'male profile synced and targeted pat rejected')
 other=bytes([1,2])+profile[2:];b.custom(IN,other);a.expect(OUT,uid('QATarget2').bytes+other);time.sleep(.25);a.custom(REQ,req);time.sleep(.25);check(a.count(EFFECT)==2,'other profile synced and targeted pat rejected')
 b.custom(IN,profile);a.expect(OUT,wire,2);time.sleep(.25)
 b.custom(OPT,b'\x00');time.sleep(.3);a.custom(REQ,req);a.expect(REDUCED,req[:4]);check(a.count(EFFECT,req)==1 and b.count(EFFECT,req)==1,'opt-out fallback')
 b.custom(OPT,b'\x01');time.sleep(.3);a.custom(REQ,req);a.expect(EFFECT,req,2);b.expect(EFFECT,req,2);check(True,'re-enable without reconnect')
 b.custom(OPT,b'\x00');time.sleep(.3);b.close();clients.remove(b);time.sleep(.6);b=Client('QATarget2');clients.append(b);newreq=struct.pack('>iB',b.entity,0);a.expect(OUT,wire,3);cmd(p,'tp QATarget2 1.5 5 0.5');a.custom(REQ,newreq);a.expect(REDUCED,newreq[:4]);check(True,'reconnect profile and opt-out persistence')
 for c in clients:c.close()
 clients.clear();stop(p)
 f=D/'plugins/FemaleGenderPaper/profiles'/f'{uid("QATarget2")}.bin';check(f.read_bytes()==profile,'profile file exact bytes')
 p=start();a=Client('QAActor2');clients.append(a);b=Client('QATarget2');clients.append(b);a.expect(OUT,wire);check(True,'server restart saved profile')
 cmd(p,'tp QAActor2 0.5 5 0.5');cmd(p,'tp QATarget2 1.5 5 0.5');req=struct.pack('>iB',b.entity,0);a.custom(REQ,req);a.expect(REDUCED,req[:4]);check(True,'server restart saved opt-out')
finally:
 for c in clients:
  try:c.close()
  except:pass
 stop(p)
