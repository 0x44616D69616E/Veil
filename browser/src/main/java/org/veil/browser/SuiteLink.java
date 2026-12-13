package org.veil.browser;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import java.io.IOException;

/** Public app navigation; status IPC authenticates the installed signer, not raw SAM sockets. */
final class SuiteLink {
    static final String UMBRA="org.veil.router";
    static final class RouterNotice {
        private final Activity activity;
        private AlertDialog dialog;
        RouterNotice(Activity activity){this.activity=activity;}
        void dismiss(){if(dialog!=null){dialog.dismiss();dialog=null;}}
        void show(String reason,String guidance){
            if(activity.isFinishing()||activity.isDestroyed()||(dialog!=null&&dialog.isShowing()))return;
            boolean installed=activity.getPackageManager().getLaunchIntentForPackage(UMBRA)!=null;
            boolean trusted=installed&&activity.getPackageManager().checkSignatures(activity.getPackageName(),UMBRA)==PackageManager.SIGNATURE_MATCH;
            String message=!installed?"Umbra is not installed. Install the official router before connecting.":!trusted?"Umbra has a different signing certificate. Shared routing is blocked. Install the matching suite build.":reason;
            String action=trusted?"Open Umbra":installed?"Get matching Umbra":"Get Umbra";
            dialog=new AlertDialog.Builder(activity).setTitle("Umbra unavailable")
                .setMessage(message+"\n\n"+guidance+"\n\nNo automatic routing fallback.")
                .setNegativeButton("Cancel",null).setPositiveButton(action,(d,w)->{if(trusted)open(activity,UMBRA,"Umbra");else releases(activity,"Umbra");}).create();
            dialog.show();
        }
    }
    static void open(Activity a,String pkg,String repo){
        Intent launch=a.getPackageManager().getLaunchIntentForPackage(pkg);
        if(launch!=null){try{a.startActivity(launch);return;}catch(RuntimeException ignored){}}
        releases(a,repo);
    }
    private static void releases(Activity a,String repo){
        new AlertDialog.Builder(a).setTitle("Get "+repo).setMessage("Open the official GitHub release page in another app? This uses ordinary internet outside the I2P session. No automatic download or installation.").setNegativeButton("Cancel",null).setPositiveButton("Open releases",(d,w)->{
            try{a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/0x44616D69616E/"+repo+"/releases")));}catch(RuntimeException ex){new AlertDialog.Builder(a).setMessage("No external browser available. Visit the repository from a trusted connection.").setPositiveButton("Close",null).show();}
        }).show();
    }
}
