package org.veil.browser;
import java.net.URI;
import java.util.Locale;

public final class AddressPolicy {
    private AddressPolicy(){}
    public static String normalize(String input,boolean verifiedOnly){
        return normalize(input,verifiedOnly,false);}
    public static String normalize(String input,boolean verifiedOnly,boolean outproxy){
        if(input==null)return null;String s=input.trim();if(s.isEmpty()||s.length()>8192||s.indexOf('\\')>=0||s.chars().anyMatch(c->c<=32||c==127||c>126))return null;
        if(java.util.regex.Pattern.compile("(?i)%(?:[01][0-9a-f]|7f)").matcher(s).find())return null;
        if(!s.contains("://"))s="http://"+s;
        try{URI u=new URI(s);String scheme=u.getScheme(),host=u.getHost();if(scheme==null||host==null||u.getRawUserInfo()!=null||u.getRawAuthority()==null)return null;
            scheme=scheme.toLowerCase(Locale.ROOT);host=host.toLowerCase(Locale.ROOT);
            if(!scheme.equals("http")&&!scheme.equals("https"))return null;
            if(host.length()>253||!host.matches("[a-z0-9](?:[a-z0-9.-]*[a-z0-9])?")||host.contains(".."))return null;
            for(String label:host.split("\\."))if(label.length()>63||label.startsWith("-")||label.endsWith("-"))return null;
            boolean i2p=host.endsWith(".i2p");if(!i2p&&(!outproxy||!host.contains(".")||host.matches("[0-9.]+")||host.endsWith(".local")||host.endsWith(".localhost")||host.endsWith(".onion")||host.endsWith(".internal")||host.endsWith(".home")||host.endsWith(".arpa")))return null;
            if(i2p&&verifiedOnly&&!host.matches("[a-z2-7]{52}\\.b32\\.i2p"))return null;
            if(host.endsWith(".b32.i2p")&&!host.matches("[a-z2-7]{52}\\.b32\\.i2p"))return null;
            int port=u.getPort();if(port==0||port>65535)return null;
            String path=u.getRawPath();if(path!=null&&path.toLowerCase(Locale.ROOT).contains("i2paddresshelper"))return null;
            String q=u.getRawQuery();if(q!=null&&q.toLowerCase(Locale.ROOT).contains("i2paddresshelper"))return null;
            return u.toASCIIString();
        }catch(Exception e){return null;}
    }
    public static boolean allowed(String s,boolean verifiedOnly){return allowed(s,verifiedOnly,false);}
    public static boolean allowed(String s,boolean verifiedOnly,boolean outproxy){return s!=null&&s.equals(s.trim())&&s.contains("://")&&normalize(s,verifiedOnly,outproxy)!=null;}
}
