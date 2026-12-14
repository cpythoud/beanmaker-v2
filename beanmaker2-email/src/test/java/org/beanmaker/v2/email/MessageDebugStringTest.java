package org.beanmaker.v2.email;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class MessageDebugStringTest {

    @Test
    void testToRecipientOnly() {
        var message = PlainMessage.builder()
                .setSender(PlainSender.create("sender@example.com", "Sender"))
                .addRecipient(PlainRecipient.to("to@example.com"))
                .setSubject("Subject")
                .setTextContent("Text")
                .build();

        assertTrue(message.debugString().startsWith(
                "From: Sender <sender@example.com>\nTo: to@example.com\nSubject: Subject\n\n"));
    }

    @Test
    void testAllAddressFields() {
        var message = PlainMessage.builder()
                .setSender(PlainSender.create("sender@example.com"))
                .addRecipient(PlainRecipient.to("to1@example.com"))
                .addRecipient(PlainRecipient.to("to2@example.com", "To Two"))
                .addRecipient(PlainRecipient.cc("cc@example.com"))
                .addRecipient(PlainRecipient.bcc("bcc@example.com"))
                .setSubject("Subject")
                .setTextContent("Text")
                .build();

        assertTrue(message.debugString().startsWith(
                "From: sender@example.com\n"
                        + "To: to1@example.com, To Two <to2@example.com>\n"
                        + "Cc: cc@example.com\n"
                        + "Bcc: bcc@example.com\n"
                        + "Subject: Subject\n\n"));
    }

}
