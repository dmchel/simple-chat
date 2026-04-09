package com.dleschev.network;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;

public class TCPReader {
    private final DataInputStream inputStream;
    private byte dataType;
    private int length;
    private byte[] data;

    public TCPReader(InputStream inputStream) throws IOException {
        if (inputStream == null) {
            throw new IllegalArgumentException("Null input stream");
        }
        this.inputStream = new DataInputStream(new BufferedInputStream(inputStream));
        parseRequest();
    }

    public byte getDataType() {
        return dataType;
    }

    public byte[] getData() {
        return data;
    }

    public int getLength() {
        return length;
    }

    private void parseRequest() throws IOException {
        this.dataType = inputStream.readByte();
        this.length = inputStream.readInt();
        if (length > 0) {
            this.data = inputStream.readNBytes(length);
        }
    }

}
