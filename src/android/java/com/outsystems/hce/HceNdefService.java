package com.outsystems.hce;
 
import android.nfc.cardemulation.HostApduService;
import android.os.Bundle;
import android.util.Log;
 
import java.nio.ByteBuffer;
import java.util.Arrays;
 
public class HceNdefService extends HostApduService {
    private static final String TAG = "HceNdefService";
 
    private static volatile byte[] currentNdef = new byte[0];
 
    // Minimal CC file (Capability Container) for Type 4 Tag
    private static final byte[] CC_FILE = new byte[] {
            0x00, 0x0F,
            0x20,
            0x00, (byte)0x3B,
            0x00, (byte)0x34,
            0x04,
            0x06,
            (byte)0xE1, 0x04,
            0x00, 0x00,
            0x00,
            0x00
    };
 
    private static final byte[] SW_OK = hex("9000");
    private static final byte[] SW_FILE_NOT_FOUND = hex("6A82");
    private static final byte[] SW_UNKNOWN = hex("6F00");
 
    @Override
    public byte[] processCommandApdu(byte[] apdu, Bundle extras) {
 
        if (apdu == null || apdu.length < 4)
            return concat(new byte[0], SW_UNKNOWN);
 
        Log.i(TAG, "APDU received: " + bytesToHex(apdu));
 
        int ins = apdu[1] & 0xff;
        int p1 = apdu[2] & 0xff;
        int p2 = apdu[3] & 0xff;
 
        if (ins == 0xA4) { // SELECT
            // Accept select (routing already selected based on AID)
            return concat(new byte[0], SW_OK);
        }
 
        if (ins == 0xB0) { // READ BINARY
            int offset = ((p1 & 0xff) << 8) | (p2 & 0xff);
            int le = 0;
            if (apdu.length == 5) {
                le = apdu[4] & 0xff;
            }
 
            Log.i(TAG, "READ BINARY offset=" + offset + " le=" + le);
 
            if (offset < CC_FILE.length) {
                int end = Math.min(offset + (le == 0 ? CC_FILE.length : le), CC_FILE.length);
                byte[] part = Arrays.copyOfRange(CC_FILE, offset, end);
                return concat(part, SW_OK);
            } else {
                byte[] ndef = buildNdefFile();
                int start = offset - CC_FILE.length;
                if (start >= ndef.length) {
                    return concat(new byte[0], SW_FILE_NOT_FOUND);
                }
                int end = Math.min(start + (le == 0 ? ndef.length : le), ndef.length);
                byte[] part = Arrays.copyOfRange(ndef, start, end);
                return concat(part, SW_OK);
            }
        }
 
        return concat(new byte[0], SW_UNKNOWN);
    }
 
    @Override
    public void onDeactivated(int reason) {
        Log.i(TAG, "Deactivated: " + reason);
    }
 
    private static byte[] buildNdefFile() {
        byte[] ndef = currentNdef == null ? new byte[0] : currentNdef;
        int nlen = ndef.length;
        ByteBuffer bb = ByteBuffer.allocate(2 + nlen);
        bb.put((byte)((nlen >> 8) & 0xFF));
        bb.put((byte)(nlen & 0xFF));
        if (nlen > 0) bb.put(ndef);
        return bb.array();
    }
 
    public static void setNdefMessage(byte[] ndefBytes) {
        currentNdef = ndefBytes == null ? new byte[0] : ndefBytes;
    }
 
    private static byte[] concat(byte[] a, byte[] b) {
        if (a == null) a = new byte[0];
        if (b == null) b = new byte[0];
        byte[] r = new byte[a.length + b.length];
        System.arraycopy(a, 0, r, 0, a.length);
        System.arraycopy(b, 0, r, a.length, b.length);
        return r;
    }
 
    private static byte[] hex(String s) {
        if (s == null || s.length() % 2 != 0) return new byte[0];
        byte[] b = new byte[s.length()/2];
        for (int i = 0; i < b.length; i++) {
            b[i] = (byte) Integer.parseInt(s.substring(2*i, 2*i+2), 16);
        }
        return b;
    }
 
    private static String bytesToHex(byte[] bytes) {
        if (bytes == null) return "";
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02X", b));
        return sb.toString();
    }
}
