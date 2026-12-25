package tech.shroyer.q25trackpadcustomizer;

import android.os.ParcelFileDescriptor;

interface IShellService {
    // Reserved transaction id that Shizuku uses to stop a user service.
    void destroy() = 16777114;

    // Returns [exit code, stdout].
    String[] exec(String command) = 1;
    ParcelFileDescriptor start(String id, String command) = 2;
    void stop(String id) = 3;
    boolean writeFile(String path, String text) = 4;
}
