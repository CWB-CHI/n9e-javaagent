package com.ccc.n9e.log;

import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

public class AgentLogger {

    private Class clazz;

    private AgentLogger(Class clazz) {
        this.clazz = clazz;
    }

    public static AgentLogger getLogger(Class clazz) {
        return new AgentLogger(clazz);
    }


    public void error(String msg, Throwable t) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintWriter s = new PrintWriter(out);
        t.printStackTrace(s);
        s.close();
        logWithTime(msg + "\n" + out);
    }

    public void info(String msg) {
        logWithTime(msg);
    }

    private static void logWithTime(String msg) {
        String prefix = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date()) + "|" + Thread.currentThread().getName() + "|";
        System.out.println(prefix + msg);
    }

}
