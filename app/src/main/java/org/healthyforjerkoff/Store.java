package org.healthyforjerkoff;

import android.util.AtomicFile;
import java.io.*;
import java.time.LocalDate;

final class Store {
    private final AtomicFile file;
    Store(File directory) { file=new AtomicFile(new File(directory,"account-v1.bin")); }
    Engine read() throws IOException, ClassNotFoundException {
        try(ObjectInputStream in=new ObjectInputStream(file.openRead())) { return (Engine)in.readObject(); }
        catch(FileNotFoundException e) { return new Engine(LocalDate.now()); }
    }
    void write(Engine state) throws IOException {
        FileOutputStream out=file.startWrite();
        try {
            ObjectOutputStream stream=new ObjectOutputStream(out);
            stream.writeObject(state);stream.flush();file.finishWrite(out);
        } catch(IOException e) { file.failWrite(out);throw e; }
    }
}
