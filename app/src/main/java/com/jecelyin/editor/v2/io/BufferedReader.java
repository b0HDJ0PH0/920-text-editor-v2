package com.jecelyin.editor.v2.io;

import java.io.IOException;
import java.io.Reader;

public class BufferedReader extends Reader {

    private Reader in;

    private char[] buf;

    private int pos;

    private int end;

    private int mark = -1;

    private int markLimit = -1;

    private boolean lastWasCR;

    private boolean markedLastWasCR;

    public BufferedReader(Reader in) {
        this(in, 8192);
    }

    public BufferedReader(Reader in, int size) {
        super(in);
        if (size <= 0) {
            throw new IllegalArgumentException("size <= 0");
        }
        this.in = in;
        buf = new char[size];
    }

    @Override
    public void close() throws IOException {
        synchronized (lock) {
            if (!isClosed()) {
                in.close();
                buf = null;
            }
        }
    }

    private int fillBuf() throws IOException {

        if (mark == -1 || (pos - mark >= markLimit)) {
            
            int result = in.read(buf, 0, buf.length);
            if (result > 0) {
                mark = -1;
                pos = 0;
                end = result;
            }
            return result;
        }

        if (mark == 0 && markLimit > buf.length) {
            
            int newLength = buf.length * 2;
            if (newLength > markLimit) {
                newLength = markLimit;
            }
            char[] newbuf = new char[newLength];
            System.arraycopy(buf, 0, newbuf, 0, buf.length);
            buf = newbuf;
        } else if (mark > 0) {
            
            System.arraycopy(buf, mark, buf, 0, buf.length - mark);
            pos -= mark;
            end -= mark;
            mark = 0;
        }

        int count = in.read(buf, pos, buf.length - pos);
        if (count != -1) {
            end += count;
        }
        return count;
    }

    private boolean isClosed() {
        return buf == null;
    }

    @Override
    public void mark(int markLimit) throws IOException {
        if (markLimit < 0) {
            throw new IllegalArgumentException("markLimit < 0:" + markLimit);
        }
        synchronized (lock) {
            checkNotClosed();
            this.markLimit = markLimit;
            this.mark = pos;
            this.markedLastWasCR = lastWasCR;
        }
    }

    private void checkNotClosed() throws IOException {
        if (isClosed()) {
            throw new IOException("BufferedReader is closed");
        }
    }

    @Override
    public boolean markSupported() {
        return true;
    }

    @Override
    public int read() throws IOException {
        synchronized (lock) {
            checkNotClosed();
            int ch = readChar();
            if (lastWasCR && ch == '\n') {
                ch = readChar();
            }
            lastWasCR = false;
            return ch;
        }
    }

    private int readChar() throws IOException {
        if (pos < end || fillBuf() != -1) {
            return buf[pos++];
        }
        return -1;
    }

    public static void checkOffsetAndCount(int arrayLength, int offset, int count) {
        if ((offset | count) < 0 || offset > arrayLength || arrayLength - offset < count) {
            throw new ArrayIndexOutOfBoundsException(offset);
        }
    }
    
    @Override
    public int read(char[] buffer, int offset, int length) throws IOException {
        synchronized (lock) {
            checkNotClosed();
            checkOffsetAndCount(buffer.length, offset, length);
            if (length == 0) {
                return 0;
            }

            maybeSwallowLF();

            int outstanding = length;
            while (outstanding > 0) {
                
                int available = end - pos;
                if (available > 0) {
                    int count = available >= outstanding ? outstanding : available;
                    System.arraycopy(buf, pos, buffer, offset, count);
                    pos += count;
                    offset += count;
                    outstanding -= count;
                }

                if (outstanding == 0 || (outstanding < length && !in.ready())) {
                    break;
                }

                if ((mark == -1 || (pos - mark >= markLimit)) && outstanding >= buf.length) {
                    int count = in.read(buffer, offset, outstanding);
                    if (count > 0) {
                        outstanding -= count;
                        mark = -1;
                    }
                    break; 
                }

                if (fillBuf() == -1) {
                    break; 
                }
            }

            int count = length - outstanding;
            if (count > 0) {
                return count;
            }
            return -1;
        }
    }

    final void chompNewline() throws IOException {
        if ((pos != end || fillBuf() != -1) && buf[pos] == '\n') {
            ++pos;
        }
    }

    private void maybeSwallowLF() throws IOException {
        if (lastWasCR) {
            chompNewline();
            lastWasCR = false;
        }
    }

    public boolean isLastWasCR() {
        return lastWasCR;
    }

    public String readLine() throws IOException {
        synchronized (lock) {
            checkNotClosed();

            maybeSwallowLF();

            for (int i = pos; i < end; ++i) {
                char ch = buf[i];
                if (ch == '\n' || ch == '\r') {
                    String line = new String(buf, pos, i - pos);
                    pos = i + 1;
                    lastWasCR = (ch == '\r');
                    return line;
                }
            }

            StringBuilder result = new StringBuilder(end - pos + 80);
            result.append(buf, pos, end - pos);
            while (true) {
                pos = end;
                if (fillBuf() == -1) {
                    
                    return (result.length() > 0) ? result.toString() : null;
                }

                for (int i = pos; i < end; ++i) {
                    char ch = buf[i];
                    if (ch == '\n' || ch == '\r') {
                        result.append(buf, pos, i - pos);
                        pos = i + 1;
                        lastWasCR = (ch == '\r');
                        return result.toString();
                    }
                }

                result.append(buf, pos, end - pos);
            }
        }
    }

    @Override
    public boolean ready() throws IOException {
        synchronized (lock) {
            checkNotClosed();
            return ((end - pos) > 0) || in.ready();
        }
    }

    @Override
    public void reset() throws IOException {
        synchronized (lock) {
            checkNotClosed();
            if (mark == -1) {
                throw new IOException("Invalid mark");
            }
            this.pos = mark;
            this.lastWasCR = this.markedLastWasCR;
        }
    }

    @Override
    public long skip(long charCount) throws IOException {
        if (charCount < 0) {
            throw new IllegalArgumentException("charCount < 0: " + charCount);
        }
        synchronized (lock) {
            checkNotClosed();
            if (end - pos >= charCount) {
                pos += charCount;
                return charCount;
            }

            long read = end - pos;
            pos = end;
            while (read < charCount) {
                if (fillBuf() == -1) {
                    return read;
                }
                if (end - pos >= charCount - read) {
                    pos += charCount - read;
                    return charCount;
                }
                
                read += (end - pos);
                pos = end;
            }
            return charCount;
        }
    }
}
