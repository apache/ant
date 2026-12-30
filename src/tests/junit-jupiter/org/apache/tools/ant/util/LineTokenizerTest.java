/*
 *  Licensed to the Apache Software Foundation (ASF) under one or more
 *  contributor license agreements.  See the NOTICE file distributed with
 *  this work for additional information regarding copyright ownership.
 *  The ASF licenses this file to You under the Apache License, Version 2.0
 *  (the "License"); you may not use this file except in compliance with
 *  the License.  You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 *
 */
package org.apache.tools.ant.util;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class LineTokenizerTest {

    private final LineTokenizer tokenizer = new LineTokenizer();

    @Test
    public void recognizesAllLineEndings() throws IOException {
        Reader in = new StringReader("unix\ndos\r\nmac\rlast");
        assertToken("unix", "\n", in);
        assertToken("dos", "\r\n", in);
        assertToken("mac", "\r", in);
        assertToken("last", "", in);
        assertNull(tokenizer.getToken(in));
    }

    @Test
    public void includesLineEndingInTokenWhenAsked() throws IOException {
        tokenizer.setIncludeDelims(true);
        Reader in = new StringReader("dos\r\nmac\r");
        assertToken("dos\r\n", "", in);
        assertToken("mac\r", "", in);
        assertNull(tokenizer.getToken(in));
    }

    private void assertToken(String token, String postToken, Reader in) throws IOException {
        assertEquals(token, tokenizer.getToken(in));
        assertEquals(postToken, tokenizer.getPostToken());
    }
}
