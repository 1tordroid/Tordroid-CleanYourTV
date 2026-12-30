package com.tordroid.autoupdate;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import android.util.Log;

/** Where the install session reports back. "Needs the user" queues UpdateActivity; a no counts as Skip. */
public final class InstallResult extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        int status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE);
        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            Intent prompt = intent.getParcelableExtra(Intent.EXTRA_INTENT);
            if (prompt == null) return;
            AutoUpdateInit.pendingPrompt = prompt;
            AutoUpdateInit.showPendingPrompt(AutoUpdateInit.front);   // or at the next time Home comes up
        } else if (status != PackageInstaller.STATUS_SUCCESS) {
            if (status == PackageInstaller.STATUS_FAILURE_ABORTED) Updater.skip(context);
            Log.w(Updater.TAG, "update not installed: " + intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE));
        }
    }
}
