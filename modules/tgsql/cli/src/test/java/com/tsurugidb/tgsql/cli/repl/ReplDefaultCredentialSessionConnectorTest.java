/*
 * Copyright 2023-2026 Project Tsurugi.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.tsurugidb.tgsql.cli.repl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import org.jline.reader.LineReaderBuilder;
import org.jline.terminal.Size;
import org.jline.terminal.impl.DumbTerminal;
import org.jline.terminal.impl.ExternalTerminal;
import org.junit.jupiter.api.Test;

class ReplDefaultCredentialSessionConnectorTest {

    private static final String PROMPT = "password: ";

    @Test
    void readPassword_dumb() throws Exception {
        var in = new ByteArrayInputStream("secret\n".getBytes(StandardCharsets.UTF_8));
        var out = new ByteArrayOutputStream();
        try (var terminal = new DumbTerminal(in, out)) {
            var lineReader = LineReaderBuilder.builder().terminal(terminal).build();

            String password = ReplDefaultCredentialSessionConnector.readPassword(lineReader);
            assertEquals("secret", password);

            // the prompt must not be written after reading the password
            Thread.sleep(100);
            terminal.flush();
            String output = out.toString(StandardCharsets.UTF_8);
            assertEquals(1, countPrompt(output), output);
        }
    }

    @Test
    void readPassword_masked() throws Exception {
        var in = new ByteArrayInputStream("secret\n".getBytes(StandardCharsets.UTF_8));
        var out = new ByteArrayOutputStream();
        try (var terminal = new ExternalTerminal("test", "xterm", in, out, StandardCharsets.UTF_8)) {
            terminal.setSize(new Size(80, 24));
            var lineReader = LineReaderBuilder.builder().terminal(terminal).build();

            String password = ReplDefaultCredentialSessionConnector.readPassword(lineReader);
            assertEquals("secret", password);

            terminal.flush();
            String output = out.toString(StandardCharsets.UTF_8);
            // the input is echoed back by the line discipline of the test terminal, so we check only the mask
            assertTrue(output.contains(PROMPT + "******"), output);
        }
    }

    private static int countPrompt(String output) {
        int count = 0;
        for (int i = output.indexOf(PROMPT); i >= 0; i = output.indexOf(PROMPT, i + PROMPT.length())) {
            count++;
        }
        return count;
    }
}
