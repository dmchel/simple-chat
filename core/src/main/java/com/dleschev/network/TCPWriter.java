package com.dleschev.network;

import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;

public class TCPWriter {
    private final DataOutputStream outputStream;

    public TCPWriter(OutputStream outputStream) {
        this.outputStream = new DataOutputStream(new BufferedOutputStream(outputStream));
    }

    public void write(byte type, int length, byte[] data) throws IOException {
        outputStream.writeByte(type);
        outputStream.writeInt(length);
        outputStream.write(data);
        outputStream.flush();
    }

}
