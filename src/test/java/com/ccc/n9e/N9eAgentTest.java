package com.ccc.n9e;

import org.junit.Test;

public class N9eAgentTest {

    @Test
    public void premain() throws InterruptedException {
        N9eAgent.premain("", null);
        Thread.sleep(1000 * 20);
    }
}