import org.veil.browser.AddressPolicy;
import org.veil.browser.PrivacySettings;
import org.veil.browser.StartPages;
public final class PolicyTest {
    private static int count;
    private static void check(boolean b){count++;if(!b)throw new AssertionError("Test "+count);}
    public static void main(String[] args){
        String host="a".repeat(52)+".b32.i2p";
        check(AddressPolicy.normalize(host,true).equals("http://"+host));
        check(AddressPolicy.allowed("https://"+host+"/a?b=c",true));
        check(AddressPolicy.allowed("http://site.i2p:8080/",false));
        for(String x:new String[]{"https://example.com","http://127.0.0.1","http://[::1]","http://a.i2p.evil.com","http://evil.com/?a.i2p","http://a.i2p@evil.com","http://evil.com@a.i2p","file:///etc/passwd","javascript:alert(1)","data:text/html,x","intent://a.i2p","http://a.i2p\\@evil.com","http://a..i2p","http://-a.i2p","http://a.i2p:65536","http://a.i2p:0","http://a.i2p/?i2paddresshelper=x","http://a.i2p/%00\r","http://a.i2p./","http://例.i2p","http://short.b32.i2p","http://a.i2p%2eexample.com"})check(AddressPolicy.normalize(x,false)==null);
        check(AddressPolicy.normalize("http://site.i2p",true)==null);
        check(!AddressPolicy.allowed(" site.i2p",false));
        PrivacySettings p=PrivacySettings.defaults();check(!p.javascript&&!p.webgl&&p.screenshots&&p.base32Only);
        check(!p.requiresRestart(PrivacySettings.defaults()));
        check(!p.requiresRestart(new PrivacySettings(false,true,false,false,true,true,false,false,false,true,false,false,false,false,false)));
        check(p.requiresRestart(new PrivacySettings(true,true,false,true,true,false,false)));
        check(p.requiresRestart(new PrivacySettings(false,false,false,true,true,false,false)));
        check(p.requiresRestart(new PrivacySettings(false,true,true,true,true,false,false)));
        check(p.requiresRestart(new PrivacySettings(false,true,false,true,false,false,false)));
        check(p.requiresRestart(new PrivacySettings(false,true,false,true,true,false,false,false,false,true,false,false,false,false,false)));
        check(p.requiresRestart(new PrivacySettings(false,true,false,true,true,false,true)));
        for(String[] link:StartPages.LINKS){check(AddressPolicy.allowed(link[2],false));check(AddressPolicy.allowed(link[2],true)==link[2].contains(".b32.i2p"));}
        String cfg=p.preferences(12345,"/data/user/0/org.veil.browser/files/profiles/a");
        for(String pref:new String[]{"network.proxy.type: 1","network.proxy.http_port: 12345","network.proxy.ssl_port: 12345","network.proxy.failover_direct: false","network.trr.mode: 5","privacy.resistFingerprinting: true","media.peerconnection.enabled: false","webgl.disabled: true","javascript.enabled: false","browser.privatebrowsing.autostart: true","toolkit.telemetry.enabled: false"})check(cfg.contains(pref));
        check(new PrivacySettings(true,false,true,true,false).preferences(99,"/data/a").contains("permissions.default.image: 2"));
        try{p.preferences(0,"/data/a");throw new AssertionError();}catch(IllegalArgumentException expected){count++;}
        try{p.preferences(100,"/data/a\nprefs:");throw new AssertionError();}catch(IllegalArgumentException expected){count++;}
        System.out.println("Policy tests passed: "+count);
    }
}
