package org.beanmaker.v2.email.smtp;

import org.apache.commons.mail.EmailException;
import org.apache.commons.mail.HtmlEmail;

import org.beanmaker.v2.email.EmbeddedImageFile;
import org.beanmaker.v2.email.PlainMessage;
import org.beanmaker.v2.email.PlainRecipient;
import org.beanmaker.v2.email.PlainSender;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class EmbeddedImagePlaceholderTest {

    @Test
    void testImageNameWithRegexCharacters(@TempDir Path tempDir) throws IOException, EmailException {
        Path image = Files.write(tempDir.resolve("logo.png"), new byte[] { 1, 2, 3 });
        String name = "logo.v2(1)";

        var message = PlainMessage.builder()
                .setSender(PlainSender.create("sender@example.com"))
                .addRecipient(PlainRecipient.to("to@example.com"))
                .setSubject("Subject")
                .setHtmlContent("<img src=\"cid:==CID'" + name + "'==\">")
                .addEmbeddedImage(EmbeddedImageFile.create(image, name))
                .build();

        var server = (BasicSmtpServer) BasicSmtpServer.builder("localhost").build();
        String html = server.insertEmbeddedImages(message, new HtmlEmail());

        assertFalse(html.contains("==CID'"), html);
        assertTrue(html.matches("<img src=\"cid:[^\"]+\">"), html);
    }

}
