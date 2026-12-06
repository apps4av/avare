/*
Copyright (c) 2016, Apps4Av Inc. (apps4av.com)
All rights reserved.

Redistribution and use in source and binary forms, with or without modification, are permitted provided that the following conditions are met:

    * Redistributions of source code must retain the above copyright notice, this list of conditions and the following disclaimer.
    *     * Redistributions in binary form must reproduce the above copyright notice, this list of conditions and the following disclaimer in the documentation and/or other materials provided with the distribution.
    *
    *     THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
*/

package com.ds.avare;

import android.app.Application;

import com.ds.avare.utils.RevenueCatService;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Created by zkhan on 1/25/16.
 */

public class AvareApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // init storage class
        StorageService s = StorageService.getInstance();
        s.setContext(getApplicationContext());

        // Firebase (optional — google-services.json may not be present yet
        // in checked-in code). The google-services plugin auto-initializes
        // Firebase via a ContentProvider, but call here defensively.
        try {
            FirebaseApp.initializeApp(getApplicationContext());
            // Install App Check before Auth or Firestore. The shared project
            // rejects those calls without a token, same as AvareX.
            AppCheckInstaller.install();
        } catch (Throwable ignored) {
            // ignore — Firebase is optional
        }

        // Initialize RevenueCat (optional service — never throws).
        RevenueCatService.init(getApplicationContext());

        // If a Firebase user is cached from a previous session, sync their
        // identity into RevenueCat immediately so the entitlement check at
        // startup reflects their actual subscription (mirrors avarex).
        try {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user != null) {
                RevenueCatService.logIn(user.getUid(), user.getEmail(), user.getDisplayName());
            }
        } catch (Throwable ignored) {
            // ignore — Firebase auth not configured / no user
        }
    }
}
