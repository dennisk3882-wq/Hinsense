package de.remote.hisense;
import java.io.*;import java.net.*;import java.util.*;import javax.net.ssl.*;import java.security.cert.X509Certificate;
public class Vidaa {
 static final String ID="00:11:22:33:44:55";
 static void str(ByteArrayOutputStream b,String s)throws Exception{byte[] a=s.getBytes("UTF-8");b.write(a.length>>8);b.write(a.length&255);b.write(a);}
 static void packet(OutputStream o,int type,byte[] b)throws Exception{o.write(type);int n=b.length;do{int d=n%128;n/=128;o.write(d|(n>0?128:0));}while(n>0);o.write(b);o.flush();}
 static void send(String host,String key)throws Exception{
 if(!host.matches("[0-9]{1,3}(\\.[0-9]{1,3}){3}"))throw new IOException("IP auswählen");
 String[] from={"Power","Home","Back","Up","Down","Left","Right","Select","VolumeUp","VolumeDown","VolumeMute","ChannelUp","ChannelDown","Play","InputHDMI1"};
 String[] to={"KEY_POWER","KEY_HOME","KEY_RETURNS","KEY_UP","KEY_DOWN","KEY_LEFT","KEY_RIGHT","KEY_OK","KEY_VOLUMEUP","KEY_VOLUMEDOWN","KEY_MUTE","KEY_CHANNELUP","KEY_CHANNELDOWN","KEY_PLAY","KEY_HDMI1"};
 int idx=Arrays.asList(from).indexOf(key);if(idx<0)throw new IOException("Unbekannte Taste");
 Exception last=null;for(boolean tls:new boolean[]{true,false}){try(Socket socket=connect(host,tls)){InputStream in=socket.getInputStream();OutputStream out=socket.getOutputStream();ByteArrayOutputStream b=new ByteArrayOutputStream();str(b,"MQTT");b.write(4);b.write(194);b.write(0);b.write(30);str(b,ID);str(b,"hisenseservice");str(b,"multimqttservice");packet(out,16,b.toByteArray());int a=in.read(),len=in.read(),flags=in.read(),rc=in.read();if(a!=32||len!=2||rc!=0)throw new IOException("MQTT Anmeldung abgelehnt: "+rc);b.reset();str(b,"/remoteapp/tv/remote_service/"+ID+"$normal/actions/sendkey");b.write(to[idx].getBytes("UTF-8"));packet(out,48,b.toByteArray());packet(out,224,new byte[0]);return;}catch(Exception e){last=e;}}throw new IOException("MQTT Verbindung fehlgeschlagen: "+last.getMessage());}
 static Socket connect(String host,boolean tls)throws Exception{Socket s=new Socket();s.connect(new InetSocketAddress(host,36669),2500);s.setSoTimeout(2500);if(!tls)return s;try{SSLContext c=SSLContext.getInstance("TLS");c.init(null,new TrustManager[]{new X509TrustManager(){public X509Certificate[] getAcceptedIssuers(){return new X509Certificate[0];}public void checkClientTrusted(X509Certificate[] a,String b){}public void checkServerTrusted(X509Certificate[] a,String b){}}},null);SSLSocket t=(SSLSocket)c.getSocketFactory().createSocket(s,host,36669,true);t.startHandshake();return t;}catch(Exception e){s.close();throw e;}}
}