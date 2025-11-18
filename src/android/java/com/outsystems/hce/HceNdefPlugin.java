package com.outsystems.hce;

import org.apache.cordova.CallbackContext;
import org.apache.cordova.CordovaPlugin;
import org.json.JSONArray;
import org.json.JSONException;

import android.util.Log;

public class HceNdefPlugin extends CordovaPlugin {
    private static final String TAG = "HceNdefPlugin";

    @Override
    public boolean execute(String action, JSONArray args, CallbackContext callbackContext) throws JSONException {
        if ("setNdefUrl".equals(action)) {
            String url = args.getString(0);
            setNdefUrl(url);
            callbackContext.success();
            return true;
        } else if ("setNdefText".equals(action)) {
            String text = args.getString(0);
            setNdefText(text);
            callbackContext.success();
            return true;
        } else if ("clearNdef".equals(action)) {
            HceNdefService.setNdefMessage(new byte[0]);
            callbackContext.success();
            return true;
        }
        return false;
    }

    private void setNdefUrl(String url) {
        if (url == null) url = "";
        try {
            byte[] ndef = makeUriRecord(url);
            HceNdefService.setNdefMessage(ndef);
            Log.i(TAG, "NDEF URL set (" + url + ")");
        } catch (Exception e) {
            Log.e(TAG, "setNdefUrl error", e);
        }
    }

    private void setNdefText(String text) {
        if (text == null) text = "";
        try {
            byte[] ndef = makeTextRecord(text);
            HceNdefService.setNdefMessage(ndef);
            Log.i(TAG, "NDEF Text set (" + text + ")");
        } catch (Exception e) {
            Log.e(TAG, "setNdefText error", e);
        }
    }

    private byte[] makeUriRecord(String uri) throws Exception {
        byte[] uriBytes = uri.getBytes("UTF-8");
        int payloadLen = 1 + uriBytes.length;
        byte[] ndef = new byte[3 + 1 + 1 + payloadLen];

        int idx = 0;
        ndef[idx++] = (byte)0xD1;
        ndef[idx++] = 0x01;
        ndef[idx++] = (byte)payloadLen;
        ndef[idx++] = 0x55;
        ndef[idx++] = 0x00;
        System.arraycopy(uriBytes, 0, ndef, idx, uriBytes.length);
        return ndef;
    }

    private byte[] makeTextRecord(String text) throws Exception {
        byte[] textBytes = text.getBytes("UTF-8");
        int payloadLen = 1 + textBytes.length;
        byte[] ndef = new byte[3 + 1 + 1 + payloadLen];

        int idx = 0;
        ndef[idx++] = (byte)0xD1;
        ndef[idx++] = 0x01;
        ndef[idx++] = (byte)payloadLen;
        ndef[idx++] = 0x54;
        ndef[idx++] = 0x02;
        ndef[idx++] = 'e';
        ndef[idx++] = 'n';
        System.arraycopy(textBytes, 0, ndef, idx, textBytes.length);
        return ndef;
    }
}
