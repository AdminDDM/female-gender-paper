package rolano.bridge;
import java.nio.ByteBuffer;
import java.util.UUID;
enum ProfileCodec {
 LEGACY_18,LEGACY,FIXED,UV_FIXED,VARIABLE,MODERN;
 static ProfileCodec forVersion(String v){if(v.startsWith("26."))return MODERN;if(v.equals("1.18.2")||v.equals("1.19.2"))return LEGACY_18;if(v.equals("1.19.4")||v.equals("1.21.1"))return LEGACY;if(v.equals("1.21.9"))return UV_FIXED;if(v.equals("1.21.10")||v.equals("1.21.11"))return VARIABLE;if(v.startsWith("1.21."))return FIXED;if(v.startsWith("1.20."))return LEGACY;throw new IllegalArgumentException("Unsupported Minecraft version: "+v);}
 String profileIn(){return this==MODERN?"female_gender_mod:serverbound/sync":"wildfire_gender:send_gender_info";}
 String profileOut(){return this==MODERN?"female_gender_mod:clientbound/sync":"wildfire_gender:sync";}
 String helloIn(){return this==MODERN?"female_gender_mod:serverbound/hello":this==VARIABLE?"wildfire_gender:serverbound/hello":null;}
 String helloOut(){return this==MODERN?"female_gender_mod:clientbound/hello":this==VARIABLE?"wildfire_gender:clientbound/hello":null;}
 byte[] decode(UUID id,byte[] wire){if(wire.length>512)return null;var b=ByteBuffer.wrap(wire);if(this!=MODERN&&(b.remaining()<=16||b.getLong()!=id.getMostSignificantBits()||b.getLong()!=id.getLeastSignificantBits()))return null;byte[] body=new byte[b.remaining()];b.get(body);return valid(body)?body:null;}
 byte[] wire(UUID id,byte[] body){return ByteBuffer.allocate(16+body.length).putLong(id.getMostSignificantBits()).putLong(id.getLeastSignificantBits()).put(body).array();}
 boolean eligible(byte[] d){if(d==null)return false;if(this==LEGACY||this==LEGACY_18)return d.length==(this==LEGACY?33:34)&&(d[0]==0||d[0]==2)&&ByteBuffer.wrap(d,1,4).getFloat()>0;return this==MODERN?d.length>=2&&d[0]==1&&d[1]==0:d.length>=1&&d[0]==0;}
 boolean valid(byte[] d){if(d.length==0||d.length>496)return false;try{var b=ByteBuffer.wrap(d);switch(this){
 case LEGACY_18,LEGACY->{if(d.length!=(this==LEGACY?33:34)||Byte.toUnsignedInt(b.get())>2)return false;range(b,0,1);bool(b);bool(b);if(this==LEGACY_18)bool(b);bool(b);range(b,0,1);range(b,0,1);range(b,-1,1);range(b,-1,1);range(b,-1,0);bool(b);range(b,0,0.1f);}
 case FIXED->{if(d.length!=37||Byte.toUnsignedInt(b.get())>2)return false;range(b,-16,16);bool(b);range(b,-16,16);bool(b);bool(b);for(int i=0;i<5;i++)range(b,-16,16);bool(b);range(b,-16,16);}
 case UV_FIXED,VARIABLE->{int g=number(b);if(g<0||g>2)return false;range(b,0,0.8f);bool(b);range(b,0.8f,1.2f);bool(b);bool(b);range(b,0,0.5f);range(b,0.25f,1);range(b,-1,1);range(b,-1,1);range(b,-1,0);bool(b);range(b,0,0.1f);if(this==UV_FIXED){for(int i=0;i<80;i++){int v=number(b);if(v<-256||v>256)return false;}}else layouts(b);}
 case MODERN->{if(!bool(b))return !b.hasRemaining();int g=number(b);if(g!=0&&g!=2)return false;range(b,-1,1);range(b,-1,1);range(b,-1,0);range(b,0,0.8f);range(b,0,0.1f);if(bool(b)){bool(b);range(b,0,0.5f);range(b,0.25f,1);}layouts(b);bool(b);range(b,0.8f,1.2f);bool(b);}
 }return !b.hasRemaining();}catch(RuntimeException e){return false;}}
 private static void layouts(ByteBuffer b){for(int layer=0;layer<4;layer++){int n=number(b),seen=0;if(n<0||n>5)throw new IllegalArgumentException();for(int i=0;i<n;i++){int side=number(b);if(side<0||side>=5||(seen&(1<<side))!=0)throw new IllegalArgumentException();seen|=1<<side;for(int j=0;j<4;j++){int c=number(b);if(c<-256||c>256)throw new IllegalArgumentException();}}}}
 private static boolean bool(ByteBuffer b){int n=b.get()&255;if(n>1)throw new IllegalArgumentException();return n==1;}
 private static void range(ByteBuffer b,float min,float max){float f=b.getFloat();if(!(f>=min&&f<=max))throw new IllegalArgumentException();}
 private static int number(ByteBuffer b){int value=0;for(int shift=0;shift<=28;shift+=7){int x=b.get()&255;if(shift==28&&(x&0xf0)!=0)throw new IllegalArgumentException();value|=(x&127)<<shift;if((x&128)==0)return value;}throw new IllegalArgumentException();}
}
