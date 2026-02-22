package org.example.security.wrapper;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;

public class ContentCachingResponseWrapper extends HttpServletResponseWrapper {

    private final ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
    private final PrintWriter writer = new PrintWriter(new OutputStreamWriter(byteArrayOutputStream));
    private final ServletOutputStream outputStream = new CachedServletOutputStream(byteArrayOutputStream);

    public ContentCachingResponseWrapper(HttpServletResponse response) {
        super(response);
    }

    @Override
    public PrintWriter getWriter() {
        return writer;
    }

    @Override
    public ServletOutputStream getOutputStream() {
        return outputStream;
    }

    @Override
    public void flushBuffer() throws IOException {
        super.flushBuffer();
        writer.flush();
        outputStream.flush();
    }

    public byte[] getContentAsByteArray() throws IOException {
        flushBuffer();
        return byteArrayOutputStream.toByteArray();
    }

    public String getContentAsString() throws IOException {
        return new String(getContentAsByteArray());
    }

    public void copyBodyToResponse() throws IOException {
        if (!getOutputStream().isReady()) return;
        byte[] content = getContentAsByteArray();
        getResponse().setContentLength(content.length);
        getResponse().getOutputStream().write(content);
    }

    private static class CachedServletOutputStream extends ServletOutputStream {
        private final ByteArrayOutputStream targetStream;

        CachedServletOutputStream(ByteArrayOutputStream targetStream) {
            this.targetStream = targetStream;
        }

        @Override
        public void write(int b) {
            targetStream.write(b);
        }

        @Override
        public boolean isReady() {
            return true;
        }

        @Override
        public void setWriteListener(WriteListener listener) {
            throw new UnsupportedOperationException();
        }
    }
}